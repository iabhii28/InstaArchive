package com.abhii.instaarchive.data

data class ParameterMapping(
    val paramId: String,
    val name: String
)

data class MappingEntry(
    val stableId: String,
    val universe: String,
    val params: List<ParameterMapping>
)

data class MappingEntryIndex(
    var universe: String,
    val params: MutableMap<String, String> = linkedMapOf()
)

data class MappingLookupIndex(
    val byId: Map<String, MappingEntryIndex>,
    val totalParams: Int
)

enum class DiffChangeType {
    ADDED,
    REMOVED,
    CHANGED,
    UNCHANGED
}

data class BackupDiffItem(
    val configId: String,
    val paramId: String,
    val configName: String? = null,
    val paramName: String? = null,
    val changeType: DiffChangeType,
    val oldValue: String? = null,
    val newValue: String? = null
)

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
    val rawSizeBytes: Int,
    val formattedSize: String
)

data class ImproveBackupResult(
    val improvedJson: String,
    val originalSizeBytes: Int,
    val improvedSizeBytes: Int,
    val totalConfigs: Int,
    val resolvedConfigs: Int,
    val totalParams: Int,
    val resolvedParams: Int
)

enum class MappingDiffType {
    ADDED,
    REMOVED,
    MODIFIED
}

data class MappingSubFlagDiff(
    val paramId: String,
    val diffType: MappingDiffType,
    val name: String? = null,
    val oldName: String? = null,
    val newName: String? = null
)

data class MappingDiffItem(
    val stableId: String,
    val universe: String,
    val oldUniverse: String? = null,
    val newUniverse: String? = null,
    val universeRenamed: Boolean = false,
    val diffType: MappingDiffType,
    val detail: String,
    val subFlags: List<MappingSubFlagDiff>,
    val addedSubCount: Int,
    val removedSubCount: Int,
    val modifiedSubCount: Int
)

data class RepoMappingAsset(
    val id: String,
    val name: String,
    val path: String,
    val size: Long,
    val downloadUrl: String,
    val htmlUrl: String? = null,
    val versionLabel: String
)

data class ActiveMappingState(
    val id: String,
    val name: String,
    val rawContent: String,
    val entriesCount: Int,
    val paramsCount: Int,
    val sizeBytes: Int,
    val source: String,
    val downloadedAt: Long
)

data class AppUpdateInfo(
    val version: String,
    val currentVersion: String,
    val hasNewUpdate: Boolean,
    val title: String? = null,
    val changelog: List<String> = emptyList(),
    val downloadUrl: String? = null,
    val forceUpdate: Boolean = false,
    val releaseDate: String? = null
)

data class ContributorItem(
    val name: String,
    val role: String? = null,
    val avatar: String? = null,
    val url: String? = null
)

data class ChangelogSection(
    val version: String,
    val items: List<String>
)

data class CreditConfigItem(
    val id: String,
    val title: String,
    val role: String? = null,
    val url: String
)

data class DeveloperConfig(
    val name: String = "Abhii",
    val handle: String = "@iabhii28",
    val avatar: String = "developer/abhii.jpg",
    val githubUrl: String = "https://github.com/iabhii28",
    val telegramHandle: String = "@abhiiarchieve",
    val telegramUrl: String = "https://t.me/abhiiarchieve",
    val sourceCodeUrl: String = "https://github.com/iabhii28/InstaArchive",
    val sourceCodeLabel: String = "github.com/iabhii28/InstaArchive",
    val donateUrl: String = "https://buymeacoffee.com/iabhii28"
)

data class AppResourceConfig(
    val appName: String = "Insta Archive",
    val developer: DeveloperConfig = DeveloperConfig(),
    val credits: List<CreditConfigItem> = listOf(
        CreditConfigItem("instafel", "Instafel", null, "https://github.com/mamiiblt/instafel"),
        CreditConfigItem("instaprime", "InstaPrime", null, "https://t.me/instaprimeofficial"),
        CreditConfigItem("instaair", "InstaAir", null, "https://t.me/instaairofficial"),
        CreditConfigItem("eclipse2", "Eclipse 2", null, "https://github.com/somilkhan/Eclipse-2")
    )
)

enum class FileKind {
    BACKUP_JSON,
    ID_MAPPING,
    ZIP
}
