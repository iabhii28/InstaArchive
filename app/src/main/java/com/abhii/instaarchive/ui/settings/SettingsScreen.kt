package com.abhii.instaarchive.ui.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.*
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
import com.abhii.instaarchive.domain.model.AnimationSpeed
import com.abhii.instaarchive.domain.model.ThemeMode
import com.abhii.instaarchive.ui.MainViewModel
import com.abhii.instaarchive.ui.components.*
import com.abhii.instaarchive.ui.navigation.Screen
import com.abhii.instaarchive.ui.theme.LocalAppSettings
import com.abhii.instaarchive.ui.utils.HapticHelper
import java.util.Locale

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings = LocalAppSettings.current

    var showClearFilesDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showAnimSpeedDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    var cacheSizeBytes by remember { mutableStateOf(viewModel.repository.getAppCacheSizeBytes()) }
    val formattedCacheSize = when {
        cacheSizeBytes < 1024 -> "$cacheSizeBytes B"
        cacheSizeBytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", cacheSizeBytes / 1024.0)
        else -> String.format(Locale.US, "%.2f MB", cacheSizeBytes / (1024.0 * 1024.0))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CommonTopBar(title = "Settings")

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // APPEARANCE
            item {
                SectionHeader(title = "APPEARANCE")
            }
            item {
                SettingsThemeRow(
                    currentTheme = settings.theme,
                    onThemeSelected = { viewModel.updateTheme(it) }
                )
            }

            // CUSTOMIZATION
            item {
                Spacer(modifier = Modifier.height(10.dp))
                SectionHeader(title = "CUSTOMIZATION")
            }
            item {
                SettingToggleRow(
                    icon = Icons.Outlined.Vibration,
                    title = "Haptic Feedback",
                    subtitle = "Vibrate on button taps and actions",
                    checked = settings.hapticFeedback,
                    onCheckedChange = { viewModel.updateHapticFeedback(it) }
                )
            }
            item {
                SettingToggleRow(
                    icon = Icons.Outlined.Animation,
                    title = "Animations",
                    subtitle = "Enable UI transitions and effects",
                    checked = settings.animationsEnabled,
                    onCheckedChange = { viewModel.updateAnimations(it) }
                )
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.Speed,
                    title = "Animation Speed",
                    subtitle = "Adjust transition durations",
                    value = settings.animationSpeed.name.lowercase().replaceFirstChar { it.uppercase() },
                    onClick = { showAnimSpeedDialog = true }
                )
            }
            item {
                SettingToggleRow(
                    icon = Icons.Outlined.ViewCompact,
                    title = "Compact Mode",
                    subtitle = "Reduce spacing and padding in lists",
                    checked = settings.compactMode,
                    onCheckedChange = { viewModel.updateCompactMode(it) }
                )
            }

            // FILES
            item {
                Spacer(modifier = Modifier.height(10.dp))
                SectionHeader(title = "FILES")
            }
            item {
                SettingToggleRow(
                    icon = Icons.Outlined.Save,
                    title = "Auto Save",
                    subtitle = "Automatically save modified files locally",
                    checked = settings.autoSave,
                    onCheckedChange = { viewModel.updateAutoSave(it) }
                )
            }
            item {
                SettingToggleRow(
                    icon = Icons.Outlined.WarningAmber,
                    title = "Confirm Before Delete",
                    subtitle = "Show warning dialog before removing files",
                    checked = settings.confirmBeforeDelete,
                    onCheckedChange = { viewModel.updateConfirmBeforeDelete(it) }
                )
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.DeleteSweep,
                    title = "Clear Imported Files",
                    subtitle = "Remove all cached backup and mapping files",
                    onClick = { showClearFilesDialog = true }
                )
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.CleaningServices,
                    title = "Clear Cache",
                    subtitle = "Free temporary storage",
                    value = formattedCacheSize,
                    onClick = { showClearCacheDialog = true }
                )
            }

            // BACKUP
            item {
                Spacer(modifier = Modifier.height(10.dp))
                SectionHeader(title = "BACKUP")
            }
            item {
                SettingToggleRow(
                    icon = Icons.Outlined.Backup,
                    title = "Automatic Backup",
                    subtitle = "Create automatic backups of files",
                    checked = settings.automaticBackup,
                    onCheckedChange = { viewModel.updateAutomaticBackup(it) }
                )
            }
            item {
                SettingToggleRow(
                    icon = Icons.Outlined.HistoryEdu,
                    title = "Backup Before Changes",
                    subtitle = "Create backup before cleaning or merging",
                    checked = settings.autoBackupBeforeChanges,
                    onCheckedChange = { viewModel.updateAutoBackupBeforeChanges(it) }
                )
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.Restore,
                    title = "Keep Backup History",
                    subtitle = "Maximum previous copies to retain",
                    value = "${settings.maxBackupHistory} backups",
                    onClick = { showHistoryDialog = true }
                )
            }

            // ABOUT
            item {
                Spacer(modifier = Modifier.height(10.dp))
                SectionHeader(title = "ABOUT")
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.Info,
                    title = "Insta Archive",
                    subtitle = "Version 1.0 • Developer: Abhii",
                    onClick = { onNavigate(Screen.About.route) }
                )
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.History,
                    title = "Changelog",
                    subtitle = "What's new in version 1.0",
                    onClick = { onNavigate(Screen.Changelog.route) }
                )
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.Send,
                    title = "Telegram Channel",
                    subtitle = "Official Telegram Channel",
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/abhiiarchieve"))
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
            item {
                SettingRowItem(
                    icon = Icons.Outlined.Code,
                    title = "GitHub Repository",
                    subtitle = "Official Github Repository",
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/iabhii28/InstaArchive"))
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Dialogs
    if (showClearFilesDialog) {
        ConfirmDialog(
            title = "Clear Imported Files?",
            message = "This will delete all imported backup files and ID mappings from local storage.",
            confirmText = "Clear",
            onConfirm = {
                viewModel.clearAllFiles()
                showClearFilesDialog = false
            },
            onDismiss = { showClearFilesDialog = false }
        )
    }

    if (showClearCacheDialog) {
        ConfirmDialog(
            title = "Clear Cache?",
            message = "This will delete temporary cache files ($formattedCacheSize).",
            confirmText = "Clear Cache",
            onConfirm = {
                viewModel.repository.clearAppCache()
                cacheSizeBytes = viewModel.repository.getAppCacheSizeBytes()
                Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
                showClearCacheDialog = false
            },
            onDismiss = { showClearCacheDialog = false }
        )
    }

    if (showAnimSpeedDialog) {
        AlertDialog(
            onDismissRequest = { showAnimSpeedDialog = false },
            title = { Text("Animation Speed") },
            text = {
                Column {
                    AnimationSpeed.values().forEach { speed ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                                    viewModel.updateAnimationSpeed(speed)
                                    showAnimSpeedDialog = false
                                }
                                .padding(vertical = if (settings.compactMode) 6.dp else 10.dp)
                        ) {
                            RadioButton(
                                selected = settings.animationSpeed == speed,
                                onClick = {
                                    HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                                    viewModel.updateAnimationSpeed(speed)
                                    showAnimSpeedDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(speed.name.lowercase().replaceFirstChar { it.uppercase() })
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAnimSpeedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Backup History Limit") },
            text = {
                Column {
                    listOf(5, 10, 25, 50).forEach { limit ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                                    viewModel.updateMaxBackupHistory(limit)
                                    showHistoryDialog = false
                                }
                                .padding(vertical = if (settings.compactMode) 6.dp else 10.dp)
                        ) {
                            RadioButton(
                                selected = settings.maxBackupHistory == limit,
                                onClick = {
                                    HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                                    viewModel.updateMaxBackupHistory(limit)
                                    showHistoryDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("$limit Backups")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsThemeRow(
    currentTheme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit
) {
    val settings = LocalAppSettings.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = if (settings.compactMode) 6.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ThemeOptionButton(
            title = "Black",
            subtitle = "AMOLED #000000",
            isSelected = currentTheme == ThemeMode.BLACK,
            onClick = {
                HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                onThemeSelected(ThemeMode.BLACK)
            },
            modifier = Modifier.weight(1f)
        )
        ThemeOptionButton(
            title = "White",
            subtitle = "Clean #FFFFFF",
            isSelected = currentTheme == ThemeMode.WHITE,
            onClick = {
                HapticHelper.triggerHaptic(haptic, settings.hapticFeedback)
                onThemeSelected(ThemeMode.WHITE)
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ThemeOptionButton(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bgColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun SettingsClickableRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(12.dp)
        )
    }
}
