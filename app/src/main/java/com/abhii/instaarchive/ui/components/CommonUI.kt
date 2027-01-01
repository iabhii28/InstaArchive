package com.abhii.instaarchive.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.ToastItem
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.ui.theme.MotionTokens
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily
import com.abhii.instaarchive.ui.theme.rememberAnimationsEnabled
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.abhii.instaarchive.data.TranslationDict
import com.abhii.instaarchive.data.Translations
import kotlinx.coroutines.launch

val LocalTranslations = compositionLocalOf<TranslationDict> { Translations.fallback() }

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val colors = InstaArchiveTheme.colors
    Text(
        text = title,
        style = TextStyle(
            fontFamily = DmSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            letterSpacing = 0.13.sp,
            color = colors.primary
        ),
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp)
    )
}

/** Material 3 Expressive Grouped Card container (24dp radius, 1dp outlineVariant border & dividers) */
@Composable
fun M3GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun M3GroupDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = InstaArchiveTheme.colors.outlineVariant
    )
}

/** Exact Paprivo FeatureRow with unboxed 22dp Lucide icon and press scale feedback */
@Composable
fun FeatureRow(
    title: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
        label = "featureRowScale"
    )
    val rowBg by animateColorAsState(
        targetValue = if (pressed) colors.surfaceHigh else colors.surface,
        animationSpec = tween(durationMillis = if (animationsEnabled) 150 else 0),
        label = "featureRowBg"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(rowBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    onClick()
                }
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = colors.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!description.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        color = colors.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        if (trailingContent != null) {
            trailingContent()
        } else {
            Icon(
                painter = painterResource(id = R.drawable.ic_lucide_chevron_right),
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SettingRowItem(
    title: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    danger: Boolean = false,
    showChevron: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val tint = if (danger) colors.error else colors.onSurface

    val baseModifier = modifier
        .fillMaxWidth()
        .heightIn(min = 68.dp)
        .background(if (pressed && onClick != null) colors.surfaceHigh else colors.surface)
        .let { m ->
            if (onClick != null) {
                m.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        performSoftHaptic(view, hapticEnabled)
                        onClick()
                    }
                )
            } else {
                m
            }
        }
        .padding(horizontal = 20.dp, vertical = 14.dp)

    Row(modifier = baseModifier, verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = tint
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = colors.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!value.isNullOrEmpty() || (showChevron && onClick != null)) {
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!value.isNullOrEmpty()) {
                    Text(
                        text = value,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            fontFeatureSettings = "tnum",
                            color = colors.onSurfaceVariant
                        )
                    )
                }
                if (showChevron && onClick != null) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_chevron_right),
                        contentDescription = null,
                        tint = colors.onSurfaceVariant.copy(alpha = 0.70f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/** Custom spring Material 3 Switch (52x30dp) matching SettingToggleRow in CommonUI.tsx */
@Composable
fun SettingToggleRow(
    title: String,
    @DrawableRes iconRes: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val animMs = if (animationsEnabled) MotionTokens.SWITCH_MS else 0
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.982f else 1f,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
        label = "toggleRowScale"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.surfaceHigh,
        animationSpec = tween(durationMillis = if (animationsEnabled) 200 else 0, easing = MotionTokens.M3EmphasizedDecelerate),
        label = "switchTrack"
    )
    val trackBorder by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.outline,
        animationSpec = tween(durationMillis = if (animationsEnabled) 200 else 0, easing = MotionTokens.M3EmphasizedDecelerate),
        label = "switchBorder"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) colors.onPrimary else colors.onSurfaceVariant,
        animationSpec = tween(durationMillis = animMs, easing = MotionTokens.M3EmphasizedDecelerate),
        label = "switchThumbColor"
    )
    val thumbSize by animateDpAsState(
        targetValue = if (checked) 22.dp else 16.dp,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveDpSpring() else tween(0),
        label = "switchThumbSize"
    )
    val thumbOffsetX by animateDpAsState(
        targetValue = if (checked) 24.dp else 5.dp,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveDpSpring() else tween(0),
        label = "switchThumbOffset"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(if (pressed) colors.surfaceHigh else colors.surface)
            .semantics { role = Role.Switch }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    onCheckedChange(!checked)
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = colors.onSurface
                )
            )
            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        color = colors.onSurfaceVariant
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 30.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(width = 2.dp, color = trackBorder, shape = CircleShape),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffsetX)
                    .size(thumbSize)
                    .then(if (checked) Modifier.shadow(1.dp, CircleShape) else Modifier)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

