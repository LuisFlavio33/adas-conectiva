package uk.conectiva.adasgps.core.testing

import uk.conectiva.adasgps.domain.tts.QueueMode
import uk.conectiva.adasgps.domain.tts.SpeechSynthesizer
import java.util.Locale

class FakeSpeechSynthesizer(
    var initSucceeds: Boolean = true
) : SpeechSynthesizer {

    val spoken = mutableListOf<String>()
    var initialized: Locale? = null
    var stopped = false
    var shutdownCalled = false

    override suspend fun init(locale: Locale): Boolean {
        initialized = locale
        return initSucceeds
    }

    override fun speak(text: String, queueMode: QueueMode) {
        spoken.add(text)
    }

    override fun stop() { stopped = true }
    override fun shutdown() { shutdownCalled = true }
}
