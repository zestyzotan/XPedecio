package hu.bme.aut.android.xpedicio.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.model.Category
import hu.bme.aut.android.xpedicio.model.ColorTheme
import hu.bme.aut.android.xpedicio.ui.components.ExpandableFab
import hu.bme.aut.android.xpedicio.ui.components.FabMenuItem
import hu.bme.aut.android.xpedicio.ui.components.XpPicker
import hu.bme.aut.android.xpedicio.ui.icons.CategoryIcons
import hu.bme.aut.android.xpedicio.ui.theme.colorSchemeFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private enum class OnboardingPage(
    @StringRes val titleRes: Int,
    @StringRes val textRes: Int,
) {
    WELCOME(R.string.onboarding_welcome_title, R.string.onboarding_welcome_text),
    ADD(R.string.onboarding_add_title, R.string.onboarding_add_text),
    HABITS(R.string.onboarding_habits_title, R.string.onboarding_habits_text),
    XP_VALUE(R.string.onboarding_xp_value_title, R.string.onboarding_xp_value_text),
    XP(R.string.onboarding_xp_title, R.string.onboarding_xp_text),
    CATEGORIES(R.string.onboarding_categories_title, R.string.onboarding_categories_text),
    QUICK_ACTIONS(R.string.onboarding_actions_title, R.string.onboarding_actions_text),
    TIPS(R.string.onboarding_tips_title, R.string.onboarding_tips_text),
}

/**
 * The first-launch tutorial: a few swipeable pages, each with a small animated illustration
 * of the feature it explains. [onFinish] is called when the user finishes or skips it.
 */
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = OnboardingPage.entries
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                // Keeps its place on the last page so the layout does not jump.
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.graphicsLayer { alpha = if (isLastPage) 0f else 1f },
                    enabled = !isLastPage,
                ) {
                    Text(stringResource(R.string.onboarding_skip))
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { index ->
                PageContent(
                    page = pages[index],
                    isCurrent = pagerState.currentPage == index,
                    modifier = Modifier.pageTransition(pagerState, index),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PageIndicator(
                    pageCount = pages.size,
                    currentPage = pagerState.currentPage,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        if (isLastPage) onFinish()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                ) {
                    AnimatedContent(
                        targetState = isLastPage,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "nextLabel",
                    ) { last ->
                        Text(
                            stringResource(
                                if (last) R.string.onboarding_start else R.string.onboarding_next,
                            ),
                        )
                    }
                }
            }
        }
    }
}

/** Pages shrink and fade a little while being swiped away. */
private fun Modifier.pageTransition(state: PagerState, page: Int): Modifier = graphicsLayer {
    val offset = ((state.currentPage - page) + state.currentPageOffsetFraction).absoluteValue
        .coerceIn(0f, 1f)
    val scale = lerp(1f, 0.85f, offset)
    scaleX = scale
    scaleY = scale
    alpha = lerp(1f, 0.4f, offset)
}

@Composable
private fun PageContent(page: OnboardingPage, isCurrent: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (page) {
                OnboardingPage.WELCOME -> PulsingIcon(Icons.Filled.MilitaryTech)
                OnboardingPage.ADD -> AddIllustration(isCurrent)
                OnboardingPage.HABITS -> HabitIllustration(isCurrent)
                OnboardingPage.XP_VALUE -> XpValueIllustration(isCurrent)
                OnboardingPage.XP -> XpIllustration(isCurrent)
                OnboardingPage.CATEGORIES -> CategoriesIllustration()
                OnboardingPage.QUICK_ACTIONS -> QuickActionIllustration(isCurrent)
                OnboardingPage.TIPS -> TipsIllustration()
            }
        }
        Spacer(Modifier.height(32.dp))
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(page.textRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(if (selected) 24.dp else 8.dp, label = "dotWidth")
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
            )
        }
    }
}

@Composable
private fun PulsingIcon(icon: ImageVector) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )
    Box(
        modifier = Modifier
            .size(160.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(88.dp),
        )
    }
}

/** A habit row whose checkbox ticks itself, with "+10 XP" floating up. */
@Composable
private fun HabitIllustration(isCurrent: Boolean) {
    var checked by remember { mutableStateOf(false) }
    val floatUp = remember { Animatable(0f) }
    LaunchedEffect(isCurrent) {
        checked = false
        while (isCurrent) {
            delay(900)
            checked = true
            floatUp.snapTo(0f)
            floatUp.animateTo(1f, tween(900))
            delay(700)
            checked = false
        }
    }
    Box(contentAlignment = Alignment.Center) {
        DemoRow(
            icon = Icons.Filled.TaskAlt,
            title = stringResource(R.string.onboarding_demo_habit),
            subtitle = stringResource(R.string.onboarding_demo_habit_sub),
        ) {
            Checkbox(checked = checked, onCheckedChange = null)
        }
        if (checked) {
            Text(
                text = "+10 XP",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .graphicsLayer {
                        translationY = -60.dp.toPx() * floatUp.value
                        alpha = 1f - floatUp.value
                    },
            )
        }
    }
}

