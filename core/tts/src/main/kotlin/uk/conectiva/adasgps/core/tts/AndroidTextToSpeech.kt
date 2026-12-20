package uk.conectiva.adasgps.core.tts

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import uk.conectiva.adasgps.domain.tts.QueueMode
import uk.conectiva.adasgps.domain.tts.SpeechSynthesizer
import java.util.Locale
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class AndroidTextToSpeech @Inject constructor(
    @ApplicationContext private val context: Context
) : SpeechSynthesizer {

    @Volatile private var tts: TextToSpeech? = null
    @Volatile private var ready: Boolean = false

    override suspend fun init(locale: Locale): Boolean = suspendCancellableCoroutine { cont ->
        val ref = AtomicReference<TextToSpeech?>(null)
        val engine = TextToSpeech(context) { status ->
            val instance = ref.get() ?: run {
                // Callback fired synchronously before ref.set; the engine reference
                // is unavailable to clean up here. Resume false; the caller will
                // not call shutdown because init returned failure.
                Log.w("AndroidTextToSpeech", "TTS init callback fired before reference assignment")
                if (cont.isActive) cont.resume(false)
                return@TextToSpeech
            }
            if (status == TextToSpeech.SUCCESS) {
                val languageResult = instance.setLanguage(locale)
                val ok = languageResult != TextToSpeech.LANG_MISSING_DATA &&
                         languageResult != TextToSpeech.LANG_NOT_SUPPORTED
                val audioResult = instance.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                if (audioResult != TextToSpeech.SUCCESS) {
                    Log.w("AndroidTextToSpeech", "setAudioAttributes returned $audioResult; voice will not duck under calls")
                }
                tts = instance
                ready = ok
                if (cont.isActive) cont.resume(ok)
            } else {
                Log.w("AndroidTextToSpeech", "TTS init failed with status=$status")
                instance.shutdown()
                ready = false
                if (cont.isActive) cont.resume(false)
            }
        }
        ref.set(engine)
        cont.invokeOnCancellation { ref.get()?.shutdown() }
    }

    override fun speak(text: String, queueMode: QueueMode) {
        if (!ready) return
        val mode = when (queueMode) {
            QueueMode.FLUSH -> TextToSpeech.QUEUE_FLUSH
            QueueMode.ADD -> TextToSpeech.QUEUE_ADD
        }
        tts?.speak(text, mode, null, "nav-${System.currentTimeMillis()}")
    }

    override fun stop() {
        tts?.stop()
    }

    override fun shutdown() {
        ready = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
