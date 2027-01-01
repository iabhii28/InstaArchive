package com.abhii.instaarchive.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.APP_VERSION
import com.abhii.instaarchive.data.AppLanguage
import com.abhii.instaarchive.data.AppResourcesLoader
import com.abhii.instaarchive.data.AppRoute
import com.abhii.instaarchive.data.ChangelogSection
import com.abhii.instaarchive.data.SettingsCategory
import com.abhii.instaarchive.data.ThemeMode
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.ConfirmDialog
import com.abhii.instaarchive.ui.components.DialogIconTone
import com.abhii.instaarchive.ui.components.FeatureRow
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.LucideInlineSpinner
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.components.M3PopupDialog
import com.abhii.instaarchive.ui.components.M3SheetDrawer
import com.abhii.instaarchive.ui.components.MonoBadge
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.components.SettingRowItem
import com.abhii.instaarchive.ui.components.SettingToggleRow
import com.abhii.instaarchive.ui.components.performSoftHaptic
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily
import com.abhii.instaarchive.util.formatByteSize
import kotlinx.coroutines.launch

/** Exact port of src/views/SettingsView.tsx */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    appState: AppState,
    categoryOverride: SettingsCategory?,
    onSelectCategory: (SettingsCategory?) -> Unit,
    onNavigate: (AppRoute) -> Unit,
    isWideScreen: Boolean
) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations
    val settings = appState.settings
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val scope = rememberCoroutineScope()

    var showClearCacheDialog by remember { mutableStateOf(false) }
    var themeDrawerOpen by remember { mutableStateOf(false) }
    var languageDrawerOpen by remember { mutableStateOf(false) }
    var updateCheckStatus by remember { mutableStateOf<String?>(null) }
    var whatsNewOpen by remember { mutableStateOf(false) }
    var changelogSections by remember { mutableStateOf<List<ChangelogSection>>(emptyList()) }

    LaunchedEffect(categoryOverride) {
        if (categoryOverride == null) {
            changelogSections = AppResourcesLoader.loadChangelog(context)
        }
    }

    val cacheBytes = appState.activeMapping?.sizeBytes ?: 0
    val formattedCacheSize = formatByteSize(cacheBytes)
    val themeLabel = when (settings.theme) {
        ThemeMode.SYSTEM -> t.settings.themeSystem
        ThemeMode.BLACK -> t.settings.themeDark
        ThemeMode.WHITE -> t.settings.themeLight
    }
    val languageLabel = settings.language.label

    if (categoryOverride == null) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            M3GroupCard {
                FeatureRow(
                    title = t.settings.appearance,
                    iconRes = R.drawable.ic_lucide_palette,
                    onClick = { onSelectCategory(SettingsCategory.APPEARANCE) }
                )
                M3GroupDivider()
                FeatureRow(
                    title = t.settings.behaviour,
                    iconRes = R.drawable.ic_lucide_sliders_horizontal,
                    onClick = { onSelectCategory(SettingsCategory.BEHAVIOUR) }
                )
            }

            M3GroupCard {
                FeatureRow(
                    title = t.settings.updates,
                    iconRes = R.drawable.ic_lucide_refresh_cw,
                    onClick = { onSelectCategory(SettingsCategory.UPDATES) }
                )
                M3GroupDivider()
                FeatureRow(
                    title = t.settings.whatsNew,
                    iconRes = R.drawable.ic_lucide_newspaper,
                    onClick = {
                        if (changelogSections.isEmpty()) {
                            scope.launch {
                                changelogSections = AppResourcesLoader.loadChangelog(context)
                            }
                        }
                        whatsNewOpen = true
                    }
                )
            }

            M3GroupCard {
                FeatureRow(
                    title = t.settings.about,
                    iconRes = R.drawable.ic_lucide_info,
                    onClick = { onNavigate(AppRoute.ABOUT) }
                )
            }
        }

        WhatsNewPopup(
            open = whatsNewOpen,
            title = t.settings.whatsNew,
            emptyText = t.settings.whatsNewEmpty,
            closeText = t.common.close,
            sections = changelogSections,
            onClose = { whatsNewOpen = false }
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        when (categoryOverride) {
            SettingsCategory.APPEARANCE -> {
                M3GroupCard {
                    SettingRowItem(
                        title = t.settings.theme,
                        value = themeLabel,
                        iconRes = R.drawable.ic_lucide_palette,
                        onClick = { themeDrawerOpen = true }
                    )
                    M3GroupDivider()
                    SettingRowItem(
                        title = t.settings.language,
                        value = languageLabel,
                        iconRes = R.drawable.ic_lucide_globe,
                        onClick = { languageDrawerOpen = true }
                    )
                }
            }

            SettingsCategory.BEHAVIOUR -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(title = t.settings.safetyStorage)
                    M3GroupCard {
                        SettingToggleRow(
                            iconRes = R.drawable.ic_lucide_alert_triangle,
                            title = t.settings.confirmBeforeDelete,
                            subtitle = t.settings.confirmBeforeDeleteSub,
                            checked = settings.confirmBeforeDelete,
                            onCheckedChange = { v ->
                                appState.updateSettings { it.copy(confirmBeforeDelete = v) }
                            }
                        )
                        M3GroupDivider()
                        SettingRowItem(
                            iconRes = R.drawable.ic_lucide_sparkles,
                            title = t.settings.clearCache,
                            subtitle = t.settings.clearCacheSub,
                            value = formattedCacheSize,
                            onClick = { showClearCacheDialog = true }
                        )
                    }
                }
            }

            SettingsCategory.NOTIFICATION -> Unit

            SettingsCategory.UPDATES -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Insta Archive v$APP_VERSION",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp,
                                    color = colors.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val upd = appState.updateInfo
                                if (upd != null && upd.hasNewUpdate) {
                                    Row(
                                        modifier = Modifier
                                            .height(44.dp)
                                            .clip(CircleShape)
                                            .background(colors.primaryContainer)
                                            .clickable {
                                                performSoftHaptic(view, hapticEnabled)
                                                appState.openUpdateModal()
                                            }
                                            .padding(horizontal = 20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_lucide_download),
                                            contentDescription = null,
                                            tint = colors.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${t.settings.viewVersion} v${upd.version}",
                                            style = TextStyle(
                                                fontFamily = DmSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = colors.onPrimaryContainer
                                            )
                                        )
                                    }
                                }

                                val checking = appState.isCheckingAppUpdate
                                Row(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .alpha(if (checking) 0.5f else 1f)
                                        .clip(CircleShape)
                                        .background(colors.primary)
                                        .clickable(enabled = !checking) {
                                            performSoftHaptic(view, hapticEnabled)
                                            scope.launch {
                                                updateCheckStatus = null
                                                val info = appState.checkForAppUpdate(openModalIfAvailable = true)
                                                updateCheckStatus = when {
                                                    info == null -> t.settings.updateCheckFailed
                                                    info.hasNewUpdate -> {
                                                        val mand = if (info.forceUpdate) " (${t.settings.updateMandatory})" else ""
                                                        "${t.settings.updateAvailable}: v${info.version}$mand"
                                                    }
                                                    else -> "${t.settings.latestVersion} (v$APP_VERSION)"
                                                }
                                            }
                                        }
                                        .padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (checking) {
                                        LucideInlineSpinner(
                                            tint = colors.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_lucide_refresh_cw),
                                            contentDescription = null,
                                            tint = colors.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (checking) t.settings.checking else t.settings.checkForUpdates,
                                        style = TextStyle(
                                            fontFamily = DmSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = colors.onPrimary
                                        )
                                    )
                                }
                            }

                            if (!updateCheckStatus.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = updateCheckStatus.orEmpty(),
                                    style = TextStyle(
                                        fontFamily = DmSansFontFamily,
                                        fontSize = 13.sp,
                                        color = colors.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }


                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(title = t.settings.preferences)
                        M3GroupCard {
                            SettingToggleRow(
                                iconRes = R.drawable.ic_lucide_refresh_cw,
                                title = t.settings.autoCheckLaunch,
                                subtitle = t.settings.autoCheckLaunchSub,
                                checked = settings.autoCheckUpdates,
                                onCheckedChange = { v ->
                                    appState.updateSettings { it.copy(autoCheckUpdates = v) }
                                }
                            )
                        }
                    }
                }
            }

            SettingsCategory.ABOUT -> Unit
        }
    }

    M3SheetDrawer(
        open = themeDrawerOpen,
        title = t.settings.theme,
        onClose = { themeDrawerOpen = false }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                ThemeMode.SYSTEM to t.settings.themeSystem,
                ThemeMode.BLACK to t.settings.themeDark,
                ThemeMode.WHITE to t.settings.themeLight
            ).forEach { (mode, label) ->
                val selected = settings.theme == mode
                DrawerOptionRow(
                    label = label,
                    selected = selected,
                    onClick = {
                        performSoftHaptic(view, hapticEnabled)
                        appState.updateSettings { it.copy(theme = mode) }
                        themeDrawerOpen = false
                    }
                )
            }
        }
    }

    M3SheetDrawer(
        open = languageDrawerOpen,
        title = t.settings.language,
        onClose = { languageDrawerOpen = false }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppLanguage.entries.forEach { lang ->
                val selected = settings.language == lang
                DrawerOptionRow(
                    label = lang.label,
                    selected = selected,
                    onClick = {
                        performSoftHaptic(view, hapticEnabled)
                        appState.updateSettings { it.copy(language = lang) }
                        languageDrawerOpen = false
                    }
                )
            }
        }
    }

    ConfirmDialog(
        open = showClearCacheDialog,
        title = t.settings.clearCacheTitle,
        message = "${t.settings.clearCacheMessage} ($formattedCacheSize).",
        confirmText = t.settings.clearCacheConfirm,
        danger = true,
        onConfirm = {
            showClearCacheDialog = false
            scope.launch { appState.clearCache() }
        },
        onDismiss = { showClearCacheDialog = false }
    )
}

