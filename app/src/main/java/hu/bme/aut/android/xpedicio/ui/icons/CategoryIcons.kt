package hu.bme.aut.android.xpedicio.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.ui.graphics.vector.ImageVector
import hu.bme.aut.android.xpedicio.model.Category

/** The icon of each category. */
object CategoryIcons {

    fun iconFor(category: Category): ImageVector = when (category) {
        Category.BODY -> Icons.Filled.FitnessCenter
        Category.MIND -> Icons.Filled.Psychology
        Category.SOUL -> Icons.Filled.SelfImprovement
        Category.SOCIAL -> Icons.Filled.Groups
        Category.CREATIVITY -> Icons.Filled.Brush
    }
}
