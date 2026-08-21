package com.abhii.instaarchive.ui.tools.validator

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
import com.abhii.instaarchive.domain.model.BackupValidationIssue
import com.abhii.instaarchive.domain.model.BackupValidationResult
import com.abhii.instaarchive.domain.model.FileType
import com.abhii.instaarchive.ui.MainViewModel
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.theme.AccentAmber
import com.abhii.instaarchive.ui.theme.AccentGreen
import com.abhii.instaarchive.ui.theme.AccentRed
import com.abhii.instaarchive.ui.theme.LocalAppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupValidatorScreen(
    viewModel: MainViewModel? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf<String?>(null) }
    var rawJson by remember { mutableStateOf<String?>(null) }
    var validationResult by remember { mutableStateOf<BackupValidationResult?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var loadingMessage by remember { mutableStateOf("") }

    val exportFixedFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            rawJson?.let { fixedContent ->
                scope.launch {
                    val success = FileUtils.writeText(context, it, fixedContent)
                    if (success) {
                        Toast.makeText(context, "Repaired JSON exported", Toast.LENGTH_SHORT).show()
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
                loadingMessage = "Validating JSON..."
                validationResult = withContext(Dispatchers.IO) {
                    JsonToolkit.validateBackup(text)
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
        CommonTopBar(title = "Backup Validator", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Analyze backup JSON files for syntax errors, missing value objects, empty configurations, and non-standard structures.",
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
                    Text(fileName ?: "Select Backup JSON File")
                }
            }

            validationResult?.let { result ->
                item {
                    val statusColor = if (result.isValid) AccentGreen else AccentRed
                    val statusIcon = if (result.isValid) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline
                    val statusText = if (result.isValid) "Structure Valid" else "Issues Detected"

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(statusText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = statusColor)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("${result.totalConfigs} Configs • ${result.totalParams} Parameters • ${result.issues.size} findings", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (result.autoFixAvailable && !result.isValid) {
                    item {
                        Button(
                            onClick = {
                                rawJson?.let { raw ->
                                    scope.launch {
                                        isLoading = true
                                        loadingMessage = "Repairing JSON..."
                                        val (repaired, fixes) = withContext(Dispatchers.IO) {
                                            JsonToolkit.autoRepairJson(raw)
                                        }
                                        rawJson = repaired
                                        val newValidation = JsonToolkit.validateBackup(repaired)
                                        validationResult = newValidation
                                        Toast.makeText(context, "Auto-repaired: ${fixes.joinToString(", ")}", Toast.LENGTH_SHORT).show()
                                        
                                        if (settings.autoSave && viewModel != null) {
                                            viewModel.importRawContent(repaired, "repaired_${fileName ?: "mc_overrides.json"}", FileType.BACKUP_JSON)
                                        }
                                        isLoading = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentGreen,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Auto-Fix & Format JSON")
                        }
                    }
                }

                if (result.isValid && rawJson != null) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    FileUtils.copyToClipboard(context, "Validated JSON", rawJson!!)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Validated", fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    exportFixedFileLauncher.launch("repaired_${fileName ?: "mc_overrides.json"}")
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

                if (result.issues.isNotEmpty()) {
                    item {
                        SectionHeader(title = "FINDINGS (${result.issues.size})", modifier = Modifier.padding(horizontal = 0.dp))
                    }

                    items(result.issues) { issue ->
                        IssueItemRow(issue)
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

@Composable
private fun IssueItemRow(issue: BackupValidationIssue) {
    val (badgeColor, badgeText) = when (issue.type) {
        BackupValidationIssue.IssueType.ERROR -> Pair(AccentRed, "ERROR")
        BackupValidationIssue.IssueType.WARNING -> Pair(AccentAmber, "WARN")
        BackupValidationIssue.IssueType.INFO -> Pair(AccentGreen, "INFO")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeColor.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = badgeText, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = issue.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = issue.detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
            issue.configId?.let { cfg ->
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Config ID: $cfg",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }
    }
}
