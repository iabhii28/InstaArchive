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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.LucideInlineSpinner
import com.abhii.instaarchive.ui.components.MonoBadge
import com.abhii.instaarchive.ui.components.PrimaryActionButton
import com.abhii.instaarchive.ui.components.SaveFileDialog
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.StatusBanner
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.InstaPrimeCodec
import com.abhii.instaarchive.util.UnpackedEntryItem
import com.abhii.instaarchive.util.UnpackedZipResult
import com.abhii.instaarchive.util.formatByteSize
import kotlinx.coroutines.launch

@Composable
fun ZipToJsonScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations.zipToJsonTool
    val common = appState.translations.common
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var zipName by remember { mutableStateOf<String?>(null) }
    var isUnpacking by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<UnpackedZipResult?>(null) }
    var dialogEntry by remember { mutableStateOf<UnpackedEntryItem?>(null) }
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

    val pickZip = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        errorMsg = null
        result = null
        isUnpacking = true
        scope.launch {
            try {
                val name = FileUtils.getDisplayName(context, uri)
                val bytes = FileUtils.readUriBytes(context, uri)
                val unpacked = InstaPrimeCodec.unpackZip(context, bytes)
                zipName = name
                result = unpacked
                val fileWord = if (unpacked.entries.size == 1) common.fileSingular else common.filePlural
                appState.showToast("${t.extractedToast} ${unpacked.entries.size} $fileWord", ToastVariant.SUCCESS)
            } catch (e: Exception) {
                errorMsg = e.message ?: t.unpackFailed
            } finally {
                isUnpacking = false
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
            iconRes = R.drawable.ic_lucide_folder_open,
            selectedFileName = zipName,
            onClick = { pickZip.launch(arrayOf("*/*")) },
            onClear = {
                zipName = null
                result = null
                errorMsg = null
            }
        )

        if (isUnpacking) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LucideInlineSpinner(tint = colors.primary, modifier = Modifier.size(20.dp))
                    Text(
                        text = t.decrypting,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = colors.onSurface
                        )
                    )
                }
            }
        }

        errorMsg?.let { ErrorBanner(message = it) }

        val unpacked = result
        if (unpacked != null) {
            StatusBanner(
                title = if (unpacked.commentVerified) t.verifiedTitle
                else if (unpacked.rawComment.isNotBlank()) t.customCommentTitle
                else t.noCommentTitle,
                subtitle = when {
                    unpacked.commentVerified -> unpacked.decryptedComment ?: InstaPrimeCodec.COMMENT_PLAIN
                    unpacked.decryptedComment != null -> unpacked.decryptedComment
                    unpacked.rawComment.isNotBlank() -> unpacked.rawComment.take(120)
                    else -> t.noCommentSub
                },
                iconRes = if (unpacked.commentVerified) R.drawable.ic_lucide_shield_check
                else R.drawable.ic_lucide_shield_alert,
                toneColor = if (unpacked.commentVerified) colors.success else colors.warning
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                unpacked.entries.forEach { entry ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = entry.outputName,
                                    style = TextStyle(
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = colors.onSurface
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.entryName,
                                        style = TextStyle(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = colors.onSurfaceVariant
                                        )
                                    )
                                    MonoBadge(text = formatByteSize(entry.sizeBytes))
                                    if (entry.encrypted) {
                                        MonoBadge(
                                            text = t.decryptedBadge,
                                            fg = colors.success,
                                            bg = colors.success.copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                                        )
                                    }
                                }
                            }

                            PrimaryActionButton(
                                text = "${common.save} ${entry.outputName}",
                                iconRes = R.drawable.ic_lucide_download,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { dialogEntry = entry }
                            )
                        }
                    }
                }
            }
        }
    }

    val activeSaveEntry = dialogEntry
    SaveFileDialog(
        open = activeSaveEntry != null,
        defaultName = activeSaveEntry?.outputName ?: "extracted.json",
        extension = ".json",
        title = t.saveTitle,
        onConfirm = { chosen ->
            val content = activeSaveEntry?.content
            dialogEntry = null
            if (content != null) {
                pendingSaveText = content
                saveLauncher.launch(chosen)
            }
        },
        onDismiss = { dialogEntry = null }
    )
}
