package hu.bme.aut.android.xpedicio.data

import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.xpedicio.model.ColorTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Light or dark appearance, or following the system. */
enum class ThemeMode { LIGHT, DARK, SYSTEM }

/** The user's settings, stored with DataStore. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorTheme: ColorTheme = defaultColorTheme(),
    val notificationsEnabled: Boolean = true,
    /** False until the first-launch tutorial is finished or skipped. */
    val onboardingCompleted: Boolean = false,
    /** The app mocks the user and nags them during the day about unfinished habits. */
    val sadisticMode: Boolean = false,
    /** Developer option: tapping the level card on Profile previews every tier's effects. */
    val levelEffectPreview: Boolean = false,
)

/** Wallpaper colors where supported (Android 12+), the app's own palette otherwise. */
fun defaultColorTheme(): ColorTheme =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ColorTheme.DYNAMIC else ColorTheme.DEFAULT

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** Reads and writes [AppSettings] in a Preferences DataStore. */
@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.settingsDataStore

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_THEME = stringPreferencesKey("color_theme")

        /** Before color themes existed there was only a dynamic color switch. */
        val LEGACY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SADISTIC_MODE = booleanPreferencesKey("sadistic_mode")
        val LEVEL_EFFECT_PREVIEW = booleanPreferencesKey("level_effect_preview")
    }

    val settings: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            AppSettings(
                themeMode = preferences[Keys.THEME_MODE]
                    ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
                colorTheme = preferences[Keys.COLOR_THEME]
                    ?.let { runCatching { ColorTheme.valueOf(it) }.getOrNull() }
                    ?: when (preferences[Keys.LEGACY_DYNAMIC_COLOR]) {
                        false -> ColorTheme.DEFAULT
                        else -> defaultColorTheme()
                    },
                notificationsEnabled = preferences[Keys.NOTIFICATIONS_ENABLED] ?: true,
                onboardingCompleted = preferences[Keys.ONBOARDING_COMPLETED] ?: false,
                sadisticMode = preferences[Keys.SADISTIC_MODE] ?: false,
                levelEffectPreview = preferences[Keys.LEVEL_EFFECT_PREVIEW] ?: false,
            )
        }

    suspend fun notificationsEnabled(): Boolean = settings.first().notificationsEnabled

    suspend fun sadisticMode(): Boolean = settings.first().sadisticMode

    suspend fun setSadisticMode(enabled: Boolean) {
        dataStore.edit { it[Keys.SADISTIC_MODE] = enabled }
    }

    suspend fun setLevelEffectPreview(enabled: Boolean) {
        dataStore.edit { it[Keys.LEVEL_EFFECT_PREVIEW] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setColorTheme(theme: ColorTheme) {
        dataStore.edit { it[Keys.COLOR_THEME] = theme.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }
}
