package dev.feiyu.faar

import android.content.Context
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Android TextToSpeech behind the same approval-aware native capability bus as BLE and intents. */
class VoiceOutputAdapter(private val context: Context) : NativeCapabilityAdapter {
    override val info = CapabilityAdapterInfo(
        id = "faar.android.audio",
        name = "FAAR Android Audio Output",
        version = "1.0.0"
    )

    override fun discover(): List<AndroidCapability> = listOf(statusCapability(), speechCapability())

    override fun inspect(capabilityId: String): AndroidCapability? = when (capabilityId) {
        VOICE_STATUS -> statusCapability()
        VOICE_OUTPUT -> speechCapability()
        else -> null
    }

    override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult = when (invocation.capabilityId) {
        VOICE_STATUS -> {
            if (invocation.operation != "status") invalid("Voice status supports only status.")
            else CapabilityInvocationResult(
                ExecutionStatus.COMPLETED,
                if (VoiceOutputEngine.isReady()) "Android native TTS is ready." else "Android native TTS is not ready.",
                mapOf("ready" to VoiceOutputEngine.isReady().toString(), "error" to VoiceOutputEngine.error().orEmpty()),
                evidence = listOf("Android TextToSpeech")
            )
        }
        VOICE_OUTPUT -> when (invocation.operation) {
            "speak" -> {
                val text = invocation.input["text"].orEmpty().trim()
                if (text.isBlank() || text.length > 2000) invalid("Speech text must contain 1-2000 characters.")
                else {
                    val latch = CountDownLatch(1)
                    var started = false
                    val cancelPending = VoiceOutputEngine.speakWhenReady(context, text) {
                        started = it
                        latch.countDown()
                    }
                    val completed = try {
                        latch.await(13, TimeUnit.SECONDS)
                    } catch (_: InterruptedException) {
                        cancelPending()
                        Thread.currentThread().interrupt()
                        false
                    }
                    when {
                        !completed -> {
                            cancelPending()
                            CapabilityInvocationResult(
                                ExecutionStatus.TIMED_OUT,
                                "Android TTS did not become ready within 13 seconds; pending speech was cancelled.",
                                errorCode = "VOICE_INITIALIZATION_TIMEOUT"
                            )
                        }
                        !started && VoiceOutputEngine.error()?.contains("timed out", ignoreCase = true) == true ->
                            CapabilityInvocationResult(
                                ExecutionStatus.TIMED_OUT,
                                VoiceOutputEngine.error() ?: "Android TTS initialization timed out.",
                                errorCode = "VOICE_INITIALIZATION_TIMEOUT"
                            )
                        started -> CapabilityInvocationResult(
                            ExecutionStatus.COMPLETED,
                            "Android native speech was queued on the current system audio route.",
                            mapOf("queued" to "true", "characterCount" to text.length.toString()),
                            evidence = listOf("Android TextToSpeech.speak")
                        )
                        else -> CapabilityInvocationResult(
                            ExecutionStatus.FAILED,
                            VoiceOutputEngine.error() ?: "Android TTS rejected the request.",
                            errorCode = "VOICE_OUTPUT_FAILED"
                        )
                    }
                }
            }
            "stop" -> if (VoiceOutputEngine.stop()) CapabilityInvocationResult(
                ExecutionStatus.COMPLETED,
                "Stopped Android native speech output.",
                evidence = listOf("Android TextToSpeech.stop")
            ) else CapabilityInvocationResult(
                ExecutionStatus.FAILED,
                "No active TTS playback or the system voice engine is unavailable.",
                errorCode = "VOICE_STOP_UNAVAILABLE"
            )
            else -> invalid("Voice output supports only speak and stop.")
        }
        else -> CapabilityInvocationResult(
            ExecutionStatus.FAILED,
            "Voice capability is not registered.",
            errorCode = "CAPABILITY_NOT_FOUND"
        )
    }

    private fun statusCapability() = AndroidCapability(
        id = VOICE_STATUS,
        title = "读取系统语音状态",
        description = "读取 Android TextToSpeech 引擎是否就绪及初始化错误；不播放音频。",
        category = CapabilityCategory.AUDIO_OUTPUT,
        source = CapabilitySource.ANDROID_TEXT_TO_SPEECH,
        access = CapabilityAccess.READ,
        risk = RiskLevel.LOW,
        reversibility = Reversibility.REVERSIBLE,
        availability = CapabilityAvailability.AVAILABLE,
        supportedInput = "status",
        supportedOutput = "ready, error"
    )

    private fun speechCapability(): AndroidCapability {
        val available = VoiceOutputEngine.isReady() || VoiceOutputEngine.error() == null
        return AndroidCapability(
            id = VOICE_OUTPUT,
            title = "安卓原生语音输出",
            description = "通过 Android TextToSpeech 播放用户确认的文本，遵循系统当前扬声器、耳机或蓝牙音频路由。",
            category = CapabilityCategory.AUDIO_OUTPUT,
            source = CapabilitySource.ANDROID_TEXT_TO_SPEECH,
            access = CapabilityAccess.CONTROL,
            risk = RiskLevel.MODERATE,
            reversibility = Reversibility.REVERSIBLE,
            availability = if (available) CapabilityAvailability.AVAILABLE else CapabilityAvailability.UNAVAILABLE,
            availabilityReason = if (available) null else VoiceOutputEngine.error() ?: "系统语音引擎尚未就绪。",
            supportedInput = "speak(text <= 2000) | stop",
            supportedOutput = "queued / stopped"
        )
    }

    private fun invalid(message: String) = CapabilityInvocationResult(
        ExecutionStatus.NOT_STARTED,
        message,
        errorCode = "INVALID_INVOCATION"
    )

    companion object {
        const val VOICE_STATUS = "android.audio.tts.status"
        const val VOICE_OUTPUT = "android.audio.tts.output"
    }
}
