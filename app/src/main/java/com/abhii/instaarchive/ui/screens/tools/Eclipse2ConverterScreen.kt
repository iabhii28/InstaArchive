package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.OptionChipGroup
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SecondaryActionButton
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.util.ECLIPSE2_MAX_CHARS
import com.abhii.instaarchive.util.ECLIPSE2_MAX_DEPTH
import com.abhii.instaarchive.util.ECLIPSE2_MAX_TOKENS
import com.abhii.instaarchive.util.Eclipse2Codec
import com.abhii.instaarchive.util.Eclipse2ConvertResult
import com.abhii.instaarchive.util.Eclipse2Mode
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Eclipse2ConverterScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations.eclipse2Tool
    val common = appState.translations.common
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf<String?>(null) }
    var rawText by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableStateOf(Eclipse2Mode.MC_OVERRIDES) }
    var isConverting by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<Eclipse2ConvertResult.Success?>(null) }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var pendingSaveText by remember { mutableStateOf<String?>(null) }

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
                    appState.showToast(e.message ?: common.saveFileFailed, ToastVariant.ERROR)
                }
            }
        }
    }

    val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        errorMsg = null
        result = null
        scope.launch {
            try {
                val name = FileUtils.getDisplayName(context, uri)
                val text = FileUtils.readUriText(context, uri)
                val detected = withContext(Dispatchers.Default) {
                    Eclipse2Codec.detectMode(name, text)
                }
                fileName = name
                rawText = text
                mode = detected
                isConverting = true
                val converted = withContext(Dispatchers.Default) {
                    Eclipse2Codec.convert(name, text, detected, autoTrimToLimit = true)
                }
                when (converted) {
                    is Eclipse2ConvertResult.Success -> {
                        result = converted
                        appState.showToast(t.convertedToast, ToastVariant.SUCCESS)
                    }
                    is Eclipse2ConvertResult.Error -> errorMsg = converted.error
                }
            } catch (e: Exception) {
                errorMsg = e.message ?: t.readFailed
            } finally {
                isConverting = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenIntroText(
            text = t.intro
                .replace("{chars}", formatCount(ECLIPSE2_MAX_CHARS))
                .replace("{tokens}", formatCount(ECLIPSE2_MAX_TOKENS))
                .replace("{depth}", ECLIPSE2_MAX_DEPTH.toString())
        )

        FilePickerCard(
            title = t.selectTitle,
            subtitle = t.selectSub,
            iconRes = R.drawable.ic_lucide_shield_check,
            selectedFileName = fileName,
            onClick = { pickLauncher.launch(arrayOf("*/*")) },
            onClear = {
                fileName = null
                rawText = null
                result = null
                errorMsg = null
            }
        )

        if (rawText != null) {
            OptionChipGroup(
                options = Eclipse2Mode.entries,
                value = mode,
                onChange = { nextMode ->
                    mode = nextMode
                    val name = fileName ?: return@OptionChipGroup
                    val raw = rawText ?: return@OptionChipGroup
                    errorMsg = null
                    isConverting = true
                    scope.launch {
                        try {
                            val converted = withContext(Dispatchers.Default) {
                                Eclipse2Codec.convert(name, raw, nextMode, autoTrimToLimit = true)
                            }
                            when (converted) {
                                is Eclipse2ConvertResult.Success -> result = converted
                                is Eclipse2ConvertResult.Error -> {
                                    result = null
                                    errorMsg = converted.error
                                }
                            }
                        } finally {
                            isConverting = false
                        }
                    }
                },
                getLabel = {
                    if (it == Eclipse2Mode.MC_OVERRIDES) t.modeMcOverrides else t.modeSettings
                }
            )
        }

        if (isConverting) {
            PrimaryActionButton(
                text = t.converting,
                isLoading = true,
                modifier = Modifier.fillMaxWidth(),
                onClick = {}
            )
        }

        errorMsg?.let { ErrorBanner(message = it) }

        val ok = result
        if (ok != null) {
            StatusBanner(
                title = if (ok.after.passed) t.compatibleTitle else t.warningsTitle,
                subtitle = "${t.detectedPrefix}: ${ok.detectedFormat}" +
                    (if (ok.trimmedConfigCount > 0) " · ${t.trimmedNote.replace("{count}", ok.trimmedConfigCount.toString())}" else "") +
                    (if (ok.repairedSyntax) " · ${t.repairedNote}" else "") +
                    " · ${common.readyToDownload}",
                iconRes = if (ok.after.passed) R.drawable.ic_lucide_shield_check else R.drawable.ic_lucide_shield_alert,
                toneColor = if (ok.after.passed) colors.success else colors.warning
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(t.chars, formatCount(ok.after.chars), Modifier.weight(1f))
                StatTile(t.tokens, formatCount(ok.after.tokens), Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(t.depth, "${ok.after.maxDepth}/$ECLIPSE2_MAX_DEPTH", Modifier.weight(1f))
                StatTile(
                    label = if (ok.mode == Eclipse2Mode.SETTINGS) t.settingsLabel else common.flags,
                    value = formatCount(ok.itemCount),
                    Modifier.weight(1f),
                    accentColor = colors.primary
                )
            }

            if (ok.before.issues.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = t.issuesFixedTitle,
                            style = TextStyle(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = colors.onSurface
                            )
                        )
                        ok.before.issues.forEach { issue ->
                            Text(
                                text = "• $issue",
                                style = TextStyle(
                                    fontFamily = DmSansFontFamily,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = colors.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            PrimaryActionButton(
                text = "${common.save} ${ok.outputFileName}",
                iconRes = R.drawable.ic_lucide_download,
                modifier = Modifier.fillMaxWidth(),
                onClick = { saveDialogOpen = true }
            )

            SecondaryActionButton(
                text = common.convertAnother,
                iconRes = R.drawable.ic_lucide_refresh_cw,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    fileName = null
                    rawText = null
                    result = null
                    errorMsg = null
                }
            )
        }
    }

    SaveFileDialog(
        open = saveDialogOpen,
        defaultName = result?.outputFileName ?: "mc_overrides.json",
        extension = ".json",
        title = t.saveTitle,
        onConfirm = { chosen ->
            saveDialogOpen = false
            pendingSaveText = result?.outputJson
            saveLauncher.launch(chosen)
        },
        onDismiss = { saveDialogOpen = false }
    )
}
