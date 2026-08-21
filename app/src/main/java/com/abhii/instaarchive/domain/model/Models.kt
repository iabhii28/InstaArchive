package com.abhii.instaarchive.domain.model

enum class ThemeMode {
    BLACK,
    WHITE
}

enum class AnimationSpeed {
    SLOW,
    NORMAL,
    FAST
}

enum class FileType {
    BACKUP_JSON,
    ID_MAPPING,
    ZIP
}

data class AppSettings(
    val theme: ThemeMode = ThemeMode.BLACK,
    val hapticFeedback: Boolean = true,
    val animationsEnabled: Boolean = true,
    val animationSpeed: AnimationSpeed = AnimationSpeed.NORMAL,
    val compactMode: Boolean = false,
    val autoSave: Boolean = true,
    val confirmBeforeDelete: Boolean = true,
    val automaticBackup: Boolean = false,
    val autoBackupBeforeChanges: Boolean = true,
    val maxBackupHistory: Int = 10
)

data class ParameterMapping(
    val paramId: String,
    val name: String
)

data class MappingEntry(
    val stableId: String,
    val universe: String,
    val params: List<ParameterMapping>,
    val rawLine: String = ""
)

data class FlagOverride(
    val configId: String,
    val paramId: String,
    val value: Any,
    val valueType: String // "boolean", "number", "string", "json"
)

data class FlagItem(
    val stableId: String,
    val universe: String,
    val configId: String,
    val params: Map<String, Any> = emptyMap(),
    val paramTypes: Map<String, String> = emptyMap()
)

data class UploadedFileRecord(
    val id: String,
    val name: String,
    val type: FileType,
    val sizeBytes: Long,
    val sizeFormatted: String,
    val entriesCount: Int,
    val uploadedAt: Long,
    val status: String = "Imported successfully",
    val rawContent: String = ""
)

data class BackupValidationIssue(
    val type: IssueType,
    val title: String,
    val detail: String,
    val line: Int? = null,
    val configId: String? = null
) {
    enum class IssueType {
        ERROR,
        WARNING,
        INFO
    }
}

data class BackupValidationResult(
    val isValid: Boolean,
    val totalConfigs: Int,
    val totalParams: Int,
    val issues: List<BackupValidationIssue>,
    val autoFixAvailable: Boolean = false
)

data class BackupDiffItem(
    val configId: String,
    val paramId: String,
    val changeType: ChangeType,
    val oldValue: Any? = null,
    val newValue: Any? = null
) {
    enum class ChangeType {
        ADDED,
        REMOVED,
        CHANGED,
        UNCHANGED
    }
}

data class BackupComparisonResult(
    val file1Name: String,
    val file2Name: String,
    val addedCount: Int,
    val removedCount: Int,
    val changedCount: Int,
    val unchangedCount: Int,
    val diffs: List<BackupDiffItem>
)

data class BackupStats(
    val totalConfigs: Int,
    val totalParams: Int,
    val booleanCount: Int,
    val numberCount: Int,
    val stringCount: Int,
    val rawSizeBytes: Long,
    val formattedSize: String
)

data class BackupCleanResult(
    val originalSizeBytes: Long,
    val cleanedSizeBytes: Long,
    val emptyConfigsRemoved: Int,
    val duplicatesResolved: Int,
    val cleanedJson: String
)
