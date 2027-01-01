package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.BackupStats
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.components.OptionChipGroup
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.ui.components.performSoftHaptic
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.JsonToolkit
import com.abhii.instaarchive.util.formatByteSize
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class SelectedMergeFile(
    val id: Long,
    val name: String,
    val content: String,
    val sizeBytes: Int
)

private enum class MergeStrategy(val key: String) {
    OVERWRITE("overwrite"),
    KEEP_FIRST("keep_first")
}

@Composable
fun MergeBackupScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations.mergeTool
    val common = appState.translations.common
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val scope = rememberCoroutineScope()

    val files = remember { mutableStateListOf<SelectedMergeFile>() }
    var fileCounter by remember { mutableStateOf(0L) }
    var strategy by remember { mutableStateOf(MergeStrategy.OVERWRITE) }
    var isMerging by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var mergedJson by remember { mutableStateOf<String?>(null) }
    var mergedStats by remember { mutableStateOf<BackupStats?>(null) }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var pendingSaveText by remember { mutableStateOf<String?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val content = pendingSaveText
        pendingSaveText = null
        if (uri != null && content != null) {
            scope.launch {
                try {
                    FileUtils.writeUriText(context, uri, content)
                    appState.showToast(t.savedToast, ToastVariant.SUCCESS)
                } catch (e: Exception) {
                    appState.showToast(e.message ?: common.saveFileFailed, ToastVariant.ERROR)
                }
            }
        }
    }

    val pickLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        errorMsg = null
        scope.launch {
            var added = 0
            for (uri in uris) {
                try {
                    val name = FileUtils.getDisplayName(context, uri)
                    val text = FileUtils.readUriText(context, uri)
                    if (!FileUtils.isValidJson(text)) {
                        errorMsg = "\"$name\" ${common.invalidJsonFile}"
                        continue
                    }
                    files.add(
                        SelectedMergeFile(
                            id = ++fileCounter,
                            name = name,
                            content = text,
                            sizeBytes = text.toByteArray(Charsets.UTF_8).size
                        )
                    )
                    added++
                } catch (e: Exception) {
                    errorMsg = e.message ?: common.readFileFailed
                }
            }
            if (added > 0) {
                mergedJson = null
                mergedStats = null
                val fileWord = if (added == 1) common.fileSingular else common.filePlural
                appState.showToast("${t.addedToast} $added $fileWord", ToastVariant.INFO)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenIntroText(text = t.intro)

        M3GroupCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        performSoftHaptic(view, hapticEnabled)
                        pickLauncher.launch(arrayOf("*/*"))
                    }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_file_plus_2),
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t.addFiles,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = colors.onSurface
                        )
                    )
                    val fileWord = if (files.size == 1) common.fileSingular else common.filePlural
                    Text(
                        text = if (files.isEmpty()) t.selectHint
                        else "${files.size} $fileWord ${t.selectedSuffix}",
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_lucide_upload),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (files.isNotEmpty()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(title = "${t.selectedFiles} (${files.size})")
                M3GroupCard {
                    files.forEachIndexed { idx, file ->
                        if (idx > 0) M3GroupDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_lucide_file_json),
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.name,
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
                                    text = formatByteSize(file.sizeBytes),
                                    style = TextStyle(
                                        fontFamily = DmSansFontFamily,
                                        fontSize = 12.sp,
                                        color = colors.onSurfaceVariant
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        performSoftHaptic(view, hapticEnabled)
                                        files.removeAll { it.id == file.id }
                                        mergedJson = null
                                        mergedStats = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_lucide_trash_2),
                                    contentDescription = common.remove,
                                    tint = colors.error,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = t.conflictStrategy)
                OptionChipGroup(
                    options = MergeStrategy.entries,
                    value = strategy,
                    onChange = {
                        strategy = it
                        mergedJson = null
                        mergedStats = null
                    },
                    getLabel = {
                        if (it == MergeStrategy.OVERWRITE) t.overwriteDuplicates else t.keepFirstValue
                    }
                )
            }

            PrimaryActionButton(
                text = if (isMerging) t.merging else t.mergeAction,
                iconRes = R.drawable.ic_lucide_layers,
                enabled = files.size >= 2,
                isLoading = isMerging,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    errorMsg = null
                    isMerging = true
                    scope.launch {
                        try {
                            val contents = files.map { it.content }
                            val stratKey = strategy.key
                            val (out, stats) = withContext(Dispatchers.Default) {
                                val merged = JsonToolkit.mergeBackups(contents, stratKey)
                                merged to JsonToolkit.calculateStats(merged)
                            }
                            mergedJson = out
                            mergedStats = stats
                            appState.showToast("${t.mergedToast} (${files.size})", ToastVariant.SUCCESS)
                        } catch (e: Exception) {
                            errorMsg = e.message ?: t.mergedFailed
                        } finally {
                            isMerging = false
                        }
                    }
                }
            )
        }

        errorMsg?.let { ErrorBanner(message = it) }

        val result = mergedJson
        val stats = mergedStats
        if (result != null && stats != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(common.configs, formatCount(stats.totalConfigs), Modifier.weight(1f))
                StatTile(common.params, formatCount(stats.totalParams), Modifier.weight(1f))
                StatTile(common.size, stats.formattedSize, Modifier.weight(1f))
            }

            StatusBanner(
                title = t.mergedToast,
                subtitle = common.readyToDownload,
                iconRes = R.drawable.ic_lucide_check_circle_2
            )

            PrimaryActionButton(
                text = common.saveJson,
                iconRes = R.drawable.ic_lucide_download,
                modifier = Modifier.fillMaxWidth(),
                onClick = { saveDialogOpen = true }
            )
        }
    }

    SaveFileDialog(
        open = saveDialogOpen,
        defaultName = "merged_backup.json",
        extension = ".json",
        title = t.saveTitle,
        onConfirm = { fileName ->
            saveDialogOpen = false
            pendingSaveText = mergedJson
            saveLauncher.launch(fileName)
        },
        onDismiss = { saveDialogOpen = false }
    )
}
