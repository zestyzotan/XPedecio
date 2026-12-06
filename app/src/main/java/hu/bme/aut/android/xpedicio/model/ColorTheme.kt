package hu.bme.aut.android.xpedicio.model

import androidx.annotation.StringRes
import hu.bme.aut.android.xpedicio.R

/** The headings color themes are grouped under in the settings. */
enum class ColorThemeGroup(@StringRes val titleRes: Int) {
    BASIC(R.string.theme_group_basic),
    COLORS(R.string.theme_group_colors),
    BRANDS(R.string.theme_group_brands),
    EDITORS(R.string.theme_group_editors),
}

/** The app's color palette, chosen in the settings. The colors live in `ui.theme.ColorThemes`. */
enum class ColorTheme(@StringRes val labelRes: Int, val group: ColorThemeGroup) {
    /** Colors taken from the wallpaper (Android 12+). */
    DYNAMIC(R.string.theme_dynamic, ColorThemeGroup.BASIC),
    DEFAULT(R.string.theme_default, ColorThemeGroup.BASIC),

    OCEAN(R.string.theme_ocean, ColorThemeGroup.COLORS),
    FOREST(R.string.theme_forest, ColorThemeGroup.COLORS),
    SUNSET(R.string.theme_sunset, ColorThemeGroup.COLORS),
    RUBY(R.string.theme_ruby, ColorThemeGroup.COLORS),
    ROSE(R.string.theme_rose, ColorThemeGroup.COLORS),
    GRAPHITE(R.string.theme_graphite, ColorThemeGroup.COLORS),

    CLAUDE(R.string.theme_claude, ColorThemeGroup.BRANDS),
    SPOTIFY(R.string.theme_spotify, ColorThemeGroup.BRANDS),
    NETFLIX(R.string.theme_netflix, ColorThemeGroup.BRANDS),
    DISCORD(R.string.theme_discord, ColorThemeGroup.BRANDS),
    GITHUB(R.string.theme_github, ColorThemeGroup.BRANDS),
    DUOLINGO(R.string.theme_duolingo, ColorThemeGroup.BRANDS),

    GRUVBOX(R.string.theme_gruvbox, ColorThemeGroup.EDITORS),
    MONOKAI_RISTRETTO(R.string.theme_monokai_ristretto, ColorThemeGroup.EDITORS),
    CATPPUCCIN(R.string.theme_catppuccin, ColorThemeGroup.EDITORS),
}
