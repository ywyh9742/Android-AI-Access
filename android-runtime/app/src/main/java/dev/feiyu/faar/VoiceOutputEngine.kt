package dev.feiyu.faar

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Shared Android TTS engine. Audio follows the system's current output route. */
object VoiceOutputEngine {
    @Volatile private var engine: TextToSpeech? = null
    @Volatile private var ready = false
    @Volatile private var lastError: String? = null

    @Synchronized
    fun initialize(context: Context) {
        if (engine != null) return
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                synchronized(VoiceOutputEngine) {
                    val current = engine
                    if (status == TextToSpeech.SUCCESS && current != null) {
                        try {
                            val language = current.setLanguage(Locale.SIMPLIFIED_CHINESE)
                            ready = language != TextToSpeech.LANG_MISSING_DATA &&
                                language != TextToSpeech.LANG_NOT_SUPPORTED
                            if (ready) {
                                current.setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                        .build()
                                )
                                lastError = null
                            } else {
                                lastError = "Chinese voice data is unavailable in the selected TTS engine."
                                engine = null
                                current.shutdown()
                            }
                        } catch (error: Exception) {
                            ready = false
                            lastError = "Android TTS setup failed: ${error.message ?: "unknown error"}"
                            engine = null
                            try { current.shutdown() } catch (_: Exception) { }
                        }
                    } else {
                        ready = false
                        lastError = "Android TextToSpeech initialization failed."
                        engine = null
                        try { current?.shutdown() } catch (_: Exception) { }
                    }
                }
            }
        } catch (error: Exception) {
            engine = null
            ready = false
            lastError = "Android TextToSpeech initialization failed: ${error.message ?: "unknown error"}"
        }
    }

    @Synchronized
    fun speak(text: String): Boolean {
        val phrase = text.trim()
        if (phrase.isEmpty() || phrase.length > 2000 || !ready) return false
        val current = engine ?: return false
        return try {
            current.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "faar-agent-" + System.nanoTime()) == TextToSpeech.SUCCESS
        } catch (error: Exception) {
            ready = false
            lastError = "Android TTS request failed: ${error.message ?: "unknown error"}"
            false
        }
    }

    @Synchronized
    fun stop(): Boolean {
        val current = engine ?: return false
        return try { current.stop() == TextToSpeech.SUCCESS }
        catch (error: Exception) {
            lastError = "Android TTS stop failed: ${error.message ?: "unknown error"}"
            false
        }
    }

    fun isReady(): Boolean = ready
    fun error(): String? = lastError

    @Synchronized
    fun shutdown() {
        val current = engine
        engine = null
        ready = false
        try { current?.stop() } catch (_: Exception) { }
        try { current?.shutdown() } catch (_: Exception) { }
    }
}
