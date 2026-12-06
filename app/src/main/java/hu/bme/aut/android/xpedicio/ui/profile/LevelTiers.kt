package hu.bme.aut.android.xpedicio.ui.profile

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import hu.bme.aut.android.xpedicio.R

/** How the border of the overall level card is drawn. */
enum class TierBorder { Solid, Gradient, Rainbow }

/**
 * A rank of the overall level card: from [minLevel] on, the card is decorated with these
 * effects. Higher tiers keep the effects of the lower ones and add more.
 */
data class LevelTier(
    val minLevel: Int,
    @param:StringRes val nameRes: Int,
    /** The tier's palette; the first color leads (border, glow). */
    val colors: List<Color>,
    val border: TierBorder,
    /** 0: none, 1: steady glow around the card, 2: pulsing glow. */
    val glow: Int = 0,
    /** Bright streaks running around the border. */
    val comets: Int = 0,
    /** Twinkling stars inside the card. */
    val sparkles: Int = 0,
    /** Embers rising inside the card. */
    val embers: Int = 0,
    /** A band of light sweeping across the card now and then. */
    val shimmer: Boolean = false,
    /** Seconds between explosions inside the card; 0 for none. */
    val burstEvery: Float = 0f,
    /** Explosions also send out a shockwave ring. */
    val shockwave: Boolean = false,
    /** A slowly swirling nebula behind the content. */
    val nebula: Boolean = false,
    /** The level number is painted with the palette. */
    val gradientText: Boolean = false,
)

private val Rainbow = listOf(
    Color(0xFFFF3B3B), Color(0xFFFF9F1C), Color(0xFFFFE14D),
    Color(0xFF2ECC71), Color(0xFF3B82F6), Color(0xFFA855F7),
)

/**
 * The tiers: every 10 levels up to 100, then further and further apart, so the later effects
 * take ever longer to earn.
 */
object LevelTiers {

    val all: List<LevelTier> = listOf(
        LevelTier(
            10, R.string.tier_bronze,
            listOf(Color(0xFFCD7F32), Color(0xFF8C5A2B), Color(0xFFE6A86B)),
            TierBorder.Solid,
        ),
        LevelTier(
            20, R.string.tier_silver,
            listOf(Color(0xFFAEB8C6), Color(0xFF7D8999), Color(0xFFF2F5F9)),
            TierBorder.Gradient,
        ),
        LevelTier(
            30, R.string.tier_gold,
            listOf(Color(0xFFFFC928), Color(0xFFE0A800), Color(0xFFFFF3B0)),
            TierBorder.Gradient, glow = 1,
        ),
        LevelTier(
            40, R.string.tier_emerald,
            listOf(Color(0xFF2ECC71), Color(0xFF0E9F6E), Color(0xFFA7F3D0)),
            TierBorder.Gradient, glow = 2,
        ),
        LevelTier(
            50, R.string.tier_sapphire,
            listOf(Color(0xFF3B82F6), Color(0xFF1E40AF), Color(0xFF93C5FD)),
            TierBorder.Gradient, glow = 2, comets = 1,
        ),
        LevelTier(
            60, R.string.tier_amethyst,
            listOf(Color(0xFFA855F7), Color(0xFF6D28D9), Color(0xFFE9D5FF)),
            TierBorder.Gradient, glow = 2, comets = 1, sparkles = 14,
        ),
        LevelTier(
            70, R.string.tier_ruby,
            listOf(Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFFFB4A2)),
            TierBorder.Gradient, glow = 2, comets = 1, sparkles = 14, embers = 14,
        ),
        LevelTier(
            80, R.string.tier_diamond,
            listOf(Color(0xFF38BDF8), Color(0xFFA5B4FC), Color(0xFFE0F2FE)),
            TierBorder.Gradient, glow = 2, comets = 1, sparkles = 20, embers = 14,
            shimmer = true,
        ),
        LevelTier(
            90, R.string.tier_phoenix,
            listOf(Color(0xFFFF7A18), Color(0xFFFF3D00), Color(0xFFFFD166)),
            TierBorder.Gradient, glow = 2, comets = 2, sparkles = 20, embers = 26,
            shimmer = true,
        ),
        LevelTier(
            100, R.string.tier_legend, Rainbow,
            TierBorder.Rainbow, glow = 2, comets = 2, sparkles = 24, embers = 26,
            shimmer = true, burstEvery = 4f,
        ),
        LevelTier(
            125, R.string.tier_myth,
            listOf(Color(0xFFF472B6), Color(0xFFA855F7), Color(0xFF38BDF8), Color(0xFFFFD700)),
            TierBorder.Rainbow, glow = 2, comets = 2, sparkles = 24, embers = 26,
            shimmer = true, burstEvery = 3.5f, shockwave = true, gradientText = true,
        ),
        LevelTier(
            150, R.string.tier_nebula,
            listOf(Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFF22D3EE)),
            TierBorder.Rainbow, glow = 2, comets = 2, sparkles = 28, embers = 26,
            shimmer = true, burstEvery = 3.5f, shockwave = true, nebula = true,
            gradientText = true,
        ),
        LevelTier(
            200, R.string.tier_cosmos,
            listOf(Color(0xFF6366F1), Color(0xFF9333EA), Color(0xFFF0ABFC), Color(0xFFFDE68A)),
            TierBorder.Rainbow, glow = 2, comets = 3, sparkles = 40, embers = 26,
            shimmer = true, burstEvery = 3f, shockwave = true, nebula = true,
            gradientText = true,
        ),
        LevelTier(
            300, R.string.tier_solar_flare,
            listOf(Color(0xFFFFB703), Color(0xFFFB8500), Color(0xFFFF006E), Color(0xFFFFFFFF)),
            TierBorder.Rainbow, glow = 2, comets = 3, sparkles = 40, embers = 36,
            shimmer = true, burstEvery = 2f, shockwave = true, nebula = true,
            gradientText = true,
        ),
        LevelTier(
            500, R.string.tier_infinity, Rainbow + Color.White,
            TierBorder.Rainbow, glow = 2, comets = 4, sparkles = 48, embers = 40,
            shimmer = true, burstEvery = 1.6f, shockwave = true, nebula = true,
            gradientText = true,
        ),
        LevelTier(
            1000, R.string.tier_divine,
            listOf(Color(0xFFFFD700), Color(0xFFFFFFFF), Color(0xFFFFE8A3), Color(0xFFB9F2FF)),
            TierBorder.Rainbow, glow = 2, comets = 5, sparkles = 56, embers = 48,
            shimmer = true, burstEvery = 1.2f, shockwave = true, nebula = true,
            gradientText = true,
        ),
    )

    /** The tier reached at [level], or null below the first one. */
    fun tierFor(level: Int): LevelTier? = all.lastOrNull { level >= it.minLevel }

    /** The next tier to reach after [level], or null once the last one is reached. */
    fun nextTier(level: Int): LevelTier? = all.firstOrNull { it.minLevel > level }
}
