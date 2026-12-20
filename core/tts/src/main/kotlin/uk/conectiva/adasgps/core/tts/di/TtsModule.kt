package uk.conectiva.adasgps.core.tts.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.tts.AndroidTextToSpeech
import uk.conectiva.adasgps.domain.tts.SpeechSynthesizer
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TtsModule {
    @Binds
    @Singleton
    abstract fun bindSpeechSynthesizer(
        impl: AndroidTextToSpeech
    ): SpeechSynthesizer
}
