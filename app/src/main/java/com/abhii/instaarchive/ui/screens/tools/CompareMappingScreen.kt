package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.CommonTranslations
import com.abhii.instaarchive.data.MappingDiffItem
import com.abhii.instaarchive.data.MappingDiffType
import com.abhii.instaarchive.data.MappingSubFlagDiff
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.CompactPillButton
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.ExpandableDrawer
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.MonoBadge
import com.abhii.instaarchive.ui.components.OptionChipGroup
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SearchPillField
import com.abhii.instaarchive.ui.components.SecondaryActionButton
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.performSoftHaptic
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.IdNameMappingParser
import com.abhii.instaarchive.util.JsonToolkit
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class MappingFilter {
    ALL,
    ADDED,
    REMOVED,
    MODIFIED
}

private const val MAPPING_PAGE_SIZE = 60

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareMappingScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations.compareMappingTool
    val common = appState.translations.common
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val scope = rememberCoroutineScope()

    var file1Name by remember { mutableStateOf<String?>(null) }
    var file1Content by remember { mutableStateOf<String?>(null) }
    var file2Name by remember { mutableStateOf<String?>(null) }
    var file2Content by remember { mutableStateOf<String?>(null) }
    var isComparing by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var diffs by remember { mutableStateOf<List<MappingDiffItem>?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(MappingFilter.ALL) }
    var visibleCount by remember { mutableIntStateOf(MAPPING_PAGE_SIZE) }
    val expandedFlags = remember { mutableStateMapOf<String, Boolean>() }

    val pick1 = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        errorMsg = null
        scope.launch {
            try {
                val name = FileUtils.getDisplayName(context, uri)
                val text = FileUtils.readUriText(context, uri)
                if (withContext(Dispatchers.Default) { IdNameMappingParser.isLikelyBackupContent(text) }) {
                    errorMsg = "\"$name\" ${t.looksLikeBackup}"
                    return@launch
                }
                file1Name = name
                file1Content = text
                diffs = null
            } catch (e: Exception) {
                errorMsg = e.message ?: common.readFileFailed
            }
        }
    }

    val pick2 = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        errorMsg = null
        scope.launch {
            try {
                val name = FileUtils.getDisplayName(context, uri)
                val text = FileUtils.readUriText(context, uri)
                if (withContext(Dispatchers.Default) { IdNameMappingParser.isLikelyBackupContent(text) }) {
                    errorMsg = "\"$name\" ${t.looksLikeBackup}"
                    return@launch
                }
                file2Name = name
                file2Content = text
                diffs = null
            } catch (e: Exception) {
                errorMsg = e.message ?: common.readFileFailed
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenIntroText(text = t.intro)

        FilePickerCard(
            title = t.olderTitle,
            subtitle = t.selectSub,
            iconRes = R.drawable.ic_lucide_file_text,
            selectedFileName = file1Name,
            onClick = { pick1.launch(arrayOf("*/*")) },
            onClear = {
                file1Name = null
                file1Content = null
                diffs = null
            }
        )

        FilePickerCard(
            title = t.newerTitle,
            subtitle = t.selectSub,
            iconRes = R.drawable.ic_lucide_file_text,
            selectedFileName = file2Name,
            onClick = { pick2.launch(arrayOf("*/*")) },
            onClear = {
                file2Name = null
                file2Content = null
                diffs = null
            }
        )

        PrimaryActionButton(
            text = if (isComparing) t.comparing else t.compareAction,
            iconRes = R.drawable.ic_lucide_git_compare_arrows,
            enabled = file1Content != null && file2Content != null,
            isLoading = isComparing,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val c1 = file1Content ?: return@PrimaryActionButton
                val c2 = file2Content ?: return@PrimaryActionButton
                errorMsg = null
                isComparing = true
                scope.launch {
                    try {
                        val computed = withContext(Dispatchers.Default) {
                            val m1 = IdNameMappingParser.parseMapping(c1)
                            val m2 = IdNameMappingParser.parseMapping(c2)
                            if (m1.isEmpty() || m2.isEmpty()) {
                                throw IllegalArgumentException(t.noValidEntries)
                            }
                            JsonToolkit.compareMappings(m1, m2)
                        }
                        diffs = computed
                        filter = MappingFilter.ALL
                        visibleCount = MAPPING_PAGE_SIZE
                        expandedFlags.clear()
                        computed.take(3).forEach { expandedFlags[it.stableId] = true }
                        appState.showToast("${t.foundToastPrefix} ${formatCount(computed.size)} ${t.foundToastSuffix}", ToastVariant.SUCCESS)
                    } catch (e: Exception) {
                        errorMsg = e.message ?: t.failed
                    } finally {
                        isComparing = false
                    }
                }
            }
        )

        errorMsg?.let { ErrorBanner(message = it) }

        val list = diffs
        if (list != null) {
            val addedFlags = list.count { it.diffType == MappingDiffType.ADDED }
            val removedFlags = list.count { it.diffType == MappingDiffType.REMOVED }
            val modifiedFlags = list.count { it.diffType == MappingDiffType.MODIFIED }
            val addedSubs = list.sumOf { it.addedSubCount }
            val removedSubs = list.sumOf { it.removedSubCount }
            val modifiedSubs = list.sumOf { it.modifiedSubCount }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(
                    label = common.added,
                    value = formatCount(addedFlags),
                    subText = "$addedSubs ${common.subFlagSingular}",
                    accentColor = colors.success,
                    selected = filter == MappingFilter.ADDED,
                    modifier = Modifier.weight(1f),
                    onClick = { filter = if (filter == MappingFilter.ADDED) MappingFilter.ALL else MappingFilter.ADDED }
                )
                StatTile(
                    label = common.removed,
                    value = formatCount(removedFlags),
                    subText = "$removedSubs ${common.subFlagSingular}",
                    accentColor = colors.error,
                    selected = filter == MappingFilter.REMOVED,
                    modifier = Modifier.weight(1f),
                    onClick = { filter = if (filter == MappingFilter.REMOVED) MappingFilter.ALL else MappingFilter.REMOVED }
                )
                StatTile(
                    label = common.modified,
                    value = formatCount(modifiedFlags),
                    subText = "$modifiedSubs ${common.subFlagSingular}",
                    accentColor = colors.warning,
                    selected = filter == MappingFilter.MODIFIED,
                    modifier = Modifier.weight(1f),
                    onClick = { filter = if (filter == MappingFilter.MODIFIED) MappingFilter.ALL else MappingFilter.MODIFIED }
                )
            }

            SearchPillField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    visibleCount = MAPPING_PAGE_SIZE
                },
                placeholder = t.searchPlaceholder
            )

            OptionChipGroup(
                options = MappingFilter.entries,
                value = filter,
                onChange = {
                    filter = it
                    visibleCount = MAPPING_PAGE_SIZE
                },
                getLabel = {
                    when (it) {
                        MappingFilter.ALL -> common.all
                        MappingFilter.ADDED -> common.added
                        MappingFilter.REMOVED -> common.removed
                        MappingFilter.MODIFIED -> common.modified
                    }
                }
            )

            val filtered = remember(list, filter, searchQuery) {
                val q = searchQuery.trim().lowercase()
                list.mapNotNull { item ->
                    val typeMatch = when (filter) {
                        MappingFilter.ALL -> true
                        MappingFilter.ADDED -> item.diffType == MappingDiffType.ADDED
                        MappingFilter.REMOVED -> item.diffType == MappingDiffType.REMOVED
                        MappingFilter.MODIFIED -> item.diffType == MappingDiffType.MODIFIED
                    }
                    if (!typeMatch) return@mapNotNull null
                    if (q.isEmpty()) return@mapNotNull item
                    val parentMatch = item.stableId.lowercase().contains(q) ||
                        item.universe.lowercase().contains(q)
                    if (parentMatch) item
                    else {
                        val matchedSubs = item.subFlags.filter { sf ->
                            sf.paramId.lowercase().contains(q) ||
                                sf.name.orEmpty().lowercase().contains(q) ||
                                sf.oldName.orEmpty().lowercase().contains(q) ||
                                sf.newName.orEmpty().lowercase().contains(q)
                        }
                        if (matchedSubs.isNotEmpty()) item.copy(subFlags = matchedSubs) else null
                    }
                }
            }

            val page = filtered.take(visibleCount)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactPillButton(
                    text = common.expandAll,
                    iconRes = R.drawable.ic_lucide_chevron_down,
                    enabled = page.isNotEmpty(),
                    onClick = { page.forEach { expandedFlags[it.stableId] = true } }
                )
                CompactPillButton(
                    text = common.collapseAll,
                    iconRes = R.drawable.ic_lucide_chevron_up,
                    enabled = page.isNotEmpty(),
                    onClick = { page.forEach { expandedFlags[it.stableId] = false } }
                )
                CompactPillButton(
                    text = common.copyDiff,
                    iconRes = R.drawable.ic_lucide_copy,
                    enabled = filtered.isNotEmpty(),
                    onClick = {
                        val text = buildString {
                            appendLine("Diff: ${file1Name.orEmpty()} -> ${file2Name.orEmpty()}")
                            appendLine("${common.added}: $addedFlags ($addedSubs), ${common.removed}: $removedFlags ($removedSubs), ${common.modified}: $modifiedFlags ($modifiedSubs)")
                            appendLine()
                            filtered.take(1500).forEach { appendLine(formatMappingDiffForCopy(it)) }
                        }
                        if (FileUtils.copyToClipboard(context, text)) {
                            appState.showToast(t.diffCopiedToast, ToastVariant.SUCCESS)
                        }
                    }
                )
            }

            if (filtered.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text(
                        text = if (list.isEmpty()) t.noDifferences else t.noMatches,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    page.forEach { item ->
                        val isOpen = searchQuery.isNotBlank() || (expandedFlags[item.stableId] == true)
                        MappingDiffCard(
                            item = item,
                            expanded = isOpen,
                            common = common,
                            noSubChangesText = t.noSubChanges,
                            onToggle = {
                                performSoftHaptic(view, hapticEnabled)
                                expandedFlags[item.stableId] = !isOpen
                            },
                            onCopyFlag = {
                                if (FileUtils.copyToClipboard(context, formatMappingDiffForCopy(item))) {
                                    appState.showToast("${common.copy} #${item.stableId}", ToastVariant.SUCCESS)
                                }
                            }
                        )
                    }
                }

                if (filtered.size > visibleCount) {
                    SecondaryActionButton(
                        text = "${common.showMore} (${filtered.size - visibleCount} ${common.remaining})",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { visibleCount += MAPPING_PAGE_SIZE }
                    )
                }
            }
        }
    }
}

