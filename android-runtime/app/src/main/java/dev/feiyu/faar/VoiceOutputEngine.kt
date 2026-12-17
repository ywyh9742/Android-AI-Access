package dev.feiyu.faar

import android.content.Context
import android.speech.tts.TextToSpeech
import android.os.Handler
import android.os.Looper
import java.util.Locale

/** App-owned shared Android TTS engine for local AI and paired-agent output. */
object VoiceOutputEngine {
    private var engine: TextToSpeech? = null
    private var ready = false
    private var lastFailure: String? = null
    private val readyCallbacks = mutableListOf<(Boolean) -> Unit>()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Synchronized
    fun initialize(context: Context, onReady: ((Boolean) -> Unit)? = null) {
        if (ready) {
            onReady?.invoke(true)
            return
        }
        if (onReady != null) readyCallbacks += onReady
        if (engine != null) return

        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                mainHandler.post {
                val callbacks: List<(Boolean) -> Unit>
                val initialized: Boolean
                synchronized(this) {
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
                    callbacks = readyCallbacks.toList()
                    readyCallbacks.clear()
                }
                callbacks.forEach { callback -> try { callback(initialized) } catch (_: Exception) { } }
                }
            }
        } catch (error: Exception) {
            ready = false
            lastFailure = error.message ?: "Android TextToSpeech initialization failed."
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

    fun speakWhenReady(context: Context, text: String, onResult: (Boolean) -> Unit = {}) {
        if (text.isBlank() || text.length > 2_000) {
            onResult(false)
            return
        }
        initialize(context) { initialized ->
            val started = initialized && speak(text)
            try { onResult(started) } catch (_: Exception) { }
        }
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
        readyCallbacks.toList().forEach { callback -> try { callback(false) } catch (_: Exception) { } }
        readyCallbacks.clear()
        try { engine?.stop() } catch (_: Exception) { }
        try { engine?.shutdown() } catch (_: Exception) { }
        engine = null
        ready = false
        lastFailure = "TextToSpeech engine stopped."
    }
}
