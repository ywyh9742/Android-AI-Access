package dev.feiyu.faar

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import java.util.Locale

/** App-owned shared Android TTS engine for local AI and paired-agent output. */
object VoiceOutputEngine {
    private var engine: TextToSpeech? = null
    private var ready = false
    private var lastFailure: String? = null
    private var initGeneration = 0L
    private val readyCallbacks = mutableListOf<(Boolean) -> Unit>()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Synchronized
    fun initialize(context: Context, onReady: ((Boolean) -> Unit)? = null) {
        if (ready) {
            onReady?.invoke(true)
            return
        }
        if (onReady != null) {
            if (readyCallbacks.size >= 8) {
                onReady(false)
                return
            }
            readyCallbacks += onReady
        }
        if (engine != null) return

        val generation = ++initGeneration
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                mainHandler.post {
                    var initialized = false
                    val callbacks = synchronized(this) {
                        if (generation != initGeneration) {
                            emptyList()
                        } else {
                            initGeneration++
                            val languageStatus = if (status == TextToSpeech.SUCCESS) {
                                engine?.setLanguage(Locale.SIMPLIFIED_CHINESE) ?: TextToSpeech.LANG_MISSING_DATA
                            } else {
                                TextToSpeech.LANG_MISSING_DATA
                            }
                            initialized = status == TextToSpeech.SUCCESS && languageStatus >= TextToSpeech.LANG_AVAILABLE
                            ready = initialized
                            lastFailure = if (initialized) null else when {
                                status != TextToSpeech.SUCCESS -> "Android TextToSpeech initialization failed (status=$status)."
                                languageStatus == TextToSpeech.LANG_MISSING_DATA -> "Chinese TTS language data is missing."
                                else -> "Chinese TTS language is not supported by the installed engine."
                            }
                            if (!initialized) {
                                try { engine?.shutdown() } catch (_: Exception) { }
                                engine = null
                            }
                            readyCallbacks.toList().also { readyCallbacks.clear() }
                        }
                    }
                    if (!initialized) try { AuditLog.record(context.applicationContext, "原生语音输出", "TTS初始化", "FAILED", lastFailure ?: "initialization failed") } catch (_: Exception) { }
                    callbacks.forEach { callback -> try { callback(initialized) } catch (_: Exception) { } }
                }
            }
            mainHandler.postDelayed({
                val callbacks = synchronized(this) {
                    if (generation != initGeneration || ready) {
                        emptyList()
                    } else {
                        initGeneration++
                        ready = false
                        lastFailure = "Android TextToSpeech initialization timed out after 12 seconds."
                        try { AuditLog.record(context.applicationContext, "原生语音输出", "TTS初始化", "TIMED_OUT", "deadline=12s") } catch (_: Exception) { }
                        try { engine?.shutdown() } catch (_: Exception) { }
                        engine = null
                        readyCallbacks.toList().also { readyCallbacks.clear() }
                    }
                }
                callbacks.forEach { callback -> try { callback(false) } catch (_: Exception) { } }
            }, 12_000L)
        } catch (error: Exception) {
            initGeneration++
            ready = false
            lastFailure = error.message ?: "Android TextToSpeech initialization failed."
            try { AuditLog.record(context.applicationContext, "原生语音输出", "TTS初始化", "FAILED", lastFailure ?: "initialization failed") } catch (_: Exception) { }
            engine = null
            val callbacks = readyCallbacks.toList()
            readyCallbacks.clear()
            callbacks.forEach { callback -> try { callback(false) } catch (_: Exception) { } }
        }
    }

    @Synchronized
    fun isReady(): Boolean = ready && engine != null

    @Synchronized
    fun error(): String? = lastFailure

    @Synchronized
    fun lastError(): String? = lastFailure

    fun speakWhenReady(context: Context, text: String, onResult: (Boolean) -> Unit = {}): () -> Unit {
        val requestLock = Any()
        var cancelled = false
        if (text.isBlank() || text.length > 2_000) {
            try { onResult(false) } catch (_: Exception) { }
            return {}
        }
        initialize(context) { initialized ->
            val started = synchronized(requestLock) { !cancelled && initialized && speak(text) }
            try { onResult(started) } catch (_: Exception) { }
        }
        return { synchronized(requestLock) { cancelled = true } }
    }

    @Synchronized
    fun speak(text: String): Boolean {
        if (!ready || text.isBlank() || text.length > 2_000) return false
        val current = engine ?: return false
        return try {
            current.speak(text, TextToSpeech.QUEUE_FLUSH, null, "faar-" + System.currentTimeMillis()) == TextToSpeech.SUCCESS
        } catch (error: Exception) {
            lastFailure = error.message ?: "TextToSpeech speak failed."
            false
        }
    }

    @Synchronized
    fun stop(): Boolean {
        val current = engine ?: return false
        return try {
            current.stop() == TextToSpeech.SUCCESS
        } catch (error: Exception) {
            lastFailure = error.message ?: "TextToSpeech stop failed."
            false
        }
    }

    @Synchronized
    fun shutdown() {
        initGeneration++
        readyCallbacks.toList().forEach { callback -> try { callback(false) } catch (_: Exception) { } }
        readyCallbacks.clear()
        try { engine?.stop() } catch (_: Exception) { }
        try { engine?.shutdown() } catch (_: Exception) { }
        engine = null
        ready = false
        lastFailure = "TextToSpeech engine stopped."
    }
}
