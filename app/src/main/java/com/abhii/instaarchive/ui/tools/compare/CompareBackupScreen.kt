package com.abhii.instaarchive.ui.tools.compare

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
import com.abhii.instaarchive.domain.model.BackupComparisonResult
import com.abhii.instaarchive.domain.model.BackupDiffItem
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.theme.*
import com.abhii.instaarchive.ui.utils.HapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CompareBackupScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    var file1Name by remember { mutableStateOf<String?>(null) }
    var file1Json by remember { mutableStateOf<String?>(null) }

    var file2Name by remember { mutableStateOf<String?>(null) }
    var file2Json by remember { mutableStateOf<String?>(null) }

    var comparisonResult by remember { mutableStateOf<BackupComparisonResult?>(null) }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var loadingMessage by remember { mutableStateOf("") }

    val file1Launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val fileName = FileUtils.getFileName(context, it)
                if (!FileUtils.isJsonFile(context, it, fileName)) {
                    Toast.makeText(context, "Please select a JSON file.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                isLoading = true
                loadingMessage = "Reading file A..."
                val text = FileUtils.readText(context, it)
                if (!FileUtils.isValidJson(text)) {
                    Toast.makeText(context, "Invalid JSON file.", Toast.LENGTH_SHORT).show()
                    isLoading = false
                    return@launch
                }
                file1Name = fileName
                file1Json = text
                comparisonResult = null
                isLoading = false
            }
        }
    }

    val file2Launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val fileName = FileUtils.getFileName(context, it)
                if (!FileUtils.isJsonFile(context, it, fileName)) {
                    Toast.makeText(context, "Please select a JSON file.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                isLoading = true
                loadingMessage = "Reading file B..."
                val text = FileUtils.readText(context, it)
                if (!FileUtils.isValidJson(text)) {
                    Toast.makeText(context, "Invalid JSON file.", Toast.LENGTH_SHORT).show()
                    isLoading = false
                    return@launch
                }
                file2Name = fileName
                file2Json = text
                comparisonResult = null
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(title = "Compare Backup", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Select two backup JSON files (e.g. Previous vs Latest release) to identify added, removed, and modified parameter values.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                            file1Launcher.launch(FileUtils.JSON_MIME_TYPES)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(file1Name ?: "Select File A (Old)", fontSize = 12.sp, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = {
                            HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                            file2Launcher.launch(FileUtils.JSON_MIME_TYPES)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(file2Name ?: "Select File B (New)", fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }

            if (file1Json != null && file2Json != null) {
                item {
                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                loadingMessage = "Comparing backups..."
                                val result = withContext(Dispatchers.IO) {
                                    JsonToolkit.compareBackups(
                                        file1Name ?: "File A",
                                        file1Json!!,
                                        file2Name ?: "File B",
                                        file2Json!!
                                    )
                                }
                                comparisonResult = result
                                isLoading = false
                                Toast.makeText(context, "Comparison complete (${result.diffs.size} items analyzed)", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isLoading) "Comparing..." else "Compare Backups")
                    }
                }
            }

            comparisonResult?.let { res ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(title = "COMPARISON SUMMARY", modifier = Modifier.padding(horizontal = 0.dp))
                        TextButton(
                            onClick = {
                                val summary = buildString {
                                    appendLine("Comparison: ${file1Name} vs ${file2Name}")
                                    appendLine("Added: +${res.addedCount}")
                                    appendLine("Removed: -${res.removedCount}")
                                    appendLine("Changed: ~${res.changedCount}")
                                    appendLine("Unchanged: ${res.unchangedCount}")
                                    appendLine("--- Detailed Changes ---")
                                    res.diffs.filter { it.changeType != BackupDiffItem.ChangeType.UNCHANGED }.forEach { d ->
                                        appendLine("[${d.changeType}] ${d.configId}:${d.paramId} -> ${d.newValue ?: d.oldValue}")
                                    }
                                }
                                FileUtils.copyToClipboard(context, "Comparison Summary", summary)
                            }
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Diff", fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBadge("Added", "+${res.addedCount}", AccentGreen, Modifier.weight(1f))
                        StatBadge("Removed", "-${res.removedCount}", AccentRed, Modifier.weight(1f))
                        StatBadge("Changed", "~${res.changedCount}", AccentAmber, Modifier.weight(1f))
                        StatBadge("Unchanged", "${res.unchangedCount}", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search by config or param ID...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ALL", "ADDED", "REMOVED", "CHANGED", "UNCHANGED").forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                val filtered = res.diffs.filter { diff ->
                    val matchesSearch = diff.configId.contains(searchQuery, ignoreCase = true) ||
                            diff.paramId.contains(searchQuery, ignoreCase = true)
                    val matchesFilter = when (selectedFilter) {
                        "ADDED" -> diff.changeType == BackupDiffItem.ChangeType.ADDED
                        "REMOVED" -> diff.changeType == BackupDiffItem.ChangeType.REMOVED
                        "CHANGED" -> diff.changeType == BackupDiffItem.ChangeType.CHANGED
                        "UNCHANGED" -> diff.changeType == BackupDiffItem.ChangeType.UNCHANGED
                        else -> true
                    }
                    matchesSearch && matchesFilter
                }

                items(filtered) { diff ->
                    DiffItemRow(diff)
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
private fun StatBadge(
    label: String,
    count: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = count, fontWeight = FontWeight.Bold, color = color, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DiffItemRow(diff: BackupDiffItem) {
    val settings = LocalAppSettings.current
    val padding = if (settings.compactMode) 8.dp else 12.dp

    val (badgeColor, badgeText) = when (diff.changeType) {
        BackupDiffItem.ChangeType.ADDED -> Pair(AccentGreen, "ADD")
        BackupDiffItem.ChangeType.REMOVED -> Pair(AccentRed, "DEL")
        BackupDiffItem.ChangeType.CHANGED -> Pair(AccentAmber, "MOD")
        BackupDiffItem.ChangeType.UNCHANGED -> Pair(MaterialTheme.colorScheme.onSurfaceVariant, "SAME")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(padding)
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
                    text = "${diff.configId} : ${diff.paramId}",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            if (diff.changeType == BackupDiffItem.ChangeType.CHANGED) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${diff.oldValue} → ${diff.newValue}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AccentAmber,
                    fontSize = 12.sp
                )
            } else if (diff.changeType == BackupDiffItem.ChangeType.ADDED) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Value: ${diff.newValue}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AccentGreen,
                    fontSize = 12.sp
                )
            } else if (diff.changeType == BackupDiffItem.ChangeType.REMOVED) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Previous Value: ${diff.oldValue}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AccentRed,
                    fontSize = 12.sp
                )
            }
        }
    }
}
