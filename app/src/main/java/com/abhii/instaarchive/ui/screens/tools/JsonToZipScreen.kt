package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.CompactPillButton
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.InstaPrimeCodec
import com.abhii.instaarchive.util.PackedZipResult
import com.abhii.instaarchive.util.formatByteSize
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JsonToZipScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations.jsonToZipTool
    val common = appState.translations.common
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var backupName by remember { mutableStateOf<String?>(null) }
    var backupContent by remember { mutableStateOf<String?>(null) }
    var mappingName by remember { mutableStateOf<String?>(null) }
    var mappingContent by remember { mutableStateOf<String?>(null) }
    var isPacking by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var packedResult by remember { mutableStateOf<PackedZipResult?>(null) }
    var outputFileName by remember { mutableStateOf("instaprime_backup.zip") }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var saveAgainOnly by remember { mutableStateOf(false) }
    var pendingSaveBytes by remember { mutableStateOf<ByteArray?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri: Uri? ->
        val bytes = pendingSaveBytes
        pendingSaveBytes = null
        if (uri != null && bytes != null) {
            scope.launch {
                try {
                    FileUtils.writeUriBytes(context, uri, bytes)
                    appState.showToast(t.savedToast, ToastVariant.SUCCESS)
                } catch (e: Exception) {
                    appState.showToast(e.message ?: t.saveFailedToast, ToastVariant.ERROR)
                }
            }
        }
    }

    val pickBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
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
                backupName = name
                backupContent = text
                packedResult = null
            } catch (e: Exception) {
                errorMsg = e.message ?: common.readFileFailed
            }
        }
    }

    val pickMapping = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        errorMsg = null
        scope.launch {
            try {
                val name = FileUtils.getDisplayName(context, uri)
                val text = FileUtils.readUriText(context, uri)
                mappingName = name
                mappingContent = text
                packedResult = null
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
            title = t.selectBackupTitle,
            subtitle = t.selectBackupSub,
            iconRes = R.drawable.ic_lucide_file_json,
            selectedFileName = backupName,
            selectedMeta = backupContent?.let { formatByteSize(it.toByteArray(Charsets.UTF_8).size) },
            onClick = { pickBackup.launch(arrayOf("*/*")) },
            onClear = {
                backupName = null
                backupContent = null
                packedResult = null
            }
        )

        FilePickerCard(
            title = t.selectDefsTitle,
            subtitle = t.selectDefsSub,
            iconRes = R.drawable.ic_lucide_file_text,
            selectedFileName = mappingName,
            selectedMeta = mappingContent?.let { formatByteSize(it.toByteArray(Charsets.UTF_8).size) },
            onClick = { pickMapping.launch(arrayOf("*/*")) },
            onClear = {
                mappingName = null
                mappingContent = null
                packedResult = null
            }
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val activeMap = appState.activeMapping
            if (activeMap != null) {
                CompactPillButton(
                    text = t.useLatest,
                    iconRes = R.drawable.ic_lucide_sparkles,
                    onClick = {
                        mappingName = t.loadedAuto
                        mappingContent = activeMap.rawContent
                        packedResult = null
                    }
                )
            }
            CompactPillButton(
                text = t.useEmpty,
                iconRes = R.drawable.ic_lucide_code_2,
                onClick = {
                    mappingName = t.emptyLabel
                    mappingContent = "{}"
                    packedResult = null
                }
            )
        }

        PrimaryActionButton(
            text = if (isPacking) t.packing else t.createAction,
            iconRes = R.drawable.ic_lucide_file_archive,
            enabled = backupContent != null && mappingContent != null,
            isLoading = isPacking,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                errorMsg = null
                saveAgainOnly = false
                saveDialogOpen = true
            }
        )

        errorMsg?.let { ErrorBanner(message = it) }

        val packed = packedResult
        if (packed != null) {
            StatusBanner(
                title = t.readyTitle,
                subtitle = t.readySub,
                iconRes = R.drawable.ic_lucide_shield_check
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(t.outputSize, formatByteSize(packed.bytes.size), Modifier.weight(1f))
                StatTile(t.entries, "${packed.entries.size}", Modifier.weight(1f), accentColor = colors.primary)
            }

            CompactPillButton(
                text = t.saveAgain,
                iconRes = R.drawable.ic_lucide_download,
                primary = true,
                onClick = {
                    saveAgainOnly = true
                    saveDialogOpen = true
                }
            )
        }
    }

    SaveFileDialog(
        open = saveDialogOpen,
        defaultName = outputFileName,
        extension = ".zip",
        title = t.saveTitle,
        onConfirm = { chosen ->
            saveDialogOpen = false
            outputFileName = chosen
            if (saveAgainOnly) {
                val existing = packedResult ?: return@SaveFileDialog
                pendingSaveBytes = existing.bytes
                saveLauncher.launch(chosen)
                return@SaveFileDialog
            }
            val mc = backupContent ?: return@SaveFileDialog
            val map = mappingContent ?: return@SaveFileDialog
            isPacking = true
            errorMsg = null
            scope.launch {
                try {
                    val res = InstaPrimeCodec.packZip(mc, map)
                    packedResult = res
                    pendingSaveBytes = res.bytes
                    saveLauncher.launch(chosen)
                } catch (e: Exception) {
                    errorMsg = e.message ?: t.packFailed
                } finally {
                    isPacking = false
                }
            }
        },
        onDismiss = { saveDialogOpen = false }
    )
}
