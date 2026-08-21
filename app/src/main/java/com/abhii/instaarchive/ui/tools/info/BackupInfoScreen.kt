package com.abhii.instaarchive.ui.tools.info

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abhii.instaarchive.data.parser.JsonToolkit
import com.abhii.instaarchive.data.utils.FileUtils
import com.abhii.instaarchive.domain.model.BackupStats
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.theme.LocalAppSettings
import com.abhii.instaarchive.ui.utils.HapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupInfoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf<String?>(null) }
    var stats by remember { mutableStateOf<BackupStats?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val fileNameLocal = FileUtils.getFileName(context, it)
                if (!FileUtils.isJsonFile(context, it, fileNameLocal)) {
                    android.widget.Toast.makeText(context, "Please select a JSON file.", android.widget.Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val text = FileUtils.readText(context, it)
                if (!FileUtils.isValidJson(text)) {
                    android.widget.Toast.makeText(context, "Invalid JSON file.", android.widget.Toast.LENGTH_SHORT).show()
                    return@launch
                }
                fileName = fileNameLocal
                stats = withContext(Dispatchers.IO) {
                    JsonToolkit.calculateStats(text)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(title = "Backup Info", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Inspect key metadata, configuration counts, parameter distributions, and memory footprints of any backup archive.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            item {
                Button(
                    onClick = {
                        HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                        filePicker.launch(FileUtils.JSON_MIME_TYPES)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(fileName ?: "Select Backup File")
                }
            }

            stats?.let { s ->
                item {
                    SectionHeader(title = "ARCHIVE METRICS", modifier = Modifier.padding(horizontal = 0.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoMetricRow("File Size", s.formattedSize)
                        InfoMetricRow("Raw Size", "${s.rawSizeBytes} bytes")
                        InfoMetricRow("Total Config Blocks", "${s.totalConfigs}")
                        InfoMetricRow("Total Parameters", "${s.totalParams}")
                    }
                }

                item {
                    SectionHeader(title = "DATA TYPE BREAKDOWN", modifier = Modifier.padding(horizontal = 0.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoMetricRow("Boolean Flags", "${s.booleanCount}")
                        InfoMetricRow("Numeric Values", "${s.numberCount}")
                        InfoMetricRow("String / Complex Values", "${s.stringCount}")
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun InfoMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
