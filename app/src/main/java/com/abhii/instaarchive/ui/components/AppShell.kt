package com.abhii.instaarchive.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.AppRoute
import com.abhii.instaarchive.data.NavDirection
import com.abhii.instaarchive.data.SettingsCategory
import com.abhii.instaarchive.data.ToastItem
import com.abhii.instaarchive.data.TranslationDict
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.MotionTokens
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily
import com.abhii.instaarchive.ui.theme.rememberAnimationsEnabled

private data class TopLevelTab(
    val route: AppRoute,
    @DrawableRes val iconRes: Int,
    val label: (TranslationDict) -> String
)

private val TOP_LEVEL_TABS = listOf(
    TopLevelTab(AppRoute.HOME, R.drawable.ic_lucide_home) { it.nav.home },
    TopLevelTab(AppRoute.CONVERT, R.drawable.ic_lucide_arrow_left_right) { it.nav.convert },
    TopLevelTab(AppRoute.SETTINGS, R.drawable.ic_lucide_settings) { it.nav.settings }
)

private data class ScreenSnapshot(
    val key: String,
    val route: AppRoute,
    val settingsCategory: SettingsCategory?,
    val isTopLevel: Boolean
)

private fun isTopLevelView(route: AppRoute, settingsCategory: SettingsCategory?): Boolean =
    route == AppRoute.HOME ||
        route == AppRoute.CONVERT ||
        (route == AppRoute.SETTINGS && settingsCategory == null)

class AppNavController {
    private val backStack = mutableStateListOf(AppRoute.HOME)
    var settingsCategory by mutableStateOf<SettingsCategory?>(null)
        private set
    var navDirection by mutableStateOf(NavDirection.FORWARD)
        private set

    val currentRoute: AppRoute
        get() = backStack.last()

    val canHandleBack: Boolean
        get() = backStack.size > 1 ||
            (currentRoute == AppRoute.SETTINGS && settingsCategory != null) ||
            currentRoute != AppRoute.HOME

    fun navigate(nextRoute: AppRoute) {
        val current = currentRoute
        if (current == nextRoute) {
            if (nextRoute == AppRoute.SETTINGS && settingsCategory != null) {
                navDirection = NavDirection.BACKWARD
                settingsCategory = null
            }
            return
        }

        if (nextRoute.isTopLevelTab) {
            val fromIdx = current.tabIndex
            val toIdx = nextRoute.tabIndex
            navDirection = if (toIdx <= fromIdx) NavDirection.BACKWARD else NavDirection.FORWARD
            if (nextRoute == AppRoute.SETTINGS) {
                settingsCategory = null
            }
            backStack.clear()
            backStack.add(nextRoute)
            return
        }

        navDirection = NavDirection.FORWARD
        backStack.add(nextRoute)
    }

    fun selectSettingsCategory(category: SettingsCategory?) {
        navDirection = if (category == null) NavDirection.BACKWARD else NavDirection.FORWARD
        settingsCategory = category
    }

    fun goBack() {
        navDirection = NavDirection.BACKWARD
        if (currentRoute == AppRoute.SETTINGS && settingsCategory != null) {
            settingsCategory = null
            return
        }
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else if (currentRoute != AppRoute.HOME) {
            backStack.clear()
            backStack.add(AppRoute.HOME)
        }
    }
}

@Composable
fun rememberAppNavController(): AppNavController = remember { AppNavController() }

private fun resolveSubScreenTitle(
    route: AppRoute,
    settingsCategory: SettingsCategory?,
    t: TranslationDict
): String {
    if (route == AppRoute.SETTINGS && settingsCategory != null) {
        return when (settingsCategory) {
            SettingsCategory.APPEARANCE -> t.settings.appearance
            SettingsCategory.BEHAVIOUR -> t.settings.behaviour
            SettingsCategory.NOTIFICATION -> t.settings.notification
            SettingsCategory.UPDATES -> t.settings.updates
            SettingsCategory.ABOUT -> t.settings.about
        }
    }
    return when (route) {
        AppRoute.TOOL_MERGE -> t.routes.merge
        AppRoute.TOOL_COMPARE -> t.routes.compare
        AppRoute.TOOL_IMPROVE_SIZE -> t.routes.improveSize
        AppRoute.TOOL_FLAG_ANALYSER -> t.routes.flagAnalyser
        AppRoute.TOOL_JSON_CREATOR -> t.routes.jsonCreator
        AppRoute.TOOL_MAPPING_COMPARE -> t.routes.compareMapping
        AppRoute.TOOL_JSON_TO_ZIP -> t.routes.jsonToZip
        AppRoute.TOOL_ZIP_TO_JSON -> t.routes.zipToJson
        AppRoute.TOOL_IBACKUP_TO_JSON -> t.routes.ibackupToJson
        AppRoute.TOOL_JSON_TO_IBACKUP -> t.routes.jsonToIbackup
        AppRoute.TOOL_ECLIPSE_CONVERT -> t.routes.eclipseConvert
        AppRoute.TOOL_JSON_TO_AIR -> t.routes.jsonToAir
        AppRoute.TOOL_AIR_TO_JSON -> t.routes.airToJson
        AppRoute.CREDITS -> t.routes.credits
        AppRoute.CONTRIBUTORS -> t.routes.contributors
        AppRoute.ABOUT -> t.routes.about
        AppRoute.DEVELOPER -> t.routes.developer
        else -> ""
    }
}