/** An XP bar that levels up twice, then loses a level. */
@Composable
private fun XpIllustration(isCurrent: Boolean) {
    val progress = remember { Animatable(0f) }
    var level by remember { mutableIntStateOf(1) }
    var lost by remember { mutableStateOf(false) }
    LaunchedEffect(isCurrent) {
        while (isCurrent) {
            repeat(2) {
                progress.animateTo(1f, tween(1_400, easing = LinearEasing))
                level++
                progress.snapTo(0f)
                delay(400)
            }
            progress.animateTo(0.3f, tween(500))
            // Losing XP drops the bar below zero: back to the previous level.
            lost = true
            progress.animateTo(0f, tween(300))
            level--
            progress.snapTo(0.85f)
            delay(1_100)
            lost = false
            progress.snapTo(0f)
            level = 1
        }
    }
    val container by animateColorAsState(
        if (lost) MaterialTheme.colorScheme.errorContainer
        else MaterialTheme.colorScheme.primaryContainer,
        label = "xpCard",
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (lost) Icons.AutoMirrored.Filled.TrendingDown
                    else Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                )
                Spacer(Modifier.width(8.dp))
                AnimatedContent(targetState = level, label = "level") { value ->
                    Text(
                        text = stringResource(R.string.profile_level, value),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** The five category icons bobbing up and down one after another. */
@Composable
private fun CategoriesIllustration() {
    val transition = rememberInfiniteTransition(label = "categories")
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Category.entries.forEachIndexed { index, category ->
            val offset by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(700, delayMillis = index * 120, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bob$index",
            )
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .graphicsLayer { translationY = -16.dp.toPx() * offset }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    CategoryIcons.iconFor(category),
                    contentDescription = stringResource(category.displayNameRes),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

/** A quick action whose + button gets pressed again and again, counting up. */
@Composable
private fun QuickActionIllustration(isCurrent: Boolean) {
    var count by remember { mutableIntStateOf(0) }
    val press = remember { Animatable(1f) }
    LaunchedEffect(isCurrent) {
        count = 0
        while (isCurrent) {
            delay(800)
            press.animateTo(0.8f, tween(80))
            count++
            press.animateTo(1f, tween(160))
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DemoRow(
            icon = Icons.Filled.Bolt,
            title = stringResource(R.string.onboarding_demo_action),
            subtitle = stringResource(R.string.onboarding_demo_action_sub, count),
        ) {
            FilledTonalIconButton(
                onClick = {},
                modifier = Modifier.graphicsLayer {
                    scaleX = press.value
                    scaleY = press.value
                },
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
        DemoRow(
            icon = Icons.Filled.Bolt,
            title = stringResource(R.string.onboarding_demo_bad_action),
            subtitle = stringResource(R.string.onboarding_demo_bad_action_sub),
        ) {
            FilledTonalIconButton(
                onClick = {},
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
            ) {
                Icon(Icons.Filled.Remove, contentDescription = null)
            }
        }
    }
}

/** The + button opening into its two options, again and again. */
@Composable
private fun AddIllustration(isCurrent: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(isCurrent) {
        expanded = false
        while (isCurrent) {
            delay(900)
            expanded = true
            delay(1_800)
            expanded = false
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        ExpandableFab(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            items = listOf(
                FabMenuItem(Icons.Filled.Bolt, stringResource(R.string.today_actions_add)) {},
                FabMenuItem(Icons.Filled.TaskAlt, stringResource(R.string.today_add)) {},
            ),
            openDescription = stringResource(R.string.fab_open),
            closeDescription = stringResource(R.string.fab_close),
        )
    }
}

/** The real XP wheel, rolling to a few example values; it can also be tried out. */
@Composable
private fun XpValueIllustration(isCurrent: Boolean) {
    var xp by remember { mutableIntStateOf(10) }
    var touched by remember { mutableStateOf(false) }
    LaunchedEffect(isCurrent, touched) {
        val examples = listOf(25, 5, 50, 15, 10)
        while (isCurrent && !touched) {
            for (value in examples) {
                delay(1_300)
                if (touched) break
                xp = value
            }
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.xp_amount, xp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(12.dp))
        XpPicker(
            value = xp,
            onValueChange = {
                // Once the user plays with the wheel, the demo stops rolling it.
                touched = true
                xp = it
            },
        )
    }
}

/** Swatches of a few color themes bobbing next to the reorder handle. */
@Composable
private fun TipsIllustration() {
    val dark = isSystemInDarkTheme()
    val themes = listOf(ColorTheme.CLAUDE, ColorTheme.GRUVBOX, ColorTheme.CATPPUCCIN)
    val transition = rememberInfiniteTransition(label = "swatches")
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PulsingIcon(Icons.Filled.DragHandle)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            themes.forEachIndexed { index, theme ->
                val scheme = colorSchemeFor(theme, dark)
                val offset by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        tween(800, delayMillis = index * 150, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "swatch$index",
                )
                Row(
                    modifier = Modifier.graphicsLayer { translationX = 10.dp.toPx() * offset },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(scheme.primary),
                    )
                    Text(
                        stringResource(theme.labelRes),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(icon, contentDescription = null)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            trailing()
        }
    }
}
