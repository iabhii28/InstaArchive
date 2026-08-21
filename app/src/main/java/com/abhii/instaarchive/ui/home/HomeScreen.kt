package com.abhii.instaarchive.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.components.ToolRowItem
import com.abhii.instaarchive.ui.navigation.Screen
import com.abhii.instaarchive.ui.theme.LocalAppSettings

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = LocalAppSettings.current
    val sectionSpacing = if (settings.compactMode) 4.dp else 10.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Insta Archive",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Developer toolkit for Instagram & Threads archives",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section: BACKUP
        item {
            SectionHeader(title = "BACKUP")
        }
        item {
            ToolRowItem(
                title = "Merge Backup",
                description = "Combine multiple backup files into one",
                icon = Icons.Outlined.MergeType,
                onClick = { onNavigate(Screen.MergeBackup.route) }
            )
        }
        item {
            ToolRowItem(
                title = "Compare Backup",
                description = "Compare differences between two backups",
                icon = Icons.Outlined.CompareArrows,
                onClick = { onNavigate(Screen.CompareBackup.route) }
            )
        }
        item {
            ToolRowItem(
                title = "Backup Validator",
                description = "Check backup file for errors and warnings",
                icon = Icons.Outlined.Verified,
                onClick = { onNavigate(Screen.BackupValidator.route) }
            )
        }
        item {
            ToolRowItem(
                title = "Backup Cleaner",
                description = "Remove unnecessary data and optimize",
                icon = Icons.Outlined.CleaningServices,
                onClick = { onNavigate(Screen.BackupCleaner.route) }
            )
        }
        item {
            ToolRowItem(
                title = "Backup Info",
                description = "View detailed statistics about a backup",
                icon = Icons.Outlined.Info,
                onClick = { onNavigate(Screen.BackupInfo.route) }
            )
        }

        // Section: JSON & MAPPING
        item {
            Spacer(modifier = Modifier.height(sectionSpacing))
            SectionHeader(title = "JSON & MAPPING")
        }
        item {
            ToolRowItem(
                title = "Mapping Viewer",
                description = "Search and explore ID to name mappings",
                icon = Icons.Outlined.Map,
                onClick = { onNavigate(Screen.MappingViewer.route) }
            )
        }
        item {
            ToolRowItem(
                title = "JSON Viewer",
                description = "Format and explore JSON files",
                icon = Icons.Outlined.Code,
                onClick = { onNavigate(Screen.JsonViewer.route) }
            )
        }
        item {
            ToolRowItem(
                title = "JSON Formatter",
                description = "Beautify, validate, or minify JSON",
                icon = Icons.Outlined.FormatAlignLeft,
                onClick = { onNavigate(Screen.JsonFormatter.route) }
            )
        }
        item {
            ToolRowItem(
                title = "JSON Creator",
                description = "Create new backup JSON visually",
                icon = Icons.Outlined.AddCircleOutline,
                onClick = { onNavigate(Screen.JsonCreator.route) }
            )
        }

        // Section: MAPPING
        item {
            Spacer(modifier = Modifier.height(sectionSpacing))
            SectionHeader(title = "MAPPING")
        }
        item {
            ToolRowItem(
                title = "Compare Mapping",
                description = "Find changes between two mapping versions",
                icon = Icons.Outlined.Difference,
                onClick = { onNavigate(Screen.CompareMapping.route) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
