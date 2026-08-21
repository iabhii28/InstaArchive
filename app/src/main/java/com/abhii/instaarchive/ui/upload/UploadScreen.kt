package com.abhii.instaarchive.ui.upload

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.data.utils.FileUtils
import com.abhii.instaarchive.domain.model.FileType
import com.abhii.instaarchive.domain.model.UploadedFileRecord
import com.abhii.instaarchive.ui.MainViewModel
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.ConfirmDialog
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.navigation.Screen
import com.abhii.instaarchive.ui.theme.AccentGreen
import com.abhii.instaarchive.ui.theme.LocalAppSettings

@Composable
fun UploadScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = LocalAppSettings.current
    val itemSpacing = if (settings.compactMode) 8.dp else 14.dp
    val uploadedFiles by viewModel.uploadedFiles.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showClearConfirm by remember { mutableStateOf(false) }
    var fileToDeleteId by remember { mutableStateOf<String?>(null) }

    val jsonMimeTypes = arrayOf("application/json", "text/json", "application/*+json")

    // Launcher for Backup JSON
    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = FileUtils.getFileName(context, it) ?: "backup.json"
            viewModel.importFile(it, fileName, FileType.BACKUP_JSON)
        }
    }

    // Launcher for ID Mapping
    val mappingLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = FileUtils.getFileName(context, it) ?: "id_name_mapping.json"
            viewModel.importFile(it, fileName, FileType.ID_MAPPING)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(
            title = "Import Files",
            actions = {
                if (uploadedFiles.isNotEmpty()) {
                    TextButton(onClick = { showClearConfirm = true }) {
                        Text(
                            text = "Clear All",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(itemSpacing)
        ) {
            item {
                Text(
                    text = "Select your Instagram/Threads backup JSON and mapping files for offline analysis.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
            }

            // Backup JSON Picker Card
            item {
                ImportActionCard(
                    title = "Backup JSON",
                    subtitle = "Select mc_overrides.json or other backup JSON files",
                    icon = Icons.Outlined.FilePresent,
                    onClick = {
                        backupLauncher.launch(jsonMimeTypes)
                    }
                )
            }

            // ID Mapping Picker Card
            item {
                ImportActionCard(
                    title = "ID Mapping",
                    subtitle = "Upload your id_name_mapping.json file",
                    icon = Icons.Outlined.FormatListNumbered,
                    onClick = {
                        mappingLauncher.launch(jsonMimeTypes)
                    }
                )
            }

            if (uploadedFiles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(if (settings.compactMode) 4.dp else 10.dp))
                    SectionHeader(
                        title = "IMPORTED FILES (${uploadedFiles.size})",
                        modifier = Modifier.padding(horizontal = 0.dp)
                    )
                }

                items(uploadedFiles, key = { it.id }) { file ->
                    ImportedFileCard(
                        file = file,
                        onView = {
                            if (file.type == FileType.ID_MAPPING) {
                                onNavigate(Screen.MappingViewer.route)
                            } else {
                                onNavigate(Screen.JsonViewer.route)
                            }
                        },
                        onReplace = {
                            if (file.type == FileType.ID_MAPPING) {
                                mappingLauncher.launch(jsonMimeTypes)
                            } else {
                                backupLauncher.launch(jsonMimeTypes)
                            }
                        },
                        onDelete = {
                            if (settings.confirmBeforeDelete) {
                                fileToDeleteId = file.id
                            } else {
                                viewModel.deleteFile(file.id)
                            }
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (showClearConfirm) {
        ConfirmDialog(
            title = "Clear All Files?",
            message = "This will remove all imported backup and mapping files from local storage.",
            confirmText = "Clear All",
            onConfirm = {
                viewModel.clearAllFiles()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }

    fileToDeleteId?.let { id ->
        ConfirmDialog(
            title = "Remove File?",
            message = "Do you want to remove this file from Insta Archive?",
            confirmText = "Remove",
            onConfirm = {
                viewModel.deleteFile(id)
                fileToDeleteId = null
            },
            onDismiss = { fileToDeleteId = null }
        )
    }
}

@Composable
private fun ImportActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Select",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ImportedFileCard(
    file: UploadedFileRecord,
    onView: () -> Unit,
    onReplace: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (file.type == FileType.ID_MAPPING) Icons.Outlined.Map else Icons.Outlined.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${file.sizeFormatted} • ${file.entriesCount} ${if (file.type == FileType.ID_MAPPING) "mappings" else "flags"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = AccentGreen,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = file.status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AccentGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onView,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("View", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                TextButton(
                    onClick = onReplace,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Replace", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.width(6.dp))
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Remove", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun getFileName(context: android.content.Context, uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    result = it.getString(index)
                }
            }
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/') ?: -1
        if (cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result
}
