package com.abhii.instaarchive.ui.tools.comparemapping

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
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.data.parser.IdNameMappingParser
import com.abhii.instaarchive.data.utils.FileUtils
import com.abhii.instaarchive.domain.model.MappingEntry
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.theme.*
import com.abhii.instaarchive.ui.utils.HapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MappingDiff(
    val stableId: String,
    val universe: String,
    val diffType: String, // "ADDED", "REMOVED", "MODIFIED"
    val detail: String
)

@Composable
fun CompareMappingScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    var file1Name by remember { mutableStateOf<String?>(null) }
    var mapping1 by remember { mutableStateOf<List<MappingEntry>?>(null) }

    var file2Name by remember { mutableStateOf<String?>(null) }
    var mapping2 by remember { mutableStateOf<List<MappingEntry>?>(null) }

    var diffs by remember { mutableStateOf<List<MappingDiff>?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var isComparing by remember { mutableStateOf(false) }

    val file1Launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val fileName = FileUtils.getFileName(context, it)
                if (!fileName.equals("id_name_mapping.json", ignoreCase = true)) {
                    Toast.makeText(context, "Please select id_name_mapping.json.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                if (!FileUtils.isJsonFile(context, it, fileName)) {
                    Toast.makeText(context, "Please select a JSON file.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val text = FileUtils.readText(context, it)
                if (!FileUtils.isValidJson(text)) {
                    Toast.makeText(context, "Invalid JSON file.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                file1Name = fileName
                mapping1 = withContext(Dispatchers.IO) {
                    IdNameMappingParser.parseMapping(text)
                }
            }
        }
    }

    val file2Launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val fileName = FileUtils.getFileName(context, it)
                if (!fileName.equals("id_name_mapping.json", ignoreCase = true)) {
                    Toast.makeText(context, "Please select id_name_mapping.json.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                if (!FileUtils.isJsonFile(context, it, fileName)) {
                    Toast.makeText(context, "Please select a JSON file.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val text = FileUtils.readText(context, it)
                if (!FileUtils.isValidJson(text)) {
                    Toast.makeText(context, "Invalid JSON file.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                file2Name = fileName
                mapping2 = withContext(Dispatchers.IO) {
                    IdNameMappingParser.parseMapping(text)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(title = "Compare Mapping", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Compare two id_name_mapping files across versions to identify newly registered universes, altered stable IDs, and parameter updates.",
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
                            Text(file1Name ?: "Select Mapping A", fontSize = 12.sp, maxLines = 1)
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
                            Text(file2Name ?: "Select Mapping B", fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }

            if (mapping1 != null && mapping2 != null) {
                item {
                    Button(
                        onClick = {
                            isComparing = true
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    val map1 = mapping1!!.associateBy { it.stableId }
                                    val map2 = mapping2!!.associateBy { it.stableId }

                                    val diffList = mutableListOf<MappingDiff>()
                                    val allIds = (map1.keys + map2.keys).toSortedSet()

                                    for (id in allIds) {
                                        val e1 = map1[id]
                                        val e2 = map2[id]
                                        when {
                                            e1 == null && e2 != null -> {
                                                diffList.add(MappingDiff(id, e2.universe, "ADDED", "New universe with ${e2.params.size} parameters"))
                                            }
                                            e1 != null && e2 == null -> {
                                                diffList.add(MappingDiff(id, e1.universe, "REMOVED", "Removed universe ${e1.universe}"))
                                            }
                                            e1 != null && e2 != null -> {
                                                if (e1.universe != e2.universe) {
                                                    diffList.add(MappingDiff(id, "${e1.universe} → ${e2.universe}", "MODIFIED", "Universe name changed"))
                                                } else if (e1.params.size != e2.params.size) {
                                                    diffList.add(MappingDiff(id, e1.universe, "MODIFIED", "Params count: ${e1.params.size} → ${e2.params.size}"))
                                                }
                                            }
                                        }
                                    }
                                    diffList
                                }
                                diffs = result
                                isComparing = false
                                Toast.makeText(context, "Comparison complete (${result.size} differences)", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        enabled = !isComparing
                    ) {
                        Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isComparing) "Comparing..." else "Compare Mappings")
                    }
                }
            }

            diffs?.let { list ->
                val added = list.count { it.diffType == "ADDED" }
                val removed = list.count { it.diffType == "REMOVED" }
                val modified = list.count { it.diffType == "MODIFIED" }

                item {
                    SectionHeader(title = "SUMMARY", modifier = Modifier.padding(horizontal = 0.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("+$added", color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Added", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("-$removed", color = AccentRed, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Removed", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("~$modified", color = AccentAmber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Modified", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Filter differences...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                val filtered = list.filter { diff ->
                    diff.stableId.contains(searchQuery, ignoreCase = true) ||
                            diff.universe.contains(searchQuery, ignoreCase = true) ||
                            diff.detail.contains(searchQuery, ignoreCase = true)
                }

                items(filtered) { diff ->
                    val (badgeColor, badgeText) = when (diff.diffType) {
                        "ADDED" -> Pair(AccentGreen, "ADD")
                        "REMOVED" -> Pair(AccentRed, "DEL")
                        else -> Pair(AccentAmber, "MOD")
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
                                    Text(badgeText, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = diff.universe,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "#${diff.stableId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = diff.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