private fun resolveTopLevelTitle(route: AppRoute, t: TranslationDict): String = when (route) {
    AppRoute.HOME -> "Insta Archive"
    AppRoute.CONVERT -> t.nav.convert
    AppRoute.SETTINGS -> t.settings.title
    else -> "Insta Archive"
}

@Composable
fun AppShell(
    navController: AppNavController,
    t: TranslationDict,
    toasts: List<ToastItem>,
    onDismissToast: (Long) -> Unit,
    onToggleTheme: () -> Unit,
    hasSettingsBadge: Boolean = false,
    renderView: @Composable (AppRoute, SettingsCategory?) -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val animationsEnabled = rememberAnimationsEnabled()

    val route = navController.currentRoute
    val settingsCategory = navController.settingsCategory
    val isTopLevel = isTopLevelView(route, settingsCategory)
    val currentKey = "${route.path}-${settingsCategory?.name ?: ""}"
    val currentSnapshot = remember(currentKey, route, settingsCategory, isTopLevel) {
        ScreenSnapshot(currentKey, route, settingsCategory, isTopLevel)
    }

    BackHandler(enabled = navController.canHandleBack) {
        navController.goBack()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        val isWideScreen = maxWidth >= 768.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Desktop / Tablet Sidebar (256dp wide)
            if (isWideScreen) {
                SidebarNavigation(
                    currentRoute = route,
                    t = t,
                    onSelectTab = { navController.navigate(it) },
                    onLogoClick = { navController.navigate(AppRoute.HOME) }
                )
            }

            // Main Content Column
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .imePadding()
            ) {
                // Unified tab-switching horizontal slide + fade for every screen
                AnimatedContent(
                    targetState = currentSnapshot,
                    modifier = Modifier.fillMaxSize(),
                    contentKey = { it.key },
                    transitionSpec = {
                        if (!animationsEnabled) {
                            (EnterTransition.None togetherWith ExitTransition.None)
                                .using(SizeTransform(clip = false))
                        } else {
                            val isForward = navController.navDirection == NavDirection.FORWARD
                            val dirSign = if (isForward) 1 else -1

                            val enterSlide = slideInHorizontally(
                                animationSpec = tween(
                                    durationMillis = MotionTokens.SCREEN_ENTER_MS,
                                    easing = MotionTokens.M3EmphasizedDecelerate
                                ),
                                initialOffsetX = { fullWidth ->
                                    dirSign * (fullWidth / 14)
                                }
                            )
                            val enterFade = fadeIn(
                                animationSpec = tween(
                                    durationMillis = MotionTokens.SCREEN_ENTER_FADE_MS,
                                    delayMillis = MotionTokens.SCREEN_ENTER_FADE_DELAY_MS,
                                    easing = MotionTokens.M3EmphasizedDecelerate
                                )
                            )
                            val enterScale = scaleIn(
                                initialScale = MotionTokens.SCREEN_ENTER_SCALE,
                                animationSpec = tween(
                                    durationMillis = MotionTokens.SCREEN_ENTER_MS,
                                    easing = MotionTokens.M3EmphasizedDecelerate
                                )
                            )
                            val exitSlide = slideOutHorizontally(
                                animationSpec = tween(
                                    durationMillis = MotionTokens.SCREEN_EXIT_MS,
                                    easing = MotionTokens.M3EmphasizedAccelerate
                                ),
                                targetOffsetX = { fullWidth ->
                                    -dirSign * (fullWidth / 18)
                                }
                            )
                            val exitFade = fadeOut(
                                animationSpec = tween(
                                    durationMillis = MotionTokens.SCREEN_EXIT_FADE_MS,
                                    easing = MotionTokens.M3EmphasizedAccelerate
                                )
                            )
                            val exitScale = scaleOut(
                                targetScale = MotionTokens.SCREEN_EXIT_SCALE,
                                animationSpec = tween(
                                    durationMillis = MotionTokens.SCREEN_EXIT_MS,
                                    easing = MotionTokens.M3EmphasizedAccelerate
                                )
                            )
                            (enterSlide + enterFade + enterScale togetherWith exitSlide + exitFade + exitScale).apply {
                                targetContentZIndex = 1f
                            }.using(SizeTransform(clip = false))
                        }
                    },
                    label = "screenTransition"
                ) { snapshot ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.bg)
                    ) {
                        if (snapshot.isTopLevel) {
                            TopLevelHeaderBar(
                                title = resolveTopLevelTitle(snapshot.route, t),
                                isWideScreen = isWideScreen,
                                onToggleTheme = onToggleTheme
                            )
                        } else {
                            PaprivoTopBar(
                                title = resolveSubScreenTitle(snapshot.route, snapshot.settingsCategory, t),
                                onBackClick = { navController.goBack() },
                                isWideScreen = isWideScreen,
                                actions = {
                                    ThemeToggleIconButton(onClick = onToggleTheme)
                                }
                            )
                        }
                        ScreenContentContainer(
                            isTopLevel = snapshot.isTopLevel,
                            isWideScreen = isWideScreen,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            renderView(snapshot.route, snapshot.settingsCategory)
                        }
                    }
                }
            }
        }

        // Mobile Bottom Navigation Bar (fade synced with tab-switch timing, no vertical jump)
        AnimatedVisibility(
            visible = !isWideScreen && isTopLevel,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = if (animationsEnabled) {
                fadeIn(
                    tween(
                        durationMillis = MotionTokens.SCREEN_ENTER_FADE_MS,
                        delayMillis = MotionTokens.SCREEN_ENTER_FADE_DELAY_MS,
                        easing = MotionTokens.M3EmphasizedDecelerate
                    )
                )
            } else {
                EnterTransition.None
            },
            exit = if (animationsEnabled) {
                fadeOut(
                    tween(
                        durationMillis = MotionTokens.SCREEN_EXIT_FADE_MS,
                        easing = MotionTokens.M3EmphasizedAccelerate
                    )
                )
            } else {
                ExitTransition.None
            }
        ) {
            MobileBottomNavBar(
                currentRoute = route,
                t = t,
                hasSettingsBadge = hasSettingsBadge,
                onSelectTab = { target ->
                    if (route != target) navController.navigate(target)
                }
            )
        }

        ToastContainer(
            toasts = toasts,
            onDismiss = onDismissToast,
            isWideScreen = isWideScreen
        )
    }
}