/** 64dp Top App Bar matching PaprivoTopBar in CommonUI.tsx */
@Composable
fun PaprivoTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    isWideScreen: Boolean = false,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val dividerColor = colors.outlineVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg.copy(alpha = 0.95f))
            .statusBarsPadding()
            .height(64.dp)
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(
                    color = dividerColor,
                    start = Offset(0f, size.height - stroke / 2f),
                    end = Offset(size.width, size.height - stroke / 2f),
                    strokeWidth = stroke
                )
            }
            .padding(horizontal = if (isWideScreen) 24.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .scale(if (pressed) 0.95f else 1f)
                    .clip(CircleShape)
                    .background(if (pressed) colors.surfaceHigh else Color.Transparent)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            performSoftHaptic(view, hapticEnabled)
                            onBackClick()
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lucide_arrow_left),
                    contentDescription = LocalTranslations.current.common.back,
                    tint = colors.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                letterSpacing = (-0.2).sp,
                color = colors.onSurface
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actions != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = actions
            )
        }
    }
}

@Composable
private fun LucideSpinner(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val angle = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "spinner")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing)
            ),
            label = "spinnerAngle"
        )
        value
    } else {
        0f
    }
    Icon(
        painter = painterResource(id = R.drawable.ic_lucide_loader_2),
        contentDescription = null,
        tint = tint,
        modifier = modifier.rotate(angle)
    )
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    @DrawableRes iconRes: Int? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val interactive = enabled && !isLoading
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val animationsEnabled = rememberAnimationsEnabled()
    val scale by animateFloatAsState(
        targetValue = if (pressed && interactive) 0.96f else 1f,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
        label = "primaryBtnScale"
    )

    Row(
        modifier = modifier
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (interactive) 1f else 0.5f)
            .clip(CircleShape)
            .background(if (interactive) colors.primary else colors.surfaceHigh)
            .clickable(
                enabled = interactive,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    onClick()
                }
            )
            .padding(horizontal = 28.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val fg = if (interactive) colors.onPrimary else colors.onSurfaceVariant
        if (isLoading) {
            LucideSpinner(tint = fg, modifier = Modifier.size(20.dp))
        } else {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = fg
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    @DrawableRes iconRes: Int? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val interactive = enabled && !isLoading
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val animationsEnabled = rememberAnimationsEnabled()
    val scale by animateFloatAsState(
        targetValue = if (pressed && interactive) 0.96f else 1f,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
        label = "secondaryBtnScale"
    )

    Row(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (interactive) 1f else 0.5f)
            .clip(CircleShape)
            .background(if (pressed && interactive) colors.surfaceHigh else colors.surface)
            .border(1.dp, colors.outline, CircleShape)
            .clickable(
                enabled = interactive,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    onClick()
                }
            )
            .padding(horizontal = 26.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            LucideSpinner(tint = colors.onSurface, modifier = Modifier.size(20.dp))
        } else {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = colors.onSurface,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colors.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> OptionChipGroup(
    options: List<T>,
    value: T,
    onChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    getLabel: (T) -> String = { it.toString() }
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { opt ->
            val active = opt == value
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            Box(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .scale(if (pressed) 0.97f else 1f)
                    .clip(CircleShape)
                    .background(
                        when {
                            active -> colors.primaryContainer
                            pressed -> colors.surfaceHigh
                            else -> colors.surface
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (active) colors.primary else colors.outline,
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            performSoftHaptic(view, hapticEnabled)
                            onChange(opt)
                        }
                    )
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getLabel(opt),
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (active) colors.onPrimaryContainer else colors.onSurface
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/** Expandable accordion drawer (300ms spring cubic-bezier(0.32, 0.72, 0, 1)) */
@Composable
fun ExpandableDrawer(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val duration = if (animationsEnabled) MotionTokens.DRAWER_EXPAND_MS else 0
    AnimatedVisibility(
        visible = expanded,
        modifier = modifier,
        enter = expandVertically(
            animationSpec = tween(durationMillis = duration, easing = MotionTokens.M3EmphasizedDecelerate),
            expandFrom = Alignment.Top
        ),
        exit = shrinkVertically(
            animationSpec = tween(durationMillis = if (animationsEnabled) 180 else 0, easing = MotionTokens.M3EmphasizedAccelerate),
            shrinkTowards = Alignment.Top
        )
    ) {
        content()
    }
}

/** Reusable Material 3 Modal Bottom Sheet (380ms slide, 240ms backdrop fade, 28dp top radius) */
@Composable
fun M3SheetDrawer(
    open: Boolean,
    title: String,
    onClose: () -> Unit,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!open) return
    val colors = InstaArchiveTheme.colors
    val animationsEnabled = rememberAnimationsEnabled()
    val backdropAlpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val slideFraction = remember { Animatable(if (animationsEnabled) 1f else 0f) }

    LaunchedEffect(open, animationsEnabled) {
        if (animationsEnabled) {
            launch {
                backdropAlpha.animateTo(
                    1f,
                    animationSpec = tween(MotionTokens.SHEET_BACKDROP_MS, easing = MotionTokens.M3EmphasizedDecelerate)
                )
            }
            launch {
                slideFraction.animateTo(
                    0f,
                    animationSpec = MotionTokens.spatialSpring(dampingRatio = 0.86f, stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow)
                )
            }
        } else {
            backdropAlpha.snapTo(1f)
            slideFraction.snapTo(0f)
        }
    }

    Dialog(
        onDismissRequest = { if (dismissible) onClose() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = false
        )
    ) {
        BackHandler(enabled = dismissible) { onClose() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(Color.Black.copy(alpha = 0.50f * backdropAlpha.value))
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = dismissible,
                    onClick = onClose
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 576.dp)
                    .graphicsLayer {
                        translationY = size.height * slideFraction.value
                    }
                    .clip(shape)
                    .background(colors.surface)
                    .border(
                        width = 1.dp,
                        color = colors.outlineVariant,
                        shape = shape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .navigationBarsPadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.outline)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = colors.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (dismissible) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onClose),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_lucide_x),
                                contentDescription = LocalTranslations.current.common.close,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                    content = content
                )
            }
        }
    }
}

