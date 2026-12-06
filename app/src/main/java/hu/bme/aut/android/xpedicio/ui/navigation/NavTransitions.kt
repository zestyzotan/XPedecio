package hu.bme.aut.android.xpedicio.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry

/**
 * Screen transitions for the NavHost: every navigation, including going back and the
 * predictive back swipe, is a short cross-fade. This replaces Navigation's default back
 * animation, which shrinks the leaving screen.
 */
object NavTransitions {

    private const val DURATION = 400

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        fadeIn(tween(DURATION, easing = FastOutSlowInEasing))
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        fadeOut(tween(DURATION, easing = FastOutSlowInEasing))
    }
}