@Composable
private fun ScreenContentContainer(
    isTopLevel: Boolean,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val scrollState = rememberScrollState()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .verticalScroll(scrollState),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 768.dp)
                .padding(
                    start = if (isWideScreen) 32.dp else 20.dp,
                    end = if (isWideScreen) 32.dp else 20.dp,
                    top = if (isTopLevel) 12.dp else 20.dp,
                    bottom = when {
                        isTopLevel && isWideScreen -> 48.dp
                        isTopLevel -> 124.dp
                        else -> 56.dp
                    }
                )
                .navigationBarsPadding()
        ) {
            content()
        }
    }
}

@Composable
private fun TopLevelHeaderBar(
    title: String,
    isWideScreen: Boolean,
    onToggleTheme: () -> Unit
) {
    val colors = InstaArchiveTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bg)
            .statusBarsPadding()
            .height(if (isWideScreen) 76.dp else 66.dp)
            .padding(horizontal = if (isWideScreen) 28.dp else 16.dp)
    ) {
        // Centered page title
        Text(
            text = title,
            style = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isWideScreen) 26.sp else 22.sp,
                letterSpacing = (-0.44).sp,
                color = colors.onSurface,
                textAlign = TextAlign.Center
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp)
        )

        // Top-right theme switch (Sun for light, Moon for dark)
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            ThemeToggleIconButton(onClick = onToggleTheme)
        }
    }
}

