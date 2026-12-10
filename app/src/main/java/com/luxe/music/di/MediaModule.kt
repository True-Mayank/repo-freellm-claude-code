package com.luxe.music.di

import android.content.Context
import com.google.common.util.concurrent.ListenableFuture
import com.luxe.music.player.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MediaModule {

    @Provides
    @Singleton
    fun provideExoPlayerWrapper(@ApplicationContext context: Context): ExoPlayerWrapper =
        ExoPlayerWrapper(context)

    @Provides
    @Singleton
    fun provideAudioEffectsManager(@ApplicationContext context: Context): AudioEffectsManager =
        AudioEffectsManager(context)

    @Provides
    @Singleton
    fun provideVisualizerManager(@ApplicationContext context: Context): VisualizerManager =
        VisualizerManager(context)

    @Provides
    @Singleton
    fun provideEqualizerManager(@ApplicationContext context: Context): EqualizerManager =
        EqualizerManager(context)

    @Provides
    @Singleton
    fun providePlaybackNotificationManager(@ApplicationContext context: Context): PlaybackNotificationManager =
        PlaybackNotificationManager(context)

    @Provides
    @Singleton
    fun provideLuxeMediaController(
        exoPlayerWrapper: ExoPlayerWrapper,
        audioEffectsManager: AudioEffectsManager,
        visualizerManager: VisualizerManager,
        equalizerManager: EqualizerManager,
        notificationManager: PlaybackNotificationManager
    ): LuxeMediaController = LuxeMediaControllerImpl(
        exoPlayerWrapper,
        audioEffectsManager,
        visualizerManager,
        equalizerManager,
        notificationManager
    )
}