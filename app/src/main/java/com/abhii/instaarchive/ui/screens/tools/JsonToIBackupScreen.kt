package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.abhii.instaarchive.ui.components.LabeledTextField
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SecondaryActionButton
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.FlagAnalyser
import com.abhii.instaarchive.util.IBackupCodec
import com.abhii.instaarchive.util.IBackupExportFormat
import com.abhii.instaarchive.util.IBackupMetadata
import com.abhii.instaarchive.util.JsonBackupInspectionResult
import com.abhii.instaarchive.util.JsonToIBackupResult
import com.abhii.instaarchive.util.formatByteSize
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun JsonToIBackupScreen(appState: AppState) {
    val t = appState.translations.jsonToIbackupTool
    val common = appState.translations.common
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf<String?>(null) }
    var rawJson by remember { mutableStateOf<String?>(null) }
    var inspected by remember { mutableStateOf<JsonBackupInspectionResult.Success?>(null) }

    var backupName by remember { mutableStateOf("") }
    var authorName by remember { mutableStateOf("") }
    var version by remember { mutableStateOf("v1.0") }
    var changelog by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isBuilding by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<JsonToIBackupResult.Success?>(null) }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var pendingSaveText by remember { mutableStateOf<String?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        val content = pendingSaveText
        pendingSaveText = null
        if (uri != null && content != null) {
            scope.launch {
                try {
                    FileUtils.writeUriText(context, uri, content)
                    appState.showToast(t.savedToast, ToastVariant.SUCCESS)
                } catch (e: Exception) {
                    appState.showToast(e.message ?: t.saveFailedToast, ToastVariant.ERROR)
                }
            }
        }
    }

    val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        errorMsg = null
        formError = null
        result = null
        scope.launch {
            try {
                val name = FileUtils.getDisplayName(context, uri)
                val raw = FileUtils.readUriText(context, uri)
                val check = withContext(Dispatchers.Default) {
                    IBackupCodec.inspectJsonBackup(raw)
                }
                when (check) {
                    is JsonBackupInspectionResult.Error -> {
                        errorMsg = check.error
                        fileName = null
                        rawJson = null
                        inspected = null
                    }
                    is JsonBackupInspectionResult.Success -> {
                        fileName = name
                        rawJson = raw
                        inspected = check
                        val existing = check.existingInfo
                        if (existing != null) {
                            if (existing.name.isNotBlank()) backupName = existing.name.take(40)
                            if (existing.author.isNotBlank()) authorName = existing.author.take(40)
                            if (existing.version.isNotBlank()) version = IBackupCodec.normalizeVersion(existing.version).take(24)
                            if (!existing.changelog.isNullOrBlank()) changelog = existing.changelog.take(2500)
                        } else if (backupName.isBlank()) {
                            backupName = name
                                .replace(Regex("\\.(json|ibackup)$", RegexOption.IGNORE_CASE), "")
                                .replace(Regex("[_-]+"), " ")
                                .trim()
                                .take(40)
                        }
                        if (appState.activeMapping != null && appState.activeMappingIndex == null) {
                            appState.ensureMappingIndexReady()
                        }
                    }
                }
            } catch (e: Exception) {
                errorMsg = e.message ?: t.readFailed
            }
        }
    }

    val autoFileName = remember(backupName, version) {
        IBackupCodec.createFileName(backupName.ifBlank { "ifl_backup" }, version.ifBlank { "v1" })
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val ok = result
        if (ok == null) {
            ScreenIntroText(text = t.intro)

            FilePickerCard(
                title = t.selectTitle,
                subtitle = t.selectSub,
                iconRes = R.drawable.ic_lucide_file_code_2,
                selectedFileName = fileName,
                selectedMeta = inspected?.let {
                    "${formatCount(it.flagCount)} ${common.flagPlural} · ${formatCount(it.subFlagCount)} ${common.subFlagPlural} · ${formatByteSize(it.sizeBytes)}"
                },
                onClick = { pickLauncher.launch(arrayOf("*/*")) },
                onClear = {
                    fileName = null
                    rawJson = null
                    inspected = null
                    formError = null
                    errorMsg = null
                }
            )

            errorMsg?.let { ErrorBanner(message = it) }

            val info = inspected
            if (info != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(common.flags, formatCount(info.flagCount), Modifier.weight(1f))
                    StatTile(common.subFlags, formatCount(info.subFlagCount), Modifier.weight(1f))
                    StatTile(t.rawSize, formatByteSize(info.sizeBytes), Modifier.weight(1f))
                }

                M3GroupCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LabeledTextField(
                            label = t.backupNameLabel,
                            value = backupName,
                            onValueChange = {
                                backupName = it
                                formError = null
                            },
                            placeholder = t.backupNamePlaceholder,
                            maxLength = 40
                        )

                        LabeledTextField(
                            label = t.authorNameLabel,
                            value = authorName,
                            onValueChange = {
                                authorName = it
                                formError = null
                            },
                            placeholder = t.authorNamePlaceholder,
                            maxLength = 40
                        )

                        LabeledTextField(
                            label = t.versionLabel,
                            value = version,
                            onValueChange = {
                                version = it
                                formError = null
                            },
                            placeholder = t.versionPlaceholder,
                            helper = t.versionHelper,
                            maxLength = 24,
                            onBlur = {
                                if (version.isNotBlank()) {
                                    version = IBackupCodec.normalizeVersion(version).take(24)
                                }
                            }
                        )

                        LabeledTextField(
                            label = t.changelogLabel,
                            value = changelog,
                            onValueChange = { changelog = it },
                            placeholder = t.changelogPlaceholder,
                            maxLength = 2500,
                            singleLine = false,
                            minHeight = 110.dp,
                            trailingHeader = {
                                CompactPillButton(
                                    text = t.autoGenerate,
                                    iconRes = R.drawable.ic_lucide_sparkles,
                                    onClick = {
                                        scope.launch {
                                            val topCategories = withContext(Dispatchers.Default) {
                                                val mapIdx = appState.activeMappingIndex
                                                if (mapIdx != null) {
                                                    try {
                                                        FlagAnalyser.analyseBackupFlags(
                                                            fileName ?: "backup.json",
                                                            info.cleanJson,
                                                            mapIdx
                                                        ).categories.take(5).map { it.label to it.flags.size }
                                                    } catch (_: Exception) {
                                                        emptyList()
                                                    }
                                                } else {
                                                    emptyList()
                                                }
                                            }
                                            changelog = IBackupCodec.generateChangelog(
                                                name = backupName,
                                                author = authorName,
                                                version = version,
                                                flagCount = info.flagCount,
                                                subFlagCount = info.subFlagCount,
                                                topCategories = topCategories
                                            )
                                            appState.showToast(t.changelogToast, ToastVariant.INFO)
                                        }
                                    }
                                )
                            }
                        )
                    }
                }

                formError?.let { ErrorBanner(message = it) }

                PrimaryActionButton(
                    text = if (isBuilding) t.creating else t.createAction,
                    iconRes = R.drawable.ic_lucide_file_code_2,
                    isLoading = isBuilding,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val normalizedVer = IBackupCodec.normalizeVersion(version).take(24)
                        version = normalizedVer
                        if (backupName.isBlank() || authorName.isBlank() || normalizedVer.isBlank()) {
                            formError = t.requiredError
                            return@PrimaryActionButton
                        }
                        val src = rawJson ?: return@PrimaryActionButton
                        formError = null
                        isBuilding = true
                        scope.launch {
                            try {
                                val res = withContext(Dispatchers.Default) {
                                    IBackupCodec.convertJsonToIBackup(
                                        rawJson = src,
                                        format = IBackupExportFormat.WRAPPED_JSON,
                                        metadata = IBackupMetadata(
                                            name = backupName,
                                            author = authorName,
                                            version = normalizedVer,
                                            changelog = changelog.takeIf { it.isNotBlank() }
                                        )
                                    )
                                }
                                when (res) {
                                    is JsonToIBackupResult.Success -> {
                                        result = res
                                        appState.showToast("${t.createdToast} ${res.fileName}", ToastVariant.SUCCESS)
                                    }
                                    is JsonToIBackupResult.Error -> {
                                        formError = res.error
                                    }
                                }
                            } finally {
                                isBuilding = false
                            }
                        }
                    }
                )
            }
        } else {
            StatusBanner(
                title = t.readyTitle,
                subtitle = "${ok.info?.name.orEmpty()} (${ok.info?.version.orEmpty()}) ${t.byWord} ${ok.info?.author.orEmpty()} · ${common.readyToDownload}",
                iconRes = R.drawable.ic_lucide_check_circle_2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(common.flags, formatCount(ok.flagCount), Modifier.weight(1f))
                StatTile(common.subFlags, formatCount(ok.subFlagCount), Modifier.weight(1f))
                StatTile(common.size, formatByteSize(ok.sizeBytes), Modifier.weight(1f))
            }

            PrimaryActionButton(
                text = t.saveAction,
                iconRes = R.drawable.ic_lucide_download,
                modifier = Modifier.fillMaxWidth(),
                onClick = { saveDialogOpen = true }
            )

            SecondaryActionButton(
                text = t.createAnother,
                iconRes = R.drawable.ic_lucide_refresh_cw,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    result = null
                    formError = null
                }
            )
        }
    }

    SaveFileDialog(
        open = saveDialogOpen,
        defaultName = result?.fileName ?: autoFileName,
        extension = ".ibackup",
        title = t.saveTitle,
        onConfirm = { chosen ->
            saveDialogOpen = false
            pendingSaveText = result?.output
            saveLauncher.launch(chosen)
        },
        onDismiss = { saveDialogOpen = false }
    )
}
