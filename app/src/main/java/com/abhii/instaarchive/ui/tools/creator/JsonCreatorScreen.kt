package com.abhii.instaarchive.ui.tools.creator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.data.parser.McOverridesParser
import com.abhii.instaarchive.data.utils.FileUtils
import com.abhii.instaarchive.ui.components.CommonTopBar
import com.abhii.instaarchive.ui.components.SectionHeader

data class CreatorParam(
    var paramId: String = "",
    var valueType: String = "Boolean", // Boolean, Number, String
    var booleanVal: Boolean = true,
    var stringVal: String = ""
)

@Composable
fun JsonCreatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var configId by remember { mutableStateOf("") }
    var paramsList by remember { mutableStateOf(listOf(CreatorParam())) }
    var generatedJson by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(title = "JSON Creator", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Visually construct MetaConfig overrides without worrying about syntax errors or missing quotes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            item {
                OutlinedTextField(
                    value = configId,
                    onValueChange = { configId = it },
                    label = { Text("Config / Universe ID") },
                    placeholder = { Text("e.g. ig_android_direct_reels_share") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(title = "PARAMETERS", modifier = Modifier.padding(horizontal = 0.dp))
                    TextButton(onClick = { paramsList = paramsList + CreatorParam() }) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Param", fontSize = 12.sp)
                    }
                }
            }

            itemsIndexed(paramsList) { index, param ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Param #${index + 1}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            if (paramsList.size > 1) {
                                IconButton(
                                    onClick = {
                                        paramsList = paramsList.filterIndexed { i, _ -> i != index }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = param.paramId,
                            onValueChange = { newId ->
                                paramsList = paramsList.toMutableList().also {
                                    it[index] = it[index].copy(paramId = newId)
                                }
                            },
                            label = { Text("Param ID or Index") },
                            placeholder = { Text("e.g. 0, 1, or is_enabled") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Boolean", "Number", "String").forEach { type ->
                                FilterChip(
                                    selected = param.valueType == type,
                                    onClick = {
                                        paramsList = paramsList.toMutableList().also {
                                            it[index] = it[index].copy(valueType = type)
                                        }
                                    },
                                    label = { Text(type, fontSize = 11.sp) }
                                )
                            }
                        }

                        if (param.valueType == "Boolean") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Value: ${param.booleanVal}", fontSize = 13.sp)
                                Spacer(modifier = Modifier.weight(1f))
                                Switch(
                                    checked = param.booleanVal,
                                    onCheckedChange = { newVal ->
                                        paramsList = paramsList.toMutableList().also {
                                            it[index] = it[index].copy(booleanVal = newVal)
                                        }
                                    }
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = param.stringVal,
                                onValueChange = { newVal ->
                                    paramsList = paramsList.toMutableList().also {
                                        it[index] = it[index].copy(stringVal = newVal)
                                    }
                                },
                                label = { Text("Value") },
                                placeholder = { Text(if (param.valueType == "Number") "e.g. 100" else "e.g. text_value") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (configId.isBlank()) {
                            Toast.makeText(context, "Please specify a Config ID", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val paramsMap = mutableMapOf<String, Any>()
                        for (p in paramsList) {
                            val pId = p.paramId.ifBlank { "0" }
                            when (p.valueType) {
                                "Boolean" -> paramsMap[pId] = p.booleanVal
                                "Number" -> paramsMap[pId] = p.stringVal.toDoubleOrNull() ?: 0
                                else -> paramsMap[pId] = p.stringVal
                            }
                        }
                        val fullMap = mapOf(configId to paramsMap)
                        generatedJson = McOverridesParser.toJsonString(fullMap, pretty = true)
                        Toast.makeText(context, "JSON generated", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Generate JSON")
                }
            }

            generatedJson?.let { json ->
                item {
                    SectionHeader(title = "GENERATED OUTPUT", modifier = Modifier.padding(horizontal = 0.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(json, fontSize = 12.sp, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    FileUtils.copyToClipboard(context, "Created JSON", json)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Copy JSON")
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
}
