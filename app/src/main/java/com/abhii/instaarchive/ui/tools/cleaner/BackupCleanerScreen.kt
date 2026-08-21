package com.abhii.instaarchive.ui.tools.cleaner

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.abhii.instaarchive.domain.model.BackupCleanResult
import com.abhii.instaarchive.domain.model.FileType
import com.abhii.instaarchive.ui.MainViewModel
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.theme.AccentGreen
import com.abhii.instaarchive.ui.theme.LocalAppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupCleanerScreen(
    viewModel: MainViewModel? = null, // Added viewModel
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf<String?>(null) }
    var rawJson by remember { mutableStateOf<String?>(null) }
    var cleanResult by remember { mutableStateOf<BackupCleanResult?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var loadingMessage by remember { mutableStateOf("") }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            cleanResult?.let { result ->
                scope.launch {
                    val success = FileUtils.writeText(context, it, result.cleanedJson)
                    if (success) {
                        Toast.makeText(context, "Cleaned backup exported", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val fileNameLocal = FileUtils.getFileName(context, it)
                if (!FileUtils.isJsonFile(context, it, fileNameLocal)) {
                    Toast.makeText(context, "Please select a JSON file.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                isLoading = true
                loadingMessage = "Reading file..."
                val text = FileUtils.readText(context, it)
                if (!FileUtils.isValidJson(text)) {
                    Toast.makeText(context, "Invalid JSON file.", Toast.LENGTH_SHORT).show()
                    isLoading = false
                    return@launch
                }
                fileName = fileNameLocal
                rawJson = text
                cleanResult = null
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(title = "Backup Cleaner", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Optimize and sanitize backup files by removing empty configuration blocks and standardizing formatting.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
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
                    Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(fileName ?: "Select Backup to Clean")
                }
            }

            if (rawJson != null && cleanResult == null) {
                item {
                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                loadingMessage = "Cleaning backup..."
                                val result = withContext(Dispatchers.IO) {
                                    JsonToolkit.cleanBackup(rawJson!!)
                                }
                                cleanResult = result
                                Toast.makeText(context, "Cleaned successfully", Toast.LENGTH_SHORT).show()
                                
                                if (settings.autoSave && viewModel != null) {
                                    loadingMessage = "Auto-saving result..."
                                    val cleanedFileName = "cleaned_${fileName ?: "mc_overrides.json"}"
                                    viewModel.importRawContent(result.cleanedJson, cleanedFileName, FileType.BACKUP_JSON)
                                }
                                isLoading = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyze & Clean Backup")
                    }
                }
            }

            cleanResult?.let { res ->
                val bytesSaved = (res.originalSizeBytes - res.cleanedSizeBytes).coerceAtLeast(0)
                val percentSaved = if (res.originalSizeBytes > 0) {
                    (bytesSaved.toDouble() / res.originalSizeBytes * 100).toInt()
                } else 0

                item {
                    SectionHeader(title = "CLEANING RESULTS", modifier = Modifier.padding(horizontal = 0.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CleaningServices, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Optimization Complete", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("• Empty Config Blocks Removed: ${res.emptyConfigsRemoved}", fontSize = 13.sp)
                            Text("• Original Size: ${res.originalSizeBytes} bytes", fontSize = 13.sp)
                            Text("• Optimized Size: ${res.cleanedSizeBytes} bytes", fontSize = 13.sp)
                            Text("• Space Saved: $bytesSaved bytes ($percentSaved%)", fontSize = 13.sp, color = AccentGreen, fontWeight = FontWeight.SemiBold)

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        FileUtils.copyToClipboard(context, "Cleaned Backup", res.cleanedJson)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy JSON", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        exportFileLauncher.launch("cleaned_${fileName ?: "mc_overrides.json"}")
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(Icons.Outlined.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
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
