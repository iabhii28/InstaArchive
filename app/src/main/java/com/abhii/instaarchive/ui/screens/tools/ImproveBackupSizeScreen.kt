package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.abhii.instaarchive.data.ImproveBackupResult
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.MappingRequiredGate
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SettingToggleRow
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.JsonToolkit
import com.abhii.instaarchive.util.formatByteSize
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ImproveBackupSizeScreen(appState: AppState) {
    MappingRequiredGate(appState = appState) {
        val colors = InstaArchiveTheme.colors
        val t = appState.translations.improveSizeTool
        val common = appState.translations.common
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        var fileName by remember { mutableStateOf<String?>(null) }
        var fileContent by remember { mutableStateOf<String?>(null) }
        var prettyOutput by remember { mutableStateOf(true) }
        var isProcessing by remember { mutableStateOf(false) }
        var errorMsg by remember { mutableStateOf<String?>(null) }
        var result by remember { mutableStateOf<ImproveBackupResult?>(null) }
        var saveDialogOpen by remember { mutableStateOf(false) }
        var pendingSaveText by remember { mutableStateOf<String?>(null) }

        val saveLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json")
        ) { uri: Uri? ->
            val text = pendingSaveText
            pendingSaveText = null
            if (uri != null && text != null) {
                scope.launch {
                    try {
                        FileUtils.writeUriText(context, uri, text)
                        appState.showToast(t.savedToast, ToastVariant.SUCCESS)
                    } catch (e: Exception) {
                        appState.showToast(e.message ?: common.saveFileFailed, ToastVariant.ERROR)
                    }
                }
            }
        }

        val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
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
                    fileName = name
                    fileContent = text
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
                title = t.selectTitle,
                subtitle = t.selectSub,
                iconRes = R.drawable.ic_lucide_file_json,
                selectedFileName = fileName,
                selectedMeta = fileContent?.let { formatByteSize(it.toByteArray(Charsets.UTF_8).size) },
                onClick = { pickLauncher.launch(arrayOf("*/*")) },
                onClear = {
                    fileName = null
                    fileContent = null
                    result = null
                }
            )

            M3GroupCard {
                SettingToggleRow(
                    title = t.formattedOutput,
                    subtitle = t.formattedOutputSub,
                    iconRes = R.drawable.ic_lucide_code_2,
                    checked = prettyOutput,
                    onCheckedChange = {
                        prettyOutput = it
                        result = null
                    }
                )
            }

            PrimaryActionButton(
                text = if (isProcessing) t.processing else t.improveAction,
                iconRes = R.drawable.ic_lucide_sparkles,
                enabled = fileContent != null && appState.activeMappingIndex != null,
                isLoading = isProcessing,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val raw = fileContent ?: return@PrimaryActionButton
                    val idx = appState.activeMappingIndex ?: run {
                        appState.ensureMappingIndexReady()
                        errorMsg = appState.translations.flagAnalyser.stillLoading
                        return@PrimaryActionButton
                    }
                    errorMsg = null
                    isProcessing = true
                    scope.launch {
                        try {
                            val improved = withContext(Dispatchers.Default) {
                                JsonToolkit.improveBackupWithMapping(raw, idx, pretty = prettyOutput)
                            }
                            result = improved
                            appState.showToast(t.successToast, ToastVariant.SUCCESS)
                        } catch (e: Exception) {
                            errorMsg = e.message ?: t.failed
                        } finally {
                            isProcessing = false
                        }
                    }
                }
            )

            errorMsg?.let { ErrorBanner(message = it) }

            val res = result
            if (res != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(
                        label = t.originalSize,
                        value = formatByteSize(res.originalSizeBytes),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = t.newSize,
                        value = formatByteSize(res.improvedSizeBytes),
                        modifier = Modifier.weight(1f),
                        accentColor = colors.primary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(
                        label = t.configsResolved,
                        value = "${formatCount(res.resolvedConfigs)}/${formatCount(res.totalConfigs)}",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = t.paramsResolved,
                        value = "${formatCount(res.resolvedParams)}/${formatCount(res.totalParams)}",
                        modifier = Modifier.weight(1f)
                    )
                }

                StatusBanner(
                    title = t.successToast,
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

        val defaultOut = fileName?.replace(Regex("\\.json$", RegexOption.IGNORE_CASE), "")
            ?.plus("_improved.json") ?: "backup_improved.json"

        SaveFileDialog(
            open = saveDialogOpen,
            defaultName = defaultOut,
            extension = ".json",
            title = t.saveTitle,
            onConfirm = { chosen ->
                saveDialogOpen = false
                pendingSaveText = result?.improvedJson
                saveLauncher.launch(chosen)
            },
            onDismiss = { saveDialogOpen = false }
        )
    }
}