enum class DialogIconTone {
    PRIMARY,
    ERROR,
    WARNING
}

/** Authentic Material 3 AlertDialog (220ms, scale 0.92 -> 1, 8dp lower -> 0, fade) */
@Composable
fun M3PopupDialog(
    open: Boolean,
    title: String,
    onClose: () -> Unit,
    @DrawableRes iconRes: Int? = null,
    iconTone: DialogIconTone = DialogIconTone.PRIMARY,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!open) return
    val colors = InstaArchiveTheme.colors
    val animationsEnabled = rememberAnimationsEnabled()
    val density = LocalDensity.current
    val backdropAlpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val enterProgress = remember { Animatable(if (animationsEnabled) 0f else 1f) }

    LaunchedEffect(open, animationsEnabled) {
        if (animationsEnabled) {
            launch {
                backdropAlpha.animateTo(
                    1f,
                    animationSpec = tween(MotionTokens.SHEET_BACKDROP_MS, easing = MotionTokens.M3EmphasizedDecelerate)
                )
            }
            launch {
                enterProgress.animateTo(
                    1f,
                    animationSpec = MotionTokens.spatialSpring(dampingRatio = 0.78f, stiffness = androidx.compose.animation.core.Spring.StiffnessMedium)
                )
            }
        } else {
            backdropAlpha.snapTo(1f)
            enterProgress.snapTo(1f)
        }
    }

    val iconTint = when (iconTone) {
        DialogIconTone.ERROR -> colors.error
        DialogIconTone.WARNING -> colors.warning
        DialogIconTone.PRIMARY -> colors.primary
    }

    Dialog(
        onDismissRequest = { if (dismissible) onClose() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = false
        )
    ) {
        BackHandler(enabled = dismissible) { onClose() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(Color.Black.copy(alpha = 0.50f * backdropAlpha.value))
                }
                .imePadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = dismissible,
                    onClick = onClose
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(28.dp)
            val offsetYPx = with(density) { MotionTokens.DIALOG_OFFSET_DP.dp.toPx() }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .graphicsLayer {
                        val p = enterProgress.value
                        val scale = MotionTokens.DIALOG_INITIAL_SCALE + (1f - MotionTokens.DIALOG_INITIAL_SCALE) * p
                        alpha = p
                        scaleX = scale
                        scaleY = scale
                        translationY = (1f - p) * offsetYPx
                    }
                    .shadow(16.dp, shape)
                    .clip(shape)
                    .background(colors.dialogSurface)
                    .border(1.dp, colors.outlineVariant, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(24.dp)
            ) {
                if (iconRes != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        letterSpacing = (-0.22).sp,
                        color = colors.onSurface,
                        textAlign = if (iconRes != null) TextAlign.Center else TextAlign.Start
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    content = content
                )
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    open: Boolean,
    title: String,
    message: String,
    confirmText: String? = null,
    dismissText: String? = null,
    danger: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val common = LocalTranslations.current.common
    val resolvedConfirm = confirmText ?: common.confirm
    val resolvedDismiss = dismissText ?: common.cancel
    M3PopupDialog(
        open = open,
        title = title,
        iconRes = if (danger) R.drawable.ic_lucide_alert_triangle else R.drawable.ic_lucide_info,
        iconTone = if (danger) DialogIconTone.ERROR else DialogIconTone.PRIMARY,
        onClose = onDismiss
    ) {
        Text(
            text = message,
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = resolvedDismiss,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.primary
                    )
                )
            }
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(if (danger) colors.error else colors.primary)
                    .clickable(onClick = onConfirm)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = resolvedConfirm,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.onPrimary
                    )
                )
            }
        }
    }
}

