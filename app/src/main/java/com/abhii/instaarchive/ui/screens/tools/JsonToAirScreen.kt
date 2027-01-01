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
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SecondaryActionButton
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.util.AirCodec
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.JsonToAirResult
import com.abhii.instaarchive.util.formatByteSize
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun JsonToAirScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations.jsonToAirTool
    val common = appState.translations.common
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<JsonToAirResult.Success?>(null) }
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
                val raw = FileUtils.readUriText(context, uri)
                val converted = withContext(Dispatchers.Default) {
                    AirCodec.jsonToAir(raw)
                }
                fileName = name
                when (converted) {
                    is JsonToAirResult.Success -> {
                        result = converted
                        appState.showToast(t.convertedToast, ToastVariant.SUCCESS)
                    }
                    is JsonToAirResult.Error -> {
                        errorMsg = converted.error
                    }
                }
            } catch (e: Exception) {
                errorMsg = e.message ?: t.readFailed
            }
        }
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
                iconRes = R.drawable.ic_lucide_file_json_2,
                selectedFileName = fileName,
                onClick = { pickLauncher.launch(arrayOf("*/*")) }
            )

            errorMsg?.let { ErrorBanner(message = it) }
        } else {
            val subtitle = buildString {
                if (ok.unwrapped) {
                    append(t.unwrappedNote)
                    append(" · ")
                }
                append(common.readyToDownload)
            }
            StatusBanner(
                title = t.readyTitle,
                subtitle = subtitle,
                iconRes = R.drawable.ic_lucide_check_circle_2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(t.formatLabel, "AIR1", Modifier.weight(1f))
                StatTile(common.flags, formatCount(ok.flagCount), Modifier.weight(1f), accentColor = colors.primary)
                StatTile(common.size, formatByteSize(ok.sizeBytes), Modifier.weight(1f))
            }

            PrimaryActionButton(
                text = t.saveAction,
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
                    result = null
                    errorMsg = null
                }
            )
        }
    }

    val defaultOut = AirCodec.createAirFileName(fileName)

    SaveFileDialog(
        open = saveDialogOpen,
        defaultName = defaultOut,
        extension = ".air",
        title = t.saveTitle,
        onConfirm = { chosen ->
            saveDialogOpen = false
            pendingSaveText = result?.outputAir
            saveLauncher.launch(chosen)
        },
        onDismiss = { saveDialogOpen = false }
    )
}
