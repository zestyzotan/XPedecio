package hu.bme.aut.android.xpedicio

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import hu.bme.aut.android.xpedicio.model.ColorTheme
import hu.bme.aut.android.xpedicio.ui.theme.colorSchemeFor
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ColorThemeContrastTest {

    private fun contrast(a: Color, b: Color): Float {
        val l1 = a.luminance()
        val l2 = b.luminance()
        return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
    }

    @Test
    fun everyThemeHasReadableText() {
        val problems = mutableListOf<String>()
        ColorTheme.entries.filter { it != ColorTheme.DYNAMIC }.forEach { theme ->
            listOf(false, true).forEach { dark ->
                val s = colorSchemeFor(theme, dark)
                val mode = if (dark) "dark" else "light"
                fun check(name: String, fg: Color, bg: Color, minimum: Float) {
                    val ratio = contrast(fg, bg)
                    if (ratio < minimum) problems += "$theme/$mode $name: %.2f".format(ratio)
                }
                check("onBackground", s.onBackground, s.background, 7f)
                check("onPrimary", s.onPrimary, s.primary, 3f)
                check("onPrimaryContainer", s.onPrimaryContainer, s.primaryContainer, 3f)
                check("onSecondaryContainer", s.onSecondaryContainer, s.secondaryContainer, 3f)
                check("primary on surface", s.primary, s.surface, 3f)
                check("onSurfaceVariant", s.onSurfaceVariant, s.surface, 4.5f)
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
