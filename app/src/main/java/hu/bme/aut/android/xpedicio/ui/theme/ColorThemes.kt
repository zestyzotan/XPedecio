package hu.bme.aut.android.xpedicio.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import hu.bme.aut.android.xpedicio.model.ColorTheme
import kotlin.math.max
import kotlin.math.min

/**
 * The key colors of a palette in one brightness. The rest of the Material color scheme
 * (containers, surfaces, outlines, "on" colors) is derived from them in [toColorScheme].
 */
private data class Palette(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
)

private data class ThemeColors(val light: Palette, val dark: Palette)

private val themeColors: Map<ColorTheme, ThemeColors> = mapOf(
    ColorTheme.OCEAN to ThemeColors(
        light = Palette(Color(0xFF0061A4), Color(0xFF00838F), Color(0xFF5B5EA6), Color(0xFFF8FAFF)),
        dark = Palette(Color(0xFF9ECAFF), Color(0xFF7FD8E2), Color(0xFFC0C1FF), Color(0xFF0F1419)),
    ),
    ColorTheme.FOREST to ThemeColors(
        light = Palette(Color(0xFF2E6B30), Color(0xFF52634F), Color(0xFF39656B), Color(0xFFF7FBF2)),
        dark = Palette(Color(0xFF95D78F), Color(0xFFB9CCB4), Color(0xFFA1CED5), Color(0xFF10140F)),
    ),
    ColorTheme.SUNSET to ThemeColors(
        light = Palette(Color(0xFFB04A00), Color(0xFFC2185B), Color(0xFF8D6E00), Color(0xFFFFF8F5)),
        dark = Palette(Color(0xFFFFB68F), Color(0xFFFFB0C8), Color(0xFFEFC15C), Color(0xFF1A120D)),
    ),
    ColorTheme.RUBY to ThemeColors(
        light = Palette(Color(0xFFB3261E), Color(0xFF775652), Color(0xFF715B2E), Color(0xFFFFF8F7)),
        dark = Palette(Color(0xFFFFB4AB), Color(0xFFE7BDB7), Color(0xFFDFC38C), Color(0xFF1A1110)),
    ),
    ColorTheme.ROSE to ThemeColors(
        light = Palette(Color(0xFFB0306A), Color(0xFF8E4585), Color(0xFF7C5800), Color(0xFFFFF8F8)),
        dark = Palette(Color(0xFFFFB0CB), Color(0xFFFFADF2), Color(0xFFF7BD48), Color(0xFF1A1114)),
    ),
    ColorTheme.GRAPHITE to ThemeColors(
        light = Palette(Color(0xFF3F4A56), Color(0xFF5E5E62), Color(0xFF4F5B66), Color(0xFFF9F9FB)),
        dark = Palette(Color(0xFFBCC8D6), Color(0xFFC7C6CA), Color(0xFFB7C4CF), Color(0xFF121314)),
    ),
    // Brand-inspired palettes: the brand's signature color on its usual background.
    ColorTheme.CLAUDE to ThemeColors(
        light = Palette(Color(0xFFC15F3C), Color(0xFF8A7F6E), Color(0xFF6A9BCC), Color(0xFFF4F3EE)),
        dark = Palette(Color(0xFFD97757), Color(0xFFB1ADA1), Color(0xFF8FB5DB), Color(0xFF262624)),
    ),
    ColorTheme.SPOTIFY to ThemeColors(
        light = Palette(Color(0xFF138A3E), Color(0xFF535353), Color(0xFF7358FF), Color(0xFFFFFFFF)),
        dark = Palette(Color(0xFF1ED760), Color(0xFFB3B3B3), Color(0xFFA594FF), Color(0xFF121212)),
    ),
    ColorTheme.NETFLIX to ThemeColors(
        light = Palette(Color(0xFFC11119), Color(0xFF564D4D), Color(0xFF8C6B00), Color(0xFFFFFFFF)),
        dark = Palette(Color(0xFFE50914), Color(0xFFB3B3B3), Color(0xFFF5C518), Color(0xFF141414)),
    ),
    ColorTheme.DISCORD to ThemeColors(
        light = Palette(Color(0xFF4752C4), Color(0xFF4E5058), Color(0xFF248046), Color(0xFFF2F3F5)),
        dark = Palette(Color(0xFF7984F5), Color(0xFFB5BAC1), Color(0xFF57F287), Color(0xFF313338)),
    ),
    ColorTheme.GITHUB to ThemeColors(
        light = Palette(Color(0xFF1F883D), Color(0xFF0969DA), Color(0xFF8250DF), Color(0xFFFFFFFF)),
        dark = Palette(Color(0xFF3FB950), Color(0xFF58A6FF), Color(0xFFBC8CFF), Color(0xFF0D1117)),
    ),
    ColorTheme.DUOLINGO to ThemeColors(
        light = Palette(Color(0xFF3C8A02), Color(0xFF1899D6), Color(0xFFE08600), Color(0xFFFFFFFF)),
        dark = Palette(Color(0xFF58CC02), Color(0xFF1CB0F6), Color(0xFFFF9600), Color(0xFF131F24)),
    ),
    // Popular code editor color schemes.
    ColorTheme.GRUVBOX to ThemeColors(
        light = Palette(Color(0xFFAF3A03), Color(0xFF427B58), Color(0xFF076678), Color(0xFFFBF1C7)),
        dark = Palette(Color(0xFFFE8019), Color(0xFF8EC07C), Color(0xFF83A598), Color(0xFF282828)),
    ),
    // Ristretto only has a dark variant; the light one uses its foreground as background.
    ColorTheme.MONOKAI_RISTRETTO to ThemeColors(
        light = Palette(Color(0xFFC2405A), Color(0xFFB0602F), Color(0xFF3E8C7F), Color(0xFFFFF1F3)),
        dark = Palette(Color(0xFFFD6883), Color(0xFFF9CC6C), Color(0xFF85DACC), Color(0xFF2C2525)),
    ),
    // Catppuccin Latte (light) and Mocha (dark).
    ColorTheme.CATPPUCCIN to ThemeColors(
        light = Palette(Color(0xFF8839EF), Color(0xFF1E66F5), Color(0xFFEA76CB), Color(0xFFEFF1F5)),
        dark = Palette(Color(0xFFCBA6F7), Color(0xFF89B4FA), Color(0xFFF5C2E7), Color(0xFF1E1E2E)),
    ),
)