private fun diffLabel(type: MappingDiffType, common: CommonTranslations): String = when (type) {
    MappingDiffType.ADDED -> common.added.uppercase()
    MappingDiffType.REMOVED -> common.removed.uppercase()
    MappingDiffType.MODIFIED -> common.modified.uppercase()
}

@Composable
private fun MappingDiffCard(
    item: MappingDiffItem,
    expanded: Boolean,
    common: CommonTranslations,
    noSubChangesText: String,
    onToggle: () -> Unit,
    onCopyFlag: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val accent = when (item.diffType) {
        MappingDiffType.ADDED -> colors.success
        MappingDiffType.REMOVED -> colors.error
        MappingDiffType.MODIFIED -> colors.warning
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(
                        id = if (expanded) R.drawable.ic_lucide_chevron_down else R.drawable.ic_lucide_chevron_right
                    ),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MonoBadge(
                            text = diffLabel(item.diffType, common),
                            fg = accent,
                            bg = accent.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                        )
                        Text(
                            text = "#${item.stableId}",
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = colors.onSurfaceVariant
                            )
                        )
                    }
                    Text(
                        text = item.universe,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = colors.onSurface
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.detail,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCopyFlag),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_copy),
                        contentDescription = common.copy,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            ExpandableDrawer(expanded = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.bg)
                        .padding(start = 28.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.subFlags.isEmpty()) {
                        Text(
                            text = noSubChangesText,
                            style = TextStyle(
                                fontFamily = DmSansFontFamily,
                                fontSize = 12.sp,
                                color = colors.onSurfaceVariant
                            )
                        )
                    } else {
                        item.subFlags.forEach { sf -> SubFlagDiffRow(sf, common) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubFlagDiffRow(sf: MappingSubFlagDiff, common: CommonTranslations) {
    val colors = InstaArchiveTheme.colors
    val accent = when (sf.diffType) {
        MappingDiffType.ADDED -> colors.success
        MappingDiffType.REMOVED -> colors.error
        MappingDiffType.MODIFIED -> colors.warning
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MonoBadge(
                text = diffLabel(sf.diffType, common),
                fg = accent,
                bg = accent.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
            )
            Text(
                text = "${common.paramLabel} #${sf.paramId}",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant
                )
            )
        }
        when (sf.diffType) {
            MappingDiffType.ADDED -> {
                Text(
                    text = sf.name.orEmpty(),
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.5.sp,
                        color = colors.success
                    )
                )
            }
            MappingDiffType.REMOVED -> {
                Text(
                    text = sf.name.orEmpty(),
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.5.sp,
                        textDecoration = TextDecoration.LineThrough,
                        color = colors.error
                    )
                )
            }
            MappingDiffType.MODIFIED -> {
                Text(
                    text = sf.oldName.orEmpty(),
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.LineThrough,
                        color = colors.onSurfaceVariant
                    )
                )
                Text(
                    text = "→ ${sf.newName.orEmpty()}",
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = colors.warning
                    )
                )
            }
        }
    }
}

private fun formatMappingDiffForCopy(item: MappingDiffItem): String = buildString {
    appendLine("[${item.diffType.name}] #${item.stableId} ${item.universe} (${item.detail})")
    item.subFlags.forEach { sf ->
        when (sf.diffType) {
            MappingDiffType.ADDED -> appendLine("  + [${sf.paramId}] ${sf.name.orEmpty()}")
            MappingDiffType.REMOVED -> appendLine("  - [${sf.paramId}] ${sf.name.orEmpty()}")
            MappingDiffType.MODIFIED -> appendLine("  ~ [${sf.paramId}] ${sf.oldName.orEmpty()} -> ${sf.newName.orEmpty()}")
        }
    }
}.trimEnd()
