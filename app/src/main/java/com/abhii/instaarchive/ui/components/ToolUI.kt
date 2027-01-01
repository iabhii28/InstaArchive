package com.abhii.instaarchive.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.ui.theme.MotionTokens
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily
import com.abhii.instaarchive.ui.theme.rememberAnimationsEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LucideInlineSpinner(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val angle = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "inlineSpinner")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing)),
            label = "inlineSpinnerAngle"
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
fun ScreenIntroText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = TextStyle(
            fontFamily = DmSansFontFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = InstaArchiveTheme.colors.onSurfaceVariant
        ),
        modifier = modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun SearchPillField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = InstaArchiveTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, CircleShape)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_lucide_search),
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 14.sp,
                        color = colors.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontSize = 14.sp,
                    color = colors.onSurface
                ),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lucide_x),
                    contentDescription = LocalTranslations.current.common.clear,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    subText: String? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val borderColor = if (selected) colors.primary else colors.outlineVariant
    val bg = if (selected) colors.primaryContainer.copy(alpha = 0.45f) else colors.surface

    Surface(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.clickable {
                        performSoftHaptic(view, hapticEnabled)
                        onClick()
                    }
                } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    fontFeatureSettings = "tnum",
                    color = accentColor ?: colors.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subText.isNullOrEmpty()) {
                Text(
                    text = subText,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp,
                        fontFeatureSettings = "tnum",
                        color = colors.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    val colors = InstaArchiveTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.errorContainer,
        border = BorderStroke(1.dp, colors.error.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_lucide_alert_circle),
                contentDescription = null,
                tint = colors.error,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = message,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.error
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatusBanner(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    @DrawableRes iconRes: Int = R.drawable.ic_lucide_check_circle_2,
    toneColor: Color? = null
) {
    val colors = InstaArchiveTheme.colors
    val accent = toneColor ?: colors.success
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = accent
                    )
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun CodePreviewCard(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    badge: String? = null,
    maxChars: Int = 3_000,
    maxHeight: Dp = 280.dp
) {
    val colors = InstaArchiveTheme.colors
    val common = LocalTranslations.current.common
    val initialCap = minOf(maxChars, 3_000)
    var showMore by remember(text) { mutableStateOf(false) }
    val activeCap = if (showMore) minOf(maxChars, 12_000) else initialCap
    val isTruncated = text.length > activeCap
    val display = remember(text, activeCap, common.moreCharsHint) {
        if (text.length > activeCap) {
            "${text.take(activeCap)}\n\n... (${text.length - activeCap} ${common.moreCharsHint})"
        } else {
            text
        }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!title.isNullOrEmpty() || !badge.isNullOrEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title.orEmpty(),
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                    if (!badge.isNullOrEmpty()) {
                        Text(
                            text = badge,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = colors.onSurfaceVariant
                            )
                        )
                    }
                }
                M3GroupDivider()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .background(colors.bg)
                    .verticalScroll(rememberScrollState())
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                Text(
                    text = display,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = colors.onSurface
                    )
                )
            }
            if (isTruncated && text.length > initialCap && maxChars > initialCap) {
                M3GroupDivider()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMore = !showMore }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showMore) common.showLessPreview else common.showMorePreview,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = colors.primary
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun LabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    helper: String? = null,
    error: String? = null,
    maxLength: Int? = null,
    singleLine: Boolean = true,
    minHeight: Dp = 52.dp,
    mono: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    onBlur: (() -> Unit)? = null,
    trailingHeader: (@Composable () -> Unit)? = null
) {
    val colors = InstaArchiveTheme.colors
    var wasFocused by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = colors.onSurface
                )
            )
            if (trailingHeader != null) {
                trailingHeader()
            } else if (maxLength != null) {
                Text(
                    text = "${value.length}/$maxLength",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.bg)
                .border(
                    width = 1.dp,
                    color = if (!error.isNullOrEmpty()) colors.error else colors.outline,
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 16.dp, vertical = 13.dp),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = TextStyle(
                        fontFamily = if (mono) JetBrainsMonoFontFamily else DmSansFontFamily,
                        fontSize = if (mono) 12.5.sp else 14.sp,
                        color = colors.onSurfaceVariant
                    )
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { next ->
                    val trimmed = if (maxLength != null && next.length > maxLength) {
                        next.take(maxLength)
                    } else {
                        next
                    }
                    onValueChange(trimmed)
                },
                singleLine = singleLine,
                textStyle = TextStyle(
                    fontFamily = if (mono) JetBrainsMonoFontFamily else DmSansFontFamily,
                    fontSize = if (mono) 12.5.sp else 14.sp,
                    lineHeight = if (mono) 18.sp else 20.sp,
                    color = colors.onSurface
                ),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (wasFocused && !state.isFocused) {
                            onBlur?.invoke()
                        }
                        wasFocused = state.isFocused
                    }
            )
        }
        if (!error.isNullOrEmpty()) {
            Text(
                text = error,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    color = colors.error
                )
            )
        } else if (!helper.isNullOrEmpty()) {
            Text(
                text = helper,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun CompactPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val interactive = enabled && !isLoading
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val bg = when {
        primary && interactive -> colors.primary
        primary -> colors.surfaceHigh
        pressed && interactive -> colors.surfaceHigh
        else -> colors.surface
    }
    val fg = when {
        primary && interactive -> colors.onPrimary
        primary -> colors.onSurfaceVariant
        else -> colors.onSurface
    }

    val animationsEnabled = rememberAnimationsEnabled()
    val scale by animateFloatAsState(
        targetValue = if (pressed && interactive) 0.96f else 1f,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
        label = "pillBtnScale"
    )

    Row(
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (interactive) 1f else 0.5f)
            .clip(CircleShape)
            .background(bg)
            .then(
                if (!primary) Modifier.border(1.dp, colors.outline, CircleShape) else Modifier
            )
            .clickable(
                enabled = interactive,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    onClick()
                }
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isLoading) {
            LucideInlineSpinner(tint = fg, modifier = Modifier.size(15.dp))
        } else if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = text,
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = fg
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FilePickerCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedFileName: String? = null,
    selectedMeta: String? = null,
    onClear: (() -> Unit)? = null
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = if (animationsEnabled) MotionTokens.expressiveFloatSpring() else tween(0),
        label = "filePickerScale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (!selectedFileName.isNullOrEmpty()) colors.primary else colors.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (!selectedFileName.isNullOrEmpty()) colors.primaryContainer else colors.surfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = if (!selectedFileName.isNullOrEmpty()) colors.onPrimaryContainer else colors.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (!selectedFileName.isNullOrEmpty()) selectedFileName else title,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (!selectedMeta.isNullOrEmpty()) selectedMeta else subtitle,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onClear != null && !selectedFileName.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable {
                            performSoftHaptic(view, hapticEnabled)
                            onClear()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_x),
                        contentDescription = LocalTranslations.current.common.clear,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lucide_upload),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private val avatarBitmapCache = mutableMapOf<String, ImageBitmap>()

@Composable
fun AssetAvatar(
    assetPath: String,
    fallbackText: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = InstaArchiveTheme.colors
    val cleanedPath = remember(assetPath) { assetPath.removePrefix("/assets/").removePrefix("/") }
    var bitmap by remember(cleanedPath) { mutableStateOf(avatarBitmapCache[cleanedPath]) }

    LaunchedEffect(cleanedPath) {
        if (bitmap != null) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            try {
                context.assets.open(cleanedPath).use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
        if (loaded != null) {
            avatarBitmapCache[cleanedPath] = loaded
            bitmap = loaded
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.primaryContainer)
            .border(1.dp, colors.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = fallbackText,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Text(
                text = fallbackText.take(1).uppercase(),
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.36f).sp,
                    color = colors.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
fun MonoBadge(
    text: String,
    modifier: Modifier = Modifier,
    fg: Color? = null,
    bg: Color? = null
) {
    val colors = InstaArchiveTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg ?: colors.surfaceHigh)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = fg ?: colors.onSurfaceVariant
            ),
            maxLines = 1
        )
    }
}

@Composable
fun SmallSpacer(height: Dp = 4.dp) {
    Spacer(modifier = Modifier.height(height))
}
