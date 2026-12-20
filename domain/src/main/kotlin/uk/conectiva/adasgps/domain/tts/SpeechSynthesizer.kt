package uk.conectiva.adasgps.domain.tts

import java.util.Locale

interface SpeechSynthesizer {
    suspend fun init(locale: Locale): Boolean
    fun speak(text: String, queueMode: QueueMode = QueueMode.FLUSH)
    fun stop()
    fun shutdown()
}

enum class QueueMode { FLUSH, ADD }