@Composable
private fun DrawerOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.primaryContainer else colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = if (selected) colors.onPrimaryContainer else colors.onSurface
            )
        )
        if (selected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_lucide_check),
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun WhatsNewPopup(
    open: Boolean,
    title: String,
    emptyText: String,
    closeText: String,
    sections: List<ChangelogSection>,
    onClose: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    M3PopupDialog(
        open = open,
        title = title,
        iconRes = R.drawable.ic_lucide_newspaper,
        iconTone = DialogIconTone.PRIMARY,
        onClose = onClose
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sections.isEmpty()) {
                Text(
                    text = emptyText,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = colors.onSurfaceVariant
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                sections.forEachIndexed { idx, section ->
                    if (idx > 0) {
                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MonoBadge(
                            text = section.version,
                            fg = colors.onPrimaryContainer,
                            bg = colors.primaryContainer
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            section.items.forEach { note ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        style = TextStyle(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = colors.onSurfaceVariant
                                        )
                                    )
                                    Text(
                                        text = note,
                                        style = TextStyle(
                                            fontFamily = DmSansFontFamily,
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.sp,
                                            color = colors.onSurface
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    modifier = Modifier
                        .height(40.dp)
                        .clickable {
                            performSoftHaptic(view, hapticEnabled)
                            onClose()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = closeText,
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
    }
}