@Composable
fun SaveFileDialog(
    open: Boolean,
    defaultName: String,
    extension: String,
    title: String? = null,
    confirmText: String? = null,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val common = LocalTranslations.current.common
    val resolvedTitle = title ?: common.outputFileName
    val resolvedConfirm = confirmText ?: common.done
    val normalizedExt = if (extension.startsWith(".")) extension else ".$extension"
    val defaultBase = remember(defaultName, normalizedExt) {
        if (defaultName.lowercase().endsWith(normalizedExt.lowercase())) {
            defaultName.dropLast(normalizedExt.length)
        } else {
            defaultName
        }
    }
    var baseName by remember(open, defaultBase) {
        mutableStateOf(defaultBase)
    }

    fun submit() {
        val cleaned = baseName
            .trim()
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .let {
                if (it.lowercase().endsWith(normalizedExt.lowercase())) {
                    it.dropLast(normalizedExt.length)
                } else it
            }
            .trim()
            .ifEmpty { defaultBase.ifEmpty { "file" } }
        onConfirm("$cleaned$normalizedExt")
    }

    M3PopupDialog(open = open, title = resolvedTitle, onClose = onDismiss) {
        Text(
            text = "${common.enterFileName} ($normalizedExt)",
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = colors.onSurfaceVariant
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.bg)
                .border(1.dp, colors.outline, RoundedCornerShape(14.dp))
                .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = baseName,
                    onValueChange = { baseName = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = colors.onSurface
                    ),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.fillMaxWidth()
                )
                if (baseName.isEmpty()) {
                    Text(
                        text = defaultBase,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                }
            }
            if (baseName.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceHigh)
                        .clickable { baseName = "" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_x),
                        contentDescription = common.clear,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surfaceHigh)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = normalizedExt,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = common.cancel,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.primary
                    )
                )
            }
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .clickable(onClick = { submit() })
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = resolvedConfirm,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.onPrimary
                    )
                )
            }
        }
    }
}

/** Authentic Material 3 Snackbar (240ms, from 16dp lower, scale 0.96 -> 1, fade) */
@Composable
fun ToastContainer(
    toasts: List<ToastItem>,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier,
    isWideScreen: Boolean = false
) {
    if (toasts.isEmpty()) return
    val colors = InstaArchiveTheme.colors
    val animationsEnabled = rememberAnimationsEnabled()
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(
                bottom = if (isWideScreen) 24.dp else 96.dp,
                start = 16.dp,
                end = 16.dp
            )
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            toasts.forEach { toast ->
                val progress = remember(toast.id) {
                    Animatable(if (animationsEnabled) 0f else 1f)
                }
                LaunchedEffect(toast.id, animationsEnabled) {
                    if (animationsEnabled) {
                        progress.animateTo(
                            1f,
                            animationSpec = MotionTokens.spatialSpring(
                                dampingRatio = 0.78f,
                                stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                            )
                        )
                    } else {
                        progress.snapTo(1f)
                    }
                }
                val offsetYPx = with(density) { MotionTokens.SNACKBAR_OFFSET_DP.dp.toPx() }

                val isError = toast.variant == ToastVariant.ERROR
                val bg = if (isError) colors.snackbarErrorBg else colors.snackbarBg
                val fg = if (isError) colors.snackbarErrorFg else colors.snackbarFg
                val iconRes = when (toast.variant) {
                    ToastVariant.SUCCESS -> R.drawable.ic_lucide_check_circle_2
                    ToastVariant.ERROR -> R.drawable.ic_lucide_alert_triangle
                    ToastVariant.INFO -> R.drawable.ic_lucide_info
                }
                val shape = RoundedCornerShape(12.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .graphicsLayer {
                            val p = progress.value
                            val scale = MotionTokens.SNACKBAR_INITIAL_SCALE + (1f - MotionTokens.SNACKBAR_INITIAL_SCALE) * p
                            alpha = p
                            scaleX = scale
                            scaleY = scale
                            translationY = (1f - p) * offsetYPx
                        }
                        .shadow(10.dp, shape)
                        .clip(shape)
                        .background(bg)
                        .then(
                            if (isError) {
                                Modifier.border(
                                    1.dp,
                                    if (colors.isDark) Color.Black.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.15f),
                                    shape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(PaddingValues(horizontal = 16.dp, vertical = 12.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = fg.copy(alpha = if (toast.variant == ToastVariant.INFO) 0.85f else 0.92f),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = toast.message,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = fg
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { onDismiss(toast.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_lucide_x),
                            contentDescription = LocalTranslations.current.common.dismiss,
                            tint = fg.copy(alpha = 0.80f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
