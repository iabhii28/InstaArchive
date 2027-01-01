package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.BackupComparisonResult
import com.abhii.instaarchive.data.BackupDiffItem
import com.abhii.instaarchive.data.CommonTranslations
import com.abhii.instaarchive.data.DiffChangeType
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.CompactPillButton
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.components.MappingRequiredGate
import com.abhii.instaarchive.ui.components.MonoBadge
import com.abhii.instaarchive.ui.components.OptionChipGroup
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SearchPillField
import com.abhii.instaarchive.ui.components.SecondaryActionButton
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.JsonToolkit
import com.abhii.instaarchive.util.formatByteSize
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class BackupDiffFilter {
    CHANGES,
    ADDED,
    REMOVED,
    CHANGED,
    UNCHANGED,
    ALL
}

private const val COMPARE_PAGE_SIZE = 100

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareBackupScreen(appState: AppState) {
    MappingRequiredGate(appState = appState) {
        val colors = InstaArchiveTheme.colors
        val t = appState.translations.compareTool
        val common = appState.translations.common
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        var file1Name by remember { mutableStateOf<String?>(null) }
        var file1Content by remember { mutableStateOf<String?>(null) }
        var file2Name by remember { mutableStateOf<String?>(null) }
        var file2Content by remember { mutableStateOf<String?>(null) }
        var isComparing by remember { mutableStateOf(false) }
        var errorMsg by remember { mutableStateOf<String?>(null) }
        var result by remember { mutableStateOf<BackupComparisonResult?>(null) }
        var searchQuery by remember { mutableStateOf("") }
        var filter by remember { mutableStateOf(BackupDiffFilter.CHANGES) }
        var visibleCount by remember { mutableIntStateOf(COMPARE_PAGE_SIZE) }

        val pickFile1 = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            errorMsg = null
            scope.launch {
                try {
                    val name = FileUtils.getDisplayName(context, uri)
                    val text = FileUtils.readUriText(context, uri)
                    if (!FileUtils.isValidJson(text)) {
                        errorMsg = "\"$name\" ${common.invalidJsonFile}"
                        return@launch
                    }
                    file1Name = name
                    file1Content = text
                    result = null
                } catch (e: Exception) {
                    errorMsg = e.message ?: common.readFileFailed
                }
            }
        }

        val pickFile2 = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            errorMsg = null
            scope.launch {
                try {
                    val name = FileUtils.getDisplayName(context, uri)
                    val text = FileUtils.readUriText(context, uri)
                    if (!FileUtils.isValidJson(text)) {
                        errorMsg = "\"$name\" ${common.invalidJsonFile}"
                        return@launch
                    }
                    file2Name = name
                    file2Content = text
                    result = null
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
                title = t.baseTitle,
                subtitle = t.selectSub,
                iconRes = R.drawable.ic_lucide_file_json,
                selectedFileName = file1Name,
                selectedMeta = file1Content?.let { formatByteSize(it.toByteArray(Charsets.UTF_8).size) },
                onClick = { pickFile1.launch(arrayOf("*/*")) },
                onClear = {
                    file1Name = null
                    file1Content = null
                    result = null
                }
            )

            FilePickerCard(
                title = t.targetTitle,
                subtitle = t.selectSub,
                iconRes = R.drawable.ic_lucide_file_json_2,
                selectedFileName = file2Name,
                selectedMeta = file2Content?.let { formatByteSize(it.toByteArray(Charsets.UTF_8).size) },
                onClick = { pickFile2.launch(arrayOf("*/*")) },
                onClear = {
                    file2Name = null
                    file2Content = null
                    result = null
                }
            )

            PrimaryActionButton(
                text = if (isComparing) t.comparing else t.compareAction,
                iconRes = R.drawable.ic_lucide_git_compare,
                enabled = file1Content != null && file2Content != null,
                isLoading = isComparing,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val f1 = file1Name ?: return@PrimaryActionButton
                    val c1 = file1Content ?: return@PrimaryActionButton
                    val f2 = file2Name ?: return@PrimaryActionButton
                    val c2 = file2Content ?: return@PrimaryActionButton
                    errorMsg = null
                    isComparing = true
                    scope.launch {
                        try {
                            val idx = appState.activeMappingIndex
                            val cmp = withContext(Dispatchers.Default) {
                                JsonToolkit.compareBackups(f1, c1, f2, c2, idx)
                            }
                            result = cmp
                            visibleCount = COMPARE_PAGE_SIZE
                            filter = if (cmp.addedCount + cmp.removedCount + cmp.changedCount > 0) {
                                BackupDiffFilter.CHANGES
                            } else {
                                BackupDiffFilter.ALL
                            }
                            appState.showToast(t.completeToast, ToastVariant.SUCCESS)
                        } catch (e: Exception) {
                            errorMsg = e.message ?: t.failed
                        } finally {
                            isComparing = false
                        }
                    }
                }
            )

            errorMsg?.let { ErrorBanner(message = it) }

            val cmp = result
            if (cmp != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(common.added, formatCount(cmp.addedCount), Modifier.weight(1f), accentColor = colors.success)
                    StatTile(common.removed, formatCount(cmp.removedCount), Modifier.weight(1f), accentColor = colors.error)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(common.changed, formatCount(cmp.changedCount), Modifier.weight(1f), accentColor = colors.warning)
                    StatTile(common.unchanged, formatCount(cmp.unchangedCount), Modifier.weight(1f))
                }

                SearchPillField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        visibleCount = COMPARE_PAGE_SIZE
                    },
                    placeholder = t.searchPlaceholder
                )

                OptionChipGroup(
                    options = BackupDiffFilter.entries,
                    value = filter,
                    onChange = {
                        filter = it
                        visibleCount = COMPARE_PAGE_SIZE
                    },
                    getLabel = {
                        when (it) {
                            BackupDiffFilter.CHANGES -> common.changes
                            BackupDiffFilter.ADDED -> common.added
                            BackupDiffFilter.REMOVED -> common.removed
                            BackupDiffFilter.CHANGED -> common.changed
                            BackupDiffFilter.UNCHANGED -> common.unchanged
                            BackupDiffFilter.ALL -> common.all
                        }
                    }
                )

                val filtered = remember(cmp, searchQuery, filter) {
                    val q = searchQuery.trim().lowercase()
                    cmp.diffs.filter { item ->
                        val matchesType = when (filter) {
                            BackupDiffFilter.CHANGES -> item.changeType != DiffChangeType.UNCHANGED
                            BackupDiffFilter.ADDED -> item.changeType == DiffChangeType.ADDED
                            BackupDiffFilter.REMOVED -> item.changeType == DiffChangeType.REMOVED
                            BackupDiffFilter.CHANGED -> item.changeType == DiffChangeType.CHANGED
                            BackupDiffFilter.UNCHANGED -> item.changeType == DiffChangeType.UNCHANGED
                            BackupDiffFilter.ALL -> true
                        }
                        if (!matchesType) return@filter false
                        if (q.isEmpty()) return@filter true
                        item.configId.lowercase().contains(q) ||
                            item.paramId.lowercase().contains(q) ||
                            item.configName.orEmpty().lowercase().contains(q) ||
                            item.paramName.orEmpty().lowercase().contains(q) ||
                            item.oldValue.orEmpty().lowercase().contains(q) ||
                            item.newValue.orEmpty().lowercase().contains(q)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompactPillButton(
                        text = "${common.copyDiff} (${filtered.size})",
                        iconRes = R.drawable.ic_lucide_copy,
                        enabled = filtered.isNotEmpty(),
                        onClick = {
                            val text = buildString {
                                appendLine("Backup Diff: ${cmp.file1Name} -> ${cmp.file2Name}")
                                appendLine("${common.added}: ${cmp.addedCount}, ${common.removed}: ${cmp.removedCount}, ${common.changed}: ${cmp.changedCount}")
                                appendLine()
                                filtered.take(2000).forEach { d ->
                                    val cfg = d.configName?.let { "$it (${d.configId})" } ?: d.configId
                                    val prm = d.paramName?.let { "$it (${d.paramId})" } ?: d.paramId
                                    when (d.changeType) {
                                        DiffChangeType.ADDED -> appendLine("[+] $cfg / $prm = ${d.newValue}")
                                        DiffChangeType.REMOVED -> appendLine("[-] $cfg / $prm = ${d.oldValue}")
                                        DiffChangeType.CHANGED -> appendLine("[~] $cfg / $prm: ${d.oldValue} -> ${d.newValue}")
                                        DiffChangeType.UNCHANGED -> appendLine("[=] $cfg / $prm = ${d.newValue}")
                                    }
                                }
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
                            text = t.noMatches,
                            style = TextStyle(
                                fontFamily = DmSansFontFamily,
                                fontSize = 14.sp,
                                color = colors.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    val page = filtered.take(visibleCount)
                    M3GroupCard {
                        page.forEachIndexed { idx, item ->
                            if (idx > 0) M3GroupDivider()
                            DiffItemRow(item = item, common = common)
                        }
                    }

                    if (filtered.size > visibleCount) {
                        SecondaryActionButton(
                            text = "${common.showMore} (${filtered.size - visibleCount} ${common.remaining})",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { visibleCount += COMPARE_PAGE_SIZE }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiffItemRow(item: BackupDiffItem, common: CommonTranslations) {
    val colors = InstaArchiveTheme.colors
    val badgeColor = when (item.changeType) {
        DiffChangeType.ADDED -> colors.success
        DiffChangeType.REMOVED -> colors.error
        DiffChangeType.CHANGED -> colors.warning
        DiffChangeType.UNCHANGED -> colors.onSurfaceVariant
    }
    val badgeLabel = when (item.changeType) {
        DiffChangeType.ADDED -> common.added.uppercase()
        DiffChangeType.REMOVED -> common.removed.uppercase()
        DiffChangeType.CHANGED -> common.changed.uppercase()
        DiffChangeType.UNCHANGED -> common.same.uppercase()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MonoBadge(
                text = badgeLabel,
                fg = badgeColor,
                bg = badgeColor.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
            )
            Text(
                text = item.configName ?: "${common.configLabel} #${item.configId}",
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = colors.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "#${item.configId}",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant
                )
            )
        }
        Text(
            text = "${item.paramName ?: "${common.paramLabel} #${item.paramId}"}  (${item.paramId})",
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.5.sp,
                color = colors.onSurfaceVariant
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        when (item.changeType) {
            DiffChangeType.ADDED -> {
                Text(
                    text = item.newValue.orEmpty(),
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = colors.success
                    )
                )
            }
            DiffChangeType.REMOVED -> {
                Text(
                    text = item.oldValue.orEmpty(),
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.LineThrough,
                        color = colors.error
                    )
                )
            }
            DiffChangeType.CHANGED -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.oldValue.orEmpty(),
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.LineThrough,
                            color = colors.onSurfaceVariant
                        )
                    )
                    Text(
                        text = "→",
                        style = TextStyle(fontFamily = DmSansFontFamily, fontSize = 12.sp, color = colors.onSurfaceVariant)
                    )
                    Text(
                        text = item.newValue.orEmpty(),
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = colors.warning
                        )
                    )
                }
            }
            DiffChangeType.UNCHANGED -> {
                Text(
                    text = item.newValue.orEmpty(),
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    )
                )
            }
        }
    }
}
