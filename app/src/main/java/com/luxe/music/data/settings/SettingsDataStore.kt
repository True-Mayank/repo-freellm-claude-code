package com.luxe.music.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.mutations
import androidx.datastore.preferences.rx3.RxDataStore
import androidx.datastore.preferences.rx3.RxDataStoreBuilder
import androidx.datastore.preferences.rx3.RxPreferenceDataStoreDelegate
import com.luxe.music.util.CoroutineScopes
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore @Inject constructor(
    @androidx.hilt.android.qualifiers.ApplicationContext context: Context
) {

    private val dataStore: RxDataStore<Preferences> = RxDataStoreBuilder(
        context, "luxe_settings"
    ).build()

    // Synchronous reads (for migration)
    suspend fun <T> get(key: androidx.datastore.preferences.core.Preferences.Key<T>): T =
        dataStore.data.firstOrNull()?.get(key) ?: key.defaultValue

    // Reactive reads
    fun <T> observe(key: androidx.datastore.preferences.core.Preferences.Key<T>): Flowable<T> =
        dataStore.data.map { it[key] ?: key.defaultValue }.distinctUntilChanged()

    // Writes
    suspend fun update(buildPreferences: Preferences.Builder.() -> Unit): Completable =
        dataStore.updateDataAsync { it.toMutablePreferences().apply(buildPreferences).freeze() }
            .toCompletable()

    // Transactional multi-key updates
    suspend fun transaction(block: Preferences.MutablePreferences.() -> Unit): Completable =
        dataStore.updateDataAsync { it.toMutablePreferences().also(block).freeze() }
            .toCompletable()

    // Clear all
    suspend fun clear(): Completable =
        dataStore.updateDataAsync { Preferences.empty() }.toCompletable()

    // Migration helper
    suspend fun migrateFromSharedPrefs(sharedPrefs: android.content.SharedPreferences): Completable =
        dataStore.updateDataAsync { prefs ->
            val mutable = prefs.toMutablePreferences()
            // Migration logic would go here
            mutable.freeze()
        }.toCompletable()
}