private val DefaultLight = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
)

private val DefaultDark = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
)

private val DarkContent = Color(0xFF1B1B1F)
private val LightContent = Color(0xFFF2F0F4)

private fun contrast(a: Color, b: Color): Float {
    val l1 = a.luminance()
    val l2 = b.luminance()
    return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

/** The more readable of a dark and a light text color on [background]. */
private fun contentColorOn(background: Color): Color =
    if (contrast(DarkContent, background) >= contrast(LightContent, background)) DarkContent
    else LightContent

private fun Palette.toColorScheme(dark: Boolean): ColorScheme {
    val onBackground = contentColorOn(background)
    // Containers are the key colors toned towards the background.
    val containerMix = if (dark) 0.65f else 0.78f
    fun container(color: Color) = lerp(color, background, containerMix)
    fun onContainer(color: Color) = lerp(color, onBackground, if (dark) 0.55f else 0.6f)
    // Surface levels step from the background towards the text color.
    fun surfaceLevel(step: Float) = lerp(background, onBackground, step)

    val primaryContainer = container(primary)
    val secondaryContainer = container(secondary)
    val tertiaryContainer = container(tertiary)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = contentColorOn(primary),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onContainer(primary),
        inversePrimary = lerp(primary, if (dark) Color.Black else Color.White, 0.4f),
        secondary = secondary,
        onSecondary = contentColorOn(secondary),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onContainer(secondary),
        tertiary = tertiary,
        onTertiary = contentColorOn(tertiary),
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onContainer(tertiary),
        background = background,
        onBackground = onBackground,
        surface = background,
        onSurface = onBackground,
        surfaceVariant = lerp(surfaceLevel(0.1f), primary, 0.06f),
        onSurfaceVariant = lerp(onBackground, background, 0.3f),
        surfaceTint = primary,
        surfaceDim = surfaceLevel(if (dark) 0f else 0.08f),
        surfaceBright = surfaceLevel(if (dark) 0.12f else 0f),
        surfaceContainerLowest = if (dark) lerp(background, Color.Black, 0.3f) else background,
        surfaceContainerLow = surfaceLevel(0.03f),
        surfaceContainer = surfaceLevel(0.05f),
        surfaceContainerHigh = surfaceLevel(0.08f),
        surfaceContainerHighest = surfaceLevel(0.11f),
        inverseSurface = onBackground,
        inverseOnSurface = background,
        outline = lerp(onBackground, background, 0.5f),
        outlineVariant = lerp(onBackground, background, 0.8f),
    )
}

/** The color scheme of [theme]; [ColorTheme.DYNAMIC] is resolved by the caller. */
fun colorSchemeFor(theme: ColorTheme, dark: Boolean): ColorScheme {
    val colors = themeColors[theme]
        ?: return if (dark) DefaultDark else DefaultLight
    return if (dark) colors.dark.toColorScheme(dark = true) else colors.light.toColorScheme(dark = false)
}
