package hu.bme.aut.android.xpedicio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import hu.bme.aut.android.xpedicio.data.ThemeMode
import hu.bme.aut.android.xpedicio.ui.XPedicioApp
import hu.bme.aut.android.xpedicio.ui.onboarding.OnboardingScreen
import hu.bme.aut.android.xpedicio.ui.settings.SettingsViewModel
import hu.bme.aut.android.xpedicio.ui.theme.XPedicioTheme

/**
 * The only activity: waits for the saved settings, then shows the tutorial on first launch
 * and the app afterwards, in the chosen theme.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val loadedSettings by settingsViewModel.loadedSettings.collectAsStateWithLifecycle()
            // Reading the settings takes a few milliseconds; the window background shows meanwhile.
            val settings = loadedSettings ?: return@setContent
            val darkTheme = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            XPedicioTheme(
                darkTheme = darkTheme,
                colorTheme = settings.colorTheme,
            ) {
                AnimatedContent(
                    targetState = settings.onboardingCompleted,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboarding",
                ) { completed ->
                    if (completed) {
                        XPedicioApp()
                    } else {
                        OnboardingScreen(onFinish = settingsViewModel::completeOnboarding)
                    }
                }
            }
        }
    }
}
