package com.abhii.instaarchive.ui.tools.merge

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.data.parser.JsonToolkit
import com.abhii.instaarchive.data.utils.FileUtils
import com.abhii.instaarchive.domain.model.FileType
import com.abhii.instaarchive.ui.MainViewModel
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.theme.LocalAppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SelectedFileItem(
    val name: String,
    val content: String
)

@Composable
fun MergeBackupScreen(
    viewModel: MainViewModel? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    var selectedFiles by remember { mutableStateOf(listOf<SelectedFileItem>()) }
    var mergeStrategy by remember { mutableStateOf("overwrite") } // "overwrite", "keep_first"
    var mergedResult by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var loadingMessage by remember { mutableStateOf("") }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            mergedResult?.let { content ->
                scope.launch {
                    val success = FileUtils.writeText(context, it, content)
                    if (success) {
                        Toast.makeText(context, "File exported successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isLoading = true
                loadingMessage = "Reading files..."
                val newFiles = mutableListOf<SelectedFileItem>()
                var rejectedCount = 0
                var invalidCount = 0
                for (uri in uris) {
                    val fileName = FileUtils.getFileName(context, uri)
                    if (!FileUtils.isJsonFile(context, uri, fileName)) {
                        rejectedCount++
                        continue
                    }
                    val text = FileUtils.readText(context, uri)
                    if (!FileUtils.isValidJson(text)) {
                        invalidCount++
                        continue
                    }
                    newFiles.add(SelectedFileItem(fileName, text))
                }

                if (rejectedCount > 0) {
                    Toast.makeText(context, "Please select a JSON file.", Toast.LENGTH_SHORT).show()
                } else if (invalidCount > 0) {
                    Toast.makeText(context, "Invalid JSON file.", Toast.LENGTH_SHORT).show()
                }

                if (newFiles.isNotEmpty()) {
                    selectedFiles = (selectedFiles + newFiles).distinctBy { it.name }
                }
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(title = "Merge Backup", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Select two or more backup JSON files to merge all overrides into a single unified archive.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            item {
                Button(
                    onClick = { filePicker.launch(FileUtils.JSON_MIME_TYPES) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(imageVector = Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Backup Files (${selectedFiles.size} selected)")
                }
            }

            if (selectedFiles.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "SELECTED FILES",
                        modifier = Modifier.padding(horizontal = 0.dp)
                    )
                }

                items(selectedFiles) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = file.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { selectedFiles = selectedFiles.filter { it.name != file.name } },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Remove",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Merge Strategy:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = mergeStrategy == "overwrite",
                            onClick = { mergeStrategy = "overwrite" },
                            label = { Text("Overwrite (Latest Wins)") }
                        )
                        FilterChip(
                            selected = mergeStrategy == "keep_first",
                            onClick = { mergeStrategy = "keep_first" },
                            label = { Text("Keep Existing") }
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                loadingMessage = "Merging backups..."
                                val result = withContext(Dispatchers.IO) {
                                    JsonToolkit.mergeBackups(selectedFiles.map { it.content }, mergeStrategy)
                                }
                                mergedResult = result
                                Toast.makeText(context, "Merged successfully", Toast.LENGTH_SHORT).show()
                                
                                if (settings.autoSave && viewModel != null) {
                                    loadingMessage = "Auto-saving result..."
                                    viewModel.importRawContent(result, "merged_mc_overrides.json", FileType.BACKUP_JSON)
                                }
                                isLoading = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        enabled = selectedFiles.size >= 2 && !isLoading
                    ) {
                        Icon(imageVector = Icons.Outlined.MergeType, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isLoading) "Merging..." else "Merge ${selectedFiles.size} Backups")
                    }
                }
            }

            mergedResult?.let { resultJson ->
                val stats = JsonToolkit.calculateStats(resultJson)
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    SectionHeader(
                        title = "MERGED OUTPUT",
                        modifier = Modifier.padding(horizontal = 0.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "Merged Archive Created",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${stats.totalConfigs} Configs • ${stats.totalParams} Parameters • ${stats.formattedSize}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        FileUtils.copyToClipboard(context, "Merged Backup", resultJson)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy JSON", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        exportFileLauncher.launch("merged_mc_overrides.json")
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(imageVector = Icons.Outlined.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export File", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = loadingMessage,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
