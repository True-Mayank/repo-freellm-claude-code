package com.luxe.music.data.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutations
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import com.luxe.music.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object SettingsMigration {

    private const val LEGACY_PREFS_NAME = "luxe_native_storage"

    fun migrateIfNeeded(context: Context, scope: CoroutineScope, dataStore: androidx.datastore.preferences.rx3.RxDataStore<Preferences>) {
        val sharedPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val hasMigrated = sharedPrefs.getBoolean("migrated_to_datastore", false)

        if (!hasMigrated && sharedPrefs.contains("music_tree_uri")) {
            scope.launch(Dispatchers.IO) {
                try {
                    performMigration(sharedPrefs, dataStore)
                    sharedPrefs.edit().putBoolean("migrated_to_datastore", true).apply()
                    Logger.i("Settings migration completed successfully")
                } catch (e: Exception) {
                    Logger.e("Settings migration failed", e)
                }
            }
        }
    }

    private suspend fun performMigration(sharedPrefs: SharedPreferences, dataStore: androidx.datastore.preferences.rx3.RxDataStore<Preferences>) {
        dataStore.updateDataAsync { prefs ->
            val mutable = prefs.toMutablePreferences()

            // Migrate folder URI
            sharedPrefs.getString("music_tree_uri", null)?.let { uri ->
                mutable[SettingsKeys.LAST_FOLDER_URI] = uri
            }

            // Migrate favorites
            val favoritesJson = sharedPrefs.getString("luxe_favorites", "[]")
            mutable[SettingsKeys.FAVORITES] = favoritesJson

            // Migrate recent
            val recentJson = sharedPrefs.getString("luxe_recent", "[]")
            mutable[SettingsKeys.RECENT_SONGS] = recentJson

            // Migrate play counts
            val playCountsJson = sharedPrefs.getString("luxe_play_counts", "{}")
            mutable[SettingsKeys.PLAY_COUNTS] = playCountsJson

            // Migrate added at
            val addedAtJson = sharedPrefs.getString("luxe_added_at", "{}")
            mutable[SettingsKeys.ADDED_AT] = addedAtJson

            // Migrate playlists
            val playlistsJson = sharedPrefs.getString("luxe_playlists", "[]")
            mutable[SettingsKeys.PLAYLISTS] = playlistsJson

            // Migrate playlist preferences
            val playlistPrefsJson = sharedPrefs.getString("luxe_playlist_preferences", "{}")
            mutable[SettingsKeys.PLAYLIST_PREFERENCES] = playlistPrefsJson

            // Migrate name overrides
            val nameOverridesJson = sharedPrefs.getString("luxe_name_overrides", "{}")
            mutable[SettingsKeys.SONG_NAME_OVERRIDES] = nameOverridesJson

            // Migrate song effects
            val songFxJson = sharedPrefs.getString("luxe_song_fx", "{}")
            mutable[SettingsKeys.SONG_SPEED_OVERRIDES] = songFxJson
            mutable[SettingsKeys.SONG_SLOW_REVERB_OVERRIDES] = songFxJson

            // Migrate custom presets
            val customPresetsJson = sharedPrefs.getString("luxe_slow_presets", "[]")
            mutable[stringPreferencesKey("luxe_custom_presets")] = customPresetsJson

            // Migrate UI style
            sharedPrefs.getString("luxe_ui_style", "default")?.let { style ->
                mutable[SettingsKeys.UI_STYLE] = style
            }

            // Migrate theme
            sharedPrefs.getString("luxe_theme", "deluxe")?.let { theme ->
                mutable[SettingsKeys.ACCENT_THEME] = theme
            }

            // Migrate font
            sharedPrefs.getString("luxe_font", "sans-serif")?.let { font ->
                mutable[SettingsKeys.FONT_FAMILY] = font
            }

            // Migrate wallpaper
            sharedPrefs.getString("luxe_wallpaper", "wall1")?.let { wallpaper ->
                mutable[SettingsKeys.WALLPAPER] = wallpaper
            }

            // Migrate crossfade
            mutable[SettingsKeys.CROSSFADE_ENABLED] = sharedPrefs.getBoolean("luxe_crossfade_on", false)
            mutable[SettingsKeys.CROSSFADE_DURATION_MS] = sharedPrefs.getInt("luxe_crossfade_sec", 4) * 1000

            // Migrate gestures
            mutable[SettingsKeys.GESTURES_ENABLED] = sharedPrefs.getBoolean("luxe_gestures", true)

            // Migrate dynamic art
            mutable[SettingsKeys.DYNAMIC_COLORS] = sharedPrefs.getBoolean("luxe_dyn_art", false)

            // Migrate visualizer style
            mutable[SettingsKeys.VISUALIZER_STYLE] = sharedPrefs.getString("luxe_viz_style", "bars")

            // Migrate playing order
            mutable[SettingsKeys.PLAYING_ORDER] = sharedPrefs.getString("luxe_playing_order", "consecutive")

            mutable.freeze()
        }.await()
    }
}