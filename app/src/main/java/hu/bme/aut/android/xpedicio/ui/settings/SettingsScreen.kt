package hu.bme.aut.android.xpedicio.ui.settings

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.data.ThemeMode
import hu.bme.aut.android.xpedicio.model.ColorTheme
import hu.bme.aut.android.xpedicio.model.ColorThemeGroup
import hu.bme.aut.android.xpedicio.ui.theme.colorSchemeFor
import hu.bme.aut.android.xpedicio.ui.theme.isDynamicColorSupported
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Appearance, notifications, sadistic mode, the tutorial and the hidden developer options. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val darkTheme = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    // The developer section is hidden until the app name is held down for 5 seconds.
    var developerUnlocked by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    var confirmDemoData by remember { mutableStateOf(false) }
    var loadingDemoData by remember { mutableStateOf(false) }
    val context = LocalContext.current
    if (confirmDemoData) {
        AlertDialog(
            onDismissRequest = { confirmDemoData = false },
            title = { Text(stringResource(R.string.settings_demo_data)) },
            text = { Text(stringResource(R.string.settings_demo_data_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDemoData = false
                    loadingDemoData = true
                    viewModel.loadDemoData { restartApp(context) }
                }) {
                    Text(stringResource(R.string.settings_demo_data_load))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDemoData = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_title)) }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SettingsSection(title = stringResource(R.string.settings_theme)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ThemeMode.entries.size,
                            ),
                        ) {
                            Text(stringResource(mode.labelRes))
                        }
                    }
                }
            }

            SettingsSection(title = stringResource(R.string.settings_color_theme)) {
                ColorThemeGroup.entries.forEach { group ->
                    val themes = ColorTheme.entries.filter {
                        it.group == group &&
                            (it != ColorTheme.DYNAMIC || isDynamicColorSupported)
                    }
                    Text(
                        text = stringResource(group.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ColorThemePicker(
                        themes = themes,
                        selected = settings.colorTheme,
                        darkTheme = darkTheme,
                        onSelect = viewModel::onColorThemeChange,
                    )
                }
            }

            SettingsSection(title = stringResource(R.string.settings_personalization)) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_notifications),
                    description = stringResource(R.string.settings_notifications_desc),
                    checked = settings.notificationsEnabled,
                    onCheckedChange = viewModel::onNotificationsChange,
                )
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_sadistic),
                    description = stringResource(R.string.settings_sadistic_desc),
                    checked = settings.sadisticMode,
                    onCheckedChange = viewModel::onSadisticModeChange,
                )
            }

            SettingsSection(title = stringResource(R.string.settings_help)) {
                OutlinedButton(
                    onClick = viewModel::replayOnboarding,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        Icons.Filled.School,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.settings_replay_onboarding))
                }
            }

            AnimatedVisibility(visible = developerUnlocked) {
                SettingsSection(title = stringResource(R.string.settings_debug)) {
                    OutlinedButton(
                        onClick = { confirmDemoData = true },
                        enabled = !loadingDemoData,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            Icons.Filled.Dataset,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.settings_demo_data))
                    }
                    OutlinedButton(
                        onClick = viewModel::remindNow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.settings_reminder_now))
                    }
                    OutlinedButton(
                        onClick = viewModel::nagNow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            Icons.Filled.SentimentVeryDissatisfied,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.settings_nag_now))
                    }
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_level_effect_preview),
                        description = stringResource(R.string.settings_level_effect_preview_desc),
                        checked = settings.levelEffectPreview,
                        onCheckedChange = viewModel::onLevelEffectPreviewChange,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            AppInfoFooter(
                onSecretHold = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    developerUnlocked = true
                },
            )
        }
    }
}

/**
 * Starts the app again in a fresh process, so the level-up banners do not announce every
 * level the demo data jumped to.
 */
private fun restartApp(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
    context.startActivity(Intent.makeRestartActivityTask(intent.component))
    Runtime.getRuntime().exit(0)
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AppInfoFooter(onSecretHold: () -> Unit) {
    val currentOnSecretHold by rememberUpdatedState(onSecretHold)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.MilitaryTech,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            coroutineScope {
                                val hold = launch {
                                    delay(SECRET_HOLD_MILLIS)
                                    currentOnSecretHold()
                                }
                                tryAwaitRelease()
                                hold.cancel()
                            }
                        },
                    )
                },
            )
            Text(
                text = stringResource(R.string.settings_app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private const val SECRET_HOLD_MILLIS = 5_000L

private val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
        ThemeMode.SYSTEM -> R.string.settings_theme_system
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorThemePicker(
    themes: List<ColorTheme>,
    selected: ColorTheme,
    darkTheme: Boolean,
    onSelect: (ColorTheme) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        themes.forEach { theme ->
            ColorThemeSwatch(
                theme = theme,
                isSelected = theme == selected,
                darkTheme = darkTheme,
                onClick = { onSelect(theme) },
            )
        }
    }
}

/**
 * A round preview of a theme: its background as a ring, with the primary color on top and
 * the secondary and tertiary colors below. The selected one grows and gets a check mark.
 */
@Composable
private fun ColorThemeSwatch(
    theme: ColorTheme,
    isSelected: Boolean,
    darkTheme: Boolean,
    onClick: () -> Unit,
) {
    val scheme = if (theme == ColorTheme.DYNAMIC && isDynamicColorSupported) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        colorSchemeFor(theme, darkTheme)
    }
    val scale by animateFloatAsState(if (isSelected) 1.1f else 1f, label = "swatchScale")
    val ringWidth by animateDpAsState(if (isSelected) 3.dp else 1.dp, label = "swatchRing")

    Column(
        modifier = Modifier
            // Wide enough for the longest label, "Naplemente", on one line.
            .width(72.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .scale(scale)
                .border(
                    width = ringWidth,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                )
                .padding(4.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(40.dp)) {
                drawRect(scheme.background)
                drawRect(scheme.primary, size = Size(size.width, size.height / 2))
                drawRect(
                    scheme.secondary,
                    topLeft = Offset(0f, size.height / 2),
                    size = Size(size.width / 2, size.height / 2),
                )
                drawRect(
                    scheme.tertiary,
                    topLeft = Offset(size.width / 2, size.height / 2),
                    size = Size(size.width / 2, size.height / 2),
                )
            }
            when {
                isSelected -> Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(20.dp),
                )

                theme == ColorTheme.DYNAMIC -> Icon(
                    Icons.Filled.Wallpaper,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = stringResource(theme.labelRes),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