@Composable
fun ThemeToggleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
        label = "themeBtnScale"
    )

    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .background(if (pressed) colors.surfaceHigh else colors.surface)
            .border(1.dp, colors.outlineVariant, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = colors.isDark,
            transitionSpec = {
                if (!animationsEnabled) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.7f, animationSpec = tween(220))) togetherWith
                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.7f, animationSpec = tween(140)))
                }
            },
            label = "themeToggleIcon"
        ) { isDark ->
            Icon(
                painter = painterResource(
                    id = if (isDark) R.drawable.ic_lucide_moon else R.drawable.ic_lucide_sun
                ),
                contentDescription = if (isDark) {
                    LocalTranslations.current.settings.themeDark
                } else {
                    LocalTranslations.current.settings.themeLight
                },
                tint = colors.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SidebarNavigation(
    currentRoute: AppRoute,
    t: TranslationDict,
    onSelectTab: (AppRoute) -> Unit,
    onLogoClick: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val dividerColor = colors.outlineVariant

    Column(
        modifier = Modifier
            .width(256.dp)
            .fillMaxHeight()
            .background(colors.surface)
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(
                    color = dividerColor,
                    start = Offset(size.width - stroke / 2f, 0f),
                    end = Offset(size.width - stroke / 2f, size.height),
                    strokeWidth = stroke
                )
            }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        performSoftHaptic(view, hapticEnabled)
                        onLogoClick()
                    }
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = "Insta Archive",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
            )
            Text(
                text = "Insta Archive",
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    letterSpacing = (-0.25).sp,
                    color = colors.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TOP_LEVEL_TABS.forEach { tab ->
                val selected = currentRoute.tabIndex == tab.route.tabIndex
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.96f else 1f,
                    animationSpec = MotionTokens.expressiveFloatSpring(),
                    label = "sidebarItemPress"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(
                            when {
                                selected -> colors.primaryContainer
                                pressed -> colors.surfaceHigh
                                else -> Color.Transparent
                            }
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                performSoftHaptic(view, hapticEnabled)
                                onSelectTab(tab.route)
                            }
                        )
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val fg = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
                    Icon(
                        painter = painterResource(id = tab.iconRes),
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tab.label(t),
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = fg
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileBottomNavBar(
    currentRoute: AppRoute,
    t: TranslationDict,
    hasSettingsBadge: Boolean,
    onSelectTab: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val animationsEnabled = rememberAnimationsEnabled()

    val pillFill = if (colors.isDark) {
        Color(0xFF1A1A1D).copy(alpha = 0.86f)
    } else {
        Color.White.copy(alpha = 0.90f)
    }
    val rimBrush = if (colors.isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.14f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.98f),
                Color.Black.copy(alpha = 0.08f),
                Color.Black.copy(alpha = 0.12f)
            )
        )
    }
    val indicatorColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.Black.copy(alpha = 0.085f)
    }
    val shadowAmbient = Color.Black.copy(alpha = if (colors.isDark) 0.55f else 0.12f)
    val shadowSpot = Color.Black.copy(alpha = if (colors.isDark) 0.65f else 0.16f)

    val selectedIndex = TOP_LEVEL_TABS.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 312.dp)
                .height(64.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = CircleShape,
                    ambientColor = shadowAmbient,
                    spotColor = shadowSpot
                )
                .clip(CircleShape)
                .background(pillFill)
                .border(width = 1.dp, brush = rimBrush, shape = CircleShape)
                .padding(5.dp)
        ) {
            val itemWidth = maxWidth / TOP_LEVEL_TABS.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = if (animationsEnabled) MotionTokens.expressiveDpSpring() else tween(0),
                label = "floatingNavIndicator"
            )

            // Sliding frosted active capsule
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(indicatorColor)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TOP_LEVEL_TABS.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()

                    val iconTint by animateColorAsState(
                        targetValue = if (selected) colors.onSurface else colors.onSurface.copy(alpha = 0.72f),
                        animationSpec = tween(durationMillis = if (animationsEnabled) 180 else 0),
                        label = "floatingNavTint"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = when {
                            pressed -> 0.86f
                            selected -> 1.06f
                            else -> 1f
                        },
                        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
                        label = "floatingNavScale"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = {
                                    performSoftHaptic(view, hapticEnabled)
                                    onSelectTab(tab.route)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                        ) {
                            Icon(
                                painter = painterResource(id = tab.iconRes),
                                contentDescription = tab.label(t),
                                tint = iconTint,
                                modifier = Modifier.size(24.dp)
                            )
                            if (tab.route == AppRoute.SETTINGS && hasSettingsBadge) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 5.dp, y = 2.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF3B30))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
