package com.luxe.music.di

import android.content.Context
import androidx.room.Room
import com.google.common.util.concurrent.ListenableFuture
import com.luxe.music.data.db.AppDatabase
import com.luxe.music.data.db.dao.*
import com.luxe.music.data.repository.*
import com.luxe.music.data.settings.SettingsDataStore
import com.luxe.music.util.CoroutineScopes
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "luxe_music.db"
        )
            .fallbackToDestructiveMigration()
            .setAutoMigrationEnabled(true)
            .setQueryExecutor(CoroutineScopes.ioDispatcher.asExecutor())
            .build()

    @Provides
    @Singleton
    fun provideSongDao(db: AppDatabase): SongDao = db.songDao()

    @Provides
    @Singleton
    fun providePlaylistDao(db: AppDatabase): PlaylistDao = db.playlistDao()

    @Provides
    @Singleton
    fun providePlayHistoryDao(db: AppDatabase): PlayHistoryDao = db.playHistoryDao()

    @Provides
    @Singleton
    fun provideSettingDao(db: AppDatabase): SettingDao = db.settingDao()

    @Provides
    @Singleton
    fun provideSongRepository(dao: SongDao, scope: CoroutineScope): SongRepository =
        SongRepositoryImpl(dao, scope)

    @Provides
    @Singleton
    fun providePlaylistRepository(
        playlistDao: PlaylistDao,
        songDao: SongDao,
        scope: CoroutineScope
    ): PlaylistRepository = PlaylistRepositoryImpl(playlistDao, songDao, scope)

    @Provides
    @Singleton
    fun providePlayHistoryRepository(dao: PlayHistoryDao, scope: CoroutineScope): PlayHistoryRepository =
        PlayHistoryRepositoryImpl(dao, scope)

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore =
        SettingsDataStore(context)

    @Provides
    @Singleton
    fun provideMainScope(): CoroutineScope = CoroutineScopes.mainScope

    @Provides
    @Singleton
    fun provideIoScope(): CoroutineScope = CoroutineScopes.ioScope
}