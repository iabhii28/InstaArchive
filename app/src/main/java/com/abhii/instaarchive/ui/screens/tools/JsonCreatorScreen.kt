package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.CompactPillButton
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.MonoBadge
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.JsonToolkit
import com.abhii.instaarchive.util.formatByteSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JsonCreatorScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations.jsonCreatorTool
    val common = appState.translations.common
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var rawText by remember { mutableStateOf("") }
    var repairNotes by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var pendingSaveText by remember { mutableStateOf<String?>(null) }

    val isValid = remember(rawText) {
        if (rawText.isBlank()) false else FileUtils.isValidJson(rawText)
    }
    val sizeBytes = remember(rawText) { rawText.toByteArray(Charsets.UTF_8).size }

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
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

    val loadLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val text = FileUtils.readUriText(context, uri)
                rawText = text
                repairNotes = emptyList()
                errorMsg = null
                appState.showToast("${t.loadedToast} ${FileUtils.getDisplayName(context, uri)}", ToastVariant.INFO)
            } catch (e: Exception) {
                errorMsg = e.message ?: common.readFileFailed
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenIntroText(text = t.intro)

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactPillButton(
                text = t.paste,
                iconRes = R.drawable.ic_lucide_clipboard_paste,
                onClick = {
                    val clip = FileUtils.readClipboardText(context)
                    if (!clip.isNullOrEmpty()) {
                        rawText = clip
                        errorMsg = null
                        repairNotes = emptyList()
                        appState.showToast(t.pastedToast, ToastVariant.INFO)
                    } else {
                        appState.showToast(t.clipboardEmpty, ToastVariant.INFO)
                    }
                }
            )
            CompactPillButton(
                text = t.loadFile,
                iconRes = R.drawable.ic_lucide_folder_open,
                onClick = { loadLauncher.launch(arrayOf("*/*")) }
            )
            CompactPillButton(
                text = common.clear,
                iconRes = R.drawable.ic_lucide_trash_2,
                enabled = rawText.isNotEmpty(),
                onClick = {
                    rawText = ""
                    repairNotes = emptyList()
                    errorMsg = null
                }
            )
        }

        // Live validity & size status bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (rawText.isNotBlank()) {
                val badgeColor = if (isValid) colors.success else colors.error
                MonoBadge(
                    text = if (isValid) t.validBadge else t.needsRepairBadge,
                    fg = badgeColor,
                    bg = badgeColor.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                )
            }
            MonoBadge(text = formatByteSize(sizeBytes))
        }

        // 340dp monospace code editor
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(20.dp))
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            if (rawText.isEmpty()) {
                Text(
                    text = "{\n  \"55416:\": [\"1: : true\"]\n}",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = colors.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                )
            }
            BasicTextField(
                value = rawText,
                onValueChange = {
                    rawText = it
                    errorMsg = null
                },
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurface
                ),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }

        PrimaryActionButton(
            text = t.convertFormat,
            iconRes = R.drawable.ic_lucide_wand_2,
            enabled = rawText.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                scope.launch {
                    val repair = withContext(Dispatchers.Default) {
                        JsonToolkit.autoRepairJson(rawText)
                    }
                    rawText = repair.repaired
                    repairNotes = repair.fixes
                    if (repair.isValid) {
                        errorMsg = null
                        appState.showToast(t.formattedToast, ToastVariant.SUCCESS)
                    } else {
                        errorMsg = t.repairFailed
                    }
                }
            }
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactPillButton(
                text = common.copyJson,
                iconRes = R.drawable.ic_lucide_copy,
                enabled = rawText.isNotBlank(),
                onClick = {
                    if (FileUtils.copyToClipboard(context, rawText)) {
                        appState.showToast(t.copiedToast, ToastVariant.SUCCESS)
                    }
                }
            )
            CompactPillButton(
                text = common.saveJson,
                iconRes = R.drawable.ic_lucide_download,
                primary = true,
                enabled = rawText.isNotBlank(),
                onClick = {
                    scope.launch {
                        val prepared = withContext(Dispatchers.Default) {
                            if (FileUtils.isValidJson(rawText)) {
                                JsonToolkit.tryFormatJson(rawText).output
                            } else {
                                JsonToolkit.autoRepairJson(rawText).repaired
                            }
                        }
                        rawText = prepared
                        saveDialogOpen = true
                    }
                }
            )
        }

        errorMsg?.let { ErrorBanner(message = it) }

        if (repairNotes.isNotEmpty() && errorMsg == null) {
            StatusBanner(
                title = t.formattingNotes,
                subtitle = repairNotes.joinToString("\n• ", prefix = "• "),
                iconRes = R.drawable.ic_lucide_check_circle_2
            )
        }
    }

    SaveFileDialog(
        open = saveDialogOpen,
        defaultName = "backup.json",
        extension = ".json",
        title = t.saveTitle,
        onConfirm = { chosen ->
            saveDialogOpen = false
            pendingSaveText = rawText
            saveLauncher.launch(chosen)
        },
        onDismiss = { saveDialogOpen = false }
    )
}
