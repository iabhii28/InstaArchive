package com.abhii.instaarchive.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class NavTranslations(
    val home: String = "Home",
    val convert: String = "Convert",
    val settings: String = "Settings"
)

data class RoutesTranslations(
    val merge: String = "Merge Backup",
    val compare: String = "Compare Backup",
    val improveSize: String = "Improve Backup Size",
    val flagAnalyser: String = "Flag Analyser",
    val jsonCreator: String = "JSON Creator",
    val compareMapping: String = "Compare Mapping",
    val jsonToZip: String = "JSON to ZIP",
    val zipToJson: String = "ZIP to JSON",
    val ibackupToJson: String = "iBackup to JSON",
    val jsonToIbackup: String = "JSON to iBackup",
    val eclipseConvert: String = "Eclipse 2 Converter",
    val jsonToAir: String = "JSON to AIR",
    val airToJson: String = "AIR to JSON",
    val credits: String = "Credits",
    val contributors: String = "Contributors",
    val about: String = "About",
    val developer: String = "Developer"
)

data class CommonTranslations(
    val back: String = "Back",
    val close: String = "Close",
    val cancel: String = "Cancel",
    val confirm: String = "Confirm",
    val done: String = "Done",
    val clear: String = "Clear",
    val dismiss: String = "Dismiss",
    val remove: String = "Remove",
    val copy: String = "Copy",
    val copyJson: String = "Copy JSON",
    val copyOutput: String = "Copy Output",
    val copyDiff: String = "Copy Diff",
    val save: String = "Save",
    val saveJson: String = "Save .json",
    val outputFileName: String = "Output File Name",
    val enterFileName: String = "Enter file name",
    val preview: String = "Preview",
    val showMore: String = "Show more",
    val showMorePreview: String = "Show more preview",
    val showLessPreview: String = "Show less preview",
    val moreCharsHint: String = "more chars — Copy or Save for full output",
    val remaining: String = "remaining",
    val expandAll: String = "Expand All",
    val collapseAll: String = "Collapse All",
    val all: String = "All",
    val added: String = "Added",
    val removed: String = "Removed",
    val changed: String = "Changed",
    val modified: String = "Modified",
    val unchanged: String = "Unchanged",
    val same: String = "Same",
    val changes: String = "Changes",
    val flags: String = "Flags",
    val subFlags: String = "Sub-flags",
    val configs: String = "Configs",
    val params: String = "Params",
    val size: String = "Size",
    val fileSingular: String = "file",
    val filePlural: String = "files",
    val flagSingular: String = "flag",
    val flagPlural: String = "flags",
    val subFlagSingular: String = "sub-flag",
    val subFlagPlural: String = "sub-flags",
    val paramLabel: String = "Param",
    val configLabel: String = "Config",
    val invalidJsonFile: String = "is not a valid JSON file.",
    val readFileFailed: String = "Could not read selected file.",
    val saveFileFailed: String = "Failed to save file",
    val cacheCleared: String = "Cache cleared",
    val copiedToClipboard: String = "Copied to clipboard",
    val convertAnother: String = "Convert another file",
    val readyToDownload: String = "Your file is ready. Save it to your device."
)

data class SettingsTranslations(
    val title: String = "Settings",
    val appearance: String = "Appearance",
    val behaviour: String = "Behaviour",
    val notification: String = "Notification",
    val updates: String = "OTA Updates",
    val about: String = "About",
    val theme: String = "Theme",
    val themeSystem: String = "System",
    val themeDark: String = "Dark (AMOLED)",
    val themeLight: String = "Light",
    val language: String = "Language",
    val safetyStorage: String = "Safety & Storage",
    val confirmBeforeDelete: String = "Confirm Before Delete",
    val confirmBeforeDeleteSub: String = "Show confirmation dialog before clearing data",
    val clearCache: String = "Clear Cache",
    val clearCacheSub: String = "Clear downloaded resources and temporary data",
    val clearCacheTitle: String = "Clear Cache?",
    val clearCacheMessage: String = "This will remove downloaded resources and temporary data",
    val clearCacheConfirm: String = "Clear Cache",
    val inAppAlerts: String = "In-App Alerts",
    val enableNotifications: String = "Enable Notifications",
    val enableNotificationsSub: String = "Show snackbar alerts for activity",
    val toolAlerts: String = "Tool Completion Alerts",
    val toolAlertsSub: String = "Notify when tool actions finish",
    val checkForUpdates: String = "Check for Updates",
    val checking: String = "Checking...",
    val viewVersion: String = "View",
    val preferences: String = "Preferences",
    val autoCheckLaunch: String = "Auto-Check on Launch",
    val autoCheckLaunchSub: String = "Automatically check for OTA updates when opening the app",
    val updateCheckFailed: String = "Unable to check for updates right now.",
    val updateAvailable: String = "Update available",
    val updateMandatory: String = "Mandatory",
    val latestVersion: String = "You're on the latest version",
    val whatsNew: String = "What's New",
    val whatsNewEmpty: String = "No release notes available."
)

data class AboutTranslations(
    val developer: String = "Developer",
    val leadDeveloperBio: String = "Lead developer of instaArchieve.",
    val developerProfile: String = "Developer Profile",
    val developerProfileSub: String = "View profile & social links",
    val credits: String = "Credits",
    val creditsSub: String = "Instafel, InstaPrime, InstaAir & Eclipse 2",
    val contributors: String = "Contributors",
    val contributorsSub: String = "People who help build Insta Archive",
    val donateUs: String = "Donate Us",
    val donateUsSub: String = "Support development on Buy Me a Coffee",
    val telegramChannel: String = "Telegram Channel",
    val sourceCode: String = "Source Code",
    val donateBody: String = "Insta Archive is free and offline-first. If the app saves you time, you can support development through Buy Me a Coffee.",
    val close: String = "Close",
    val support: String = "Support"
)

data class CreditsTranslations(
    val intro: String = "Special thanks to the projects that made these backup formats possible.",
    val instafelRole: String = "iBackup format",
    val instaprimeRole: String = "ZIP backup format",
    val instaairRole: String = "AIR backup format",
    val eclipse2Role: String = "Eclipse 2 backup format"
)

data class ContributorsTranslations(
    val emptyText: String = "Contributors who help improve Insta Archive will be listed here soon."
)

data class DeveloperTranslations(
    val socialMedia: String = "Social Media",
    val githubSub: String = "Source code & releases",
    val telegramSub: String = "Official Telegram channel & updates"
)

data class FlagAnalyserTranslations(
    val intro: String = "Upload a .json or .ibackup file to resolve flag names and sort them into categories like Meta AI, Feed, and Store.",
    val selectFile: String = "Select Backup File (.json / .ibackup)",
    val selectSub: String = "Supports .json and .ibackup files",
    val flags: String = "Flags",
    val mapped: String = "Mapped",
    val categories: String = "Categories",
    val searchPlaceholder: String = "Search flag name, universe, ID, or value...",
    val all: String = "All",
    val noMatches: String = "No matching flags found.",
    val analyseAnother: String = "Analyse another file",
    val showMore: String = "Show more",
    val remaining: String = "remaining",
    val flagSingular: String = "flag",
    val flagPlural: String = "flags",
    val copiedFlag: String = "Copied flag",
    val copiedCategory: String = "Copied",
    val stillLoading: String = "Resources are still loading. Please try again.",
    val analysing: String = "Analysing flags & resolving sub-flags...",
    val analysedToast: String = "Analysed",
    val failed: String = "Failed to analyse backup file.",
    val copyCategory: String = "Copy category",
    val copyFlag: String = "Copy flag"
)

data class MergeToolTranslations(
    val intro: String = "Combine multiple JSON backup files into one merged output. Choose how duplicate keys should be handled.",
    val addFiles: String = "Add Backup Files (.json)",
    val selectHint: String = "Select 2 or more JSON files",
    val selectedSuffix: String = "selected",
    val selectedFiles: String = "Selected Files",
    val conflictStrategy: String = "Conflict Strategy",
    val overwriteDuplicates: String = "Overwrite duplicates",
    val keepFirstValue: String = "Keep first value",
    val merging: String = "Merging...",
    val mergeAction: String = "Merge Backups",
    val mergedToast: String = "Merged backup files",
    val mergedFailed: String = "Failed to merge backups.",
    val savedToast: String = "Merged backup saved",
    val copiedToast: String = "Merged JSON copied",
    val addedToast: String = "Added",
    val previewTitle: String = "Merged Output Preview",
    val saveTitle: String = "Save Merged Backup"
)

data class CompareToolTranslations(
    val intro: String = "Compare two JSON backup files to see added, removed, and modified flags automatically.",
    val baseTitle: String = "Base Backup (Older / File 1)",
    val targetTitle: String = "Target Backup (Newer / File 2)",
    val selectSub: String = "Select a .json backup file",
    val comparing: String = "Comparing...",
    val compareAction: String = "Compare Backups",
    val searchPlaceholder: String = "Search config ID, flag name, or value...",
    val completeToast: String = "Comparison complete",
    val diffCopiedToast: String = "Diff copied to clipboard",
    val noMatches: String = "No matching differences found.",
    val failed: String = "Failed to compare backup files."
)

data class ImproveSizeToolTranslations(
    val intro: String = "Enrich a backup JSON with human-readable config and parameter names automatically.",
    val selectTitle: String = "Select Backup File (.json)",
    val selectSub: String = "Choose a valid .json backup file",
    val formattedOutput: String = "Formatted Output",
    val formattedOutputSub: String = "Pretty-print JSON with 2-space indentation",
    val processing: String = "Processing...",
    val improveAction: String = "Improve Backup",
    val originalSize: String = "Original Size",
    val newSize: String = "New Size",
    val configsResolved: String = "Configs Resolved",
    val paramsResolved: String = "Params Resolved",
    val successToast: String = "Backup enriched successfully",
    val savedToast: String = "Improved backup saved",
    val copiedToast: String = "Copied improved JSON",
    val failed: String = "Failed to enrich backup.",
    val saveTitle: String = "Save Improved Backup"
)

data class JsonCreatorToolTranslations(
    val intro: String = "Paste, edit, or load raw JSON text. Format and automatically repair common syntax mistakes before saving.",
    val paste: String = "Paste",
    val loadFile: String = "Load File",
    val validBadge: String = "VALID JSON",
    val needsRepairBadge: String = "NEEDS REPAIR",
    val convertFormat: String = "Convert & Format",
    val formattingNotes: String = "Formatting Notes",
    val saveTitle: String = "Save JSON File",
    val savedToast: String = "JSON file saved",
    val saveFailedToast: String = "Failed to save JSON file",
    val loadedToast: String = "Loaded",
    val pastedToast: String = "Pasted from clipboard",
    val clipboardEmpty: String = "Clipboard is empty",
    val formattedToast: String = "JSON formatted & verified",
    val repairFailed: String = "Could not fully repair JSON syntax. Please check brackets and quotes.",
    val copiedToast: String = "Copied JSON to clipboard"
)

data class CompareMappingToolTranslations(
    val intro: String = "Compare two definition files to inspect Added, Removed, and Modified flags along with nested sub-flags.",
    val olderTitle: String = "Older File (File 1)",
    val newerTitle: String = "Newer File (File 2)",
    val selectSub: String = "Select a .json or .txt file",
    val comparing: String = "Comparing...",
    val compareAction: String = "Compare Files",
    val searchPlaceholder: String = "Search flag ID, name, or sub-flag...",
    val looksLikeBackup: String = "looks like a backup file, not a comparison file.",
    val noValidEntries: String = "One or both files contain no valid entries.",
    val foundToastPrefix: String = "Found",
    val foundToastSuffix: String = "changed flags",
    val diffCopiedToast: String = "Diff copied to clipboard",
    val noDifferences: String = "No differences found between these files.",
    val noMatches: String = "No matching flags found.",
    val noSubChanges: String = "No sub-flag changes.",
    val failed: String = "Failed to compare files."
)

data class JsonToZipToolTranslations(
    val intro: String = "Encrypt and package backup overrides and flag definitions into an InstaPrime-compatible .zip backup.",
    val selectBackupTitle: String = "Select Backup JSON",
    val selectBackupSub: String = "Choose a valid .json backup file",
    val selectDefsTitle: String = "Select Definitions File",
    val selectDefsSub: String = "Choose a file or use quick options below",
    val useLatest: String = "Use latest",
    val useEmpty: String = "Use empty {}",
    val loadedAuto: String = "Loaded automatically",
    val emptyLabel: String = "Empty {}",
    val packing: String = "Encrypting & Packing...",
    val createAction: String = "Create ZIP Backup",
    val readyTitle: String = "ZIP Archive Ready",
    val readySub: String = "Encrypted with AES-256-CBC and verified InstaPrime file hash comment.",
    val outputSize: String = "Output Size",
    val entries: String = "Entries",
    val saveAgain: String = "Save Again",
    val saveTitle: String = "Create Encrypted ZIP",
    val savedToast: String = "ZIP archive saved",
    val saveFailedToast: String = "Failed to save ZIP",
    val packFailed: String = "Failed to create encrypted ZIP."
)

data class ZipToJsonToolTranslations(
    val intro: String = "Open an InstaPrime encrypted .zip backup to decrypt and export its JSON files.",
    val selectTitle: String = "Select Encrypted ZIP (.zip)",
    val selectSub: String = "Choose an InstaPrime backup archive",
    val decrypting: String = "Decrypting ZIP entries...",
    val verifiedTitle: String = "InstaPrime Signature Verified",
    val customCommentTitle: String = "Custom Archive Comment",
    val noCommentTitle: String = "No Signature Comment Found",
    val noCommentSub: String = "Entries were unpacked without a verified InstaPrime file hash comment.",
    val decryptedBadge: String = "DECRYPTED",
    val extractedToast: String = "Extracted",
    val savedToast: String = "Extracted file saved",
    val unpackFailed: String = "Failed to unpack ZIP archive.",
    val copiedToast: String = "Copied",
    val saveTitle: String = "Save Extracted JSON"
)

data class IBackupToJsonToolTranslations(
    val intro: String = "Convert an Instafel .ibackup file (manifest JSON or XML plist) into a clean, editable .json backup.",
    val selectTitle: String = "Select .ibackup File",
    val selectSub: String = "Supports JSON manifest v1 and XML plist",
    val convertedTitle: String = "Converted Successfully",
    val detectedLabel: String = "Detected format",
    val sourceLabel: String = "Source",
    val formatLabel: String = "Format",
    val previewTitle: String = "Converted JSON Preview",
    val saveTitle: String = "Save Converted JSON",
    val savedToast: String = "JSON file saved",
    val copiedToast: String = "JSON copied to clipboard",
    val convertedToast: String = "Converted to JSON",
    val readFailed: String = "Failed to read .ibackup file."
)

data class JsonToIBackupToolTranslations(
    val intro: String = "Package a JSON backup into an Instafel manifest v1 .ibackup file with required metadata and an optional changelog.",
    val selectTitle: String = "Select Backup JSON (.json)",
    val selectSub: String = "Choose a JSON file containing backup flags",
    val rawSize: String = "Raw Size",
    val backupNameLabel: String = "Backup Name *",
    val backupNamePlaceholder: String = "e.g. Clean Dark Setup",
    val authorNameLabel: String = "Author Name *",
    val authorNamePlaceholder: String = "e.g. Abhii",
    val versionLabel: String = "Version *",
    val versionPlaceholder: String = "e.g. v1.0",
    val versionHelper: String = "Automatically prefixed with \"v\" on blur.",
    val changelogLabel: String = "Changelog (Optional)",
    val changelogPlaceholder: String = "Describe what changed in this backup...",
    val autoGenerate: String = "Auto-generate",
    val changelogToast: String = "Changelog generated",
    val creating: String = "Creating .ibackup...",
    val createAction: String = "Create .ibackup",
    val requiredError: String = "Backup name, author name, and version are required to create an .ibackup file.",
    val createdToast: String = "Created",
    val readyTitle: String = "Instafel .ibackup Ready",
    val byWord: String = "by",
    val previewTitle: String = "Manifest v1 Preview",
    val createAnother: String = "Create another .ibackup",
    val saveTitle: String = "Save .ibackup File",
    val saveAction: String = "Save .ibackup",
    val savedToast: String = ".ibackup file saved",
    val saveFailedToast: String = "Failed to save .ibackup file",
    val copiedToast: String = "Copied .ibackup content",
    val readFailed: String = "Failed to read JSON file."
)

data class Eclipse2ToolTranslations(
    val intro: String = "Convert .json or .ibackup files into strict Eclipse 2-compatible JSON within {chars} chars, {tokens} tokens, and depth {depth}.",
    val selectTitle: String = "Select File (.json / .ibackup)",
    val selectSub: String = "Auto-detects MetaConfig overrides or Settings backup",
    val modeMcOverrides: String = "MetaConfig Overrides",
    val modeSettings: String = "Settings Backup",
    val converting: String = "Converting...",
    val compatibleTitle: String = "Eclipse 2 Compatible",
    val warningsTitle: String = "Converted with Warnings",
    val detectedPrefix: String = "Detected",
    val trimmedNote: String = "Auto-trimmed {count} config(s) to fit limits",
    val repairedNote: String = "Repaired JSON syntax",
    val chars: String = "Chars",
    val tokens: String = "Tokens",
    val depth: String = "Depth",
    val settingsLabel: String = "Settings",
    val issuesFixedTitle: String = "Issues fixed from original file",
    val previewTitle: String = "Eclipse 2 Output Preview",
    val saveTitle: String = "Save Eclipse 2 File",
    val savedToast: String = "Eclipse 2 file saved",
    val convertedToast: String = "Converted for Eclipse 2",
    val copiedToast: String = "Copied Eclipse 2 JSON",
    val readFailed: String = "Failed to read file."
)

data class JsonToAirToolTranslations(
    val intro: String = "Convert a JSON backup file into an InstaAir/AGInsta-compatible AIR1 .air file. Wrapped overrides are unwrapped automatically.",
    val selectTitle: String = "Select Backup JSON (.json)",
    val selectSub: String = "Choose a valid .json backup object file",
    val readyTitle: String = "AIR Backup Ready",
    val unwrappedNote: String = "Unwrapped overrides object",
    val formatLabel: String = "Format",
    val saveAction: String = "Save .air",
    val saveTitle: String = "Save AIR File",
    val convertedToast: String = "Converted to AIR",
    val savedToast: String = ".air file saved",
    val readFailed: String = "Failed to read JSON file."
)

data class AirToJsonToolTranslations(
    val intro: String = "Decode an InstaAir/AGInsta AIR1 .air backup file back into a clean, editable .json file.",
    val selectTitle: String = "Select .air File",
    val selectSub: String = "Supports AIR1 Base64 backup files",
    val convertedTitle: String = "Converted Successfully",
    val detectedLabel: String = "Detected format",
    val formatLabel: String = "Format",
    val saveTitle: String = "Save Converted JSON",
    val convertedToast: String = "Converted to JSON",
    val savedToast: String = "JSON file saved",
    val readFailed: String = "Failed to read .air file."
)

data class ResourcesTranslations(
    val downloading: String = "Downloading resources...",
    val preparing: String = "Preparing the latest data for this tool. This only takes a moment.",
    val failedTitle: String = "Couldn't download resources",
    val retry: String = "Retry",
    val noFilesFound: String = "No resource files found in the repository.",
    val downloadFailed: String = "Unable to download resources right now. Please try again."
)

data class UpdatePopupTranslations(
    val released: String = "Released",
    val newerAvailable: String = "A newer version of Insta Archive is available.",
    val later: String = "Later",
    val download: String = "Download",
    val ok: String = "OK"
)

data class TranslationDict(
    val nav: NavTranslations = NavTranslations(),
    val routes: RoutesTranslations = RoutesTranslations(),
    val common: CommonTranslations = CommonTranslations(),
    val settings: SettingsTranslations = SettingsTranslations(),
    val about: AboutTranslations = AboutTranslations(),
    val credits: CreditsTranslations = CreditsTranslations(),
    val contributors: ContributorsTranslations = ContributorsTranslations(),
    val developer: DeveloperTranslations = DeveloperTranslations(),
    val flagAnalyser: FlagAnalyserTranslations = FlagAnalyserTranslations(),
    val mergeTool: MergeToolTranslations = MergeToolTranslations(),
    val compareTool: CompareToolTranslations = CompareToolTranslations(),
    val improveSizeTool: ImproveSizeToolTranslations = ImproveSizeToolTranslations(),
    val jsonCreatorTool: JsonCreatorToolTranslations = JsonCreatorToolTranslations(),
    val compareMappingTool: CompareMappingToolTranslations = CompareMappingToolTranslations(),
    val jsonToZipTool: JsonToZipToolTranslations = JsonToZipToolTranslations(),
    val zipToJsonTool: ZipToJsonToolTranslations = ZipToJsonToolTranslations(),
    val ibackupToJsonTool: IBackupToJsonToolTranslations = IBackupToJsonToolTranslations(),
    val jsonToIbackupTool: JsonToIBackupToolTranslations = JsonToIBackupToolTranslations(),
    val eclipse2Tool: Eclipse2ToolTranslations = Eclipse2ToolTranslations(),
    val jsonToAirTool: JsonToAirToolTranslations = JsonToAirToolTranslations(),
    val airToJsonTool: AirToJsonToolTranslations = AirToJsonToolTranslations(),
    val resources: ResourcesTranslations = ResourcesTranslations(),
    val updatePopup: UpdatePopupTranslations = UpdatePopupTranslations()
)

object Translations {
    private val cache = mutableMapOf<AppLanguage, TranslationDict>()

    fun fallback(): TranslationDict = TranslationDict()

    suspend fun load(context: Context, language: AppLanguage): TranslationDict =
        withContext(Dispatchers.IO) {
            cache[language]?.let { return@withContext it }
            val english = readPack(context, AppLanguage.EN, TranslationDict())
            val resolved = if (language == AppLanguage.EN) {
                english
            } else {
                readPack(context, language, english)
            }
            synchronized(cache) {
                cache[language] = resolved
            }
            resolved
        }

    private fun readPack(
        context: Context,
        language: AppLanguage,
        base: TranslationDict
    ): TranslationDict {
        return try {
            val raw = context.assets
                .open("resources/languages/${language.code}.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(raw)
            parseDict(root, base)
        } catch (_: Exception) {
            base
        }
    }

    private fun JSONObject?.str(key: String, fallback: String): String {
        if (this == null || !has(key) || isNull(key)) return fallback
        val v = optString(key)
        return v.ifEmpty { fallback }
    }

    private fun parseDict(root: JSONObject, base: TranslationDict): TranslationDict {
        val nav = root.optJSONObject("nav")
        val routes = root.optJSONObject("routes")
        val common = root.optJSONObject("common")
        val settings = root.optJSONObject("settings")
        val about = root.optJSONObject("about")
        val credits = root.optJSONObject("credits")
        val contributors = root.optJSONObject("contributors")
        val developer = root.optJSONObject("developer")
        val flag = root.optJSONObject("flagAnalyser")
        val merge = root.optJSONObject("mergeTool")
        val compare = root.optJSONObject("compareTool")
        val improve = root.optJSONObject("improveSizeTool")
        val creator = root.optJSONObject("jsonCreatorTool")
        val cmpMap = root.optJSONObject("compareMappingTool")
        val j2z = root.optJSONObject("jsonToZipTool")
        val z2j = root.optJSONObject("zipToJsonTool")
        val ib2j = root.optJSONObject("ibackupToJsonTool")
        val j2ib = root.optJSONObject("jsonToIbackupTool")
        val e2 = root.optJSONObject("eclipse2Tool")
        val j2a = root.optJSONObject("jsonToAirTool")
        val a2j = root.optJSONObject("airToJsonTool")
        val res = root.optJSONObject("resources")
        val upd = root.optJSONObject("updatePopup")

        return TranslationDict(
            nav = NavTranslations(
                home = nav.str("home", base.nav.home),
                convert = nav.str("convert", base.nav.convert),
                settings = nav.str("settings", base.nav.settings)
            ),
            routes = RoutesTranslations(
                merge = routes.str("merge", base.routes.merge),
                compare = routes.str("compare", base.routes.compare),
                improveSize = routes.str("improveSize", base.routes.improveSize),
                flagAnalyser = routes.str("flagAnalyser", base.routes.flagAnalyser),
                jsonCreator = routes.str("jsonCreator", base.routes.jsonCreator),
                compareMapping = routes.str("compareMapping", base.routes.compareMapping),
                jsonToZip = routes.str("jsonToZip", base.routes.jsonToZip),
                zipToJson = routes.str("zipToJson", base.routes.zipToJson),
                ibackupToJson = routes.str("ibackupToJson", base.routes.ibackupToJson),
                jsonToIbackup = routes.str("jsonToIbackup", base.routes.jsonToIbackup),
                eclipseConvert = routes.str("eclipseConvert", base.routes.eclipseConvert),
                jsonToAir = routes.str("jsonToAir", base.routes.jsonToAir),
                airToJson = routes.str("airToJson", base.routes.airToJson),
                credits = routes.str("credits", base.routes.credits),
                contributors = routes.str("contributors", base.routes.contributors),
                about = routes.str("about", base.routes.about),
                developer = routes.str("developer", base.routes.developer)
            ),
            common = CommonTranslations(
                back = common.str("back", base.common.back),
                close = common.str("close", base.common.close),
                cancel = common.str("cancel", base.common.cancel),
                confirm = common.str("confirm", base.common.confirm),
                done = common.str("done", base.common.done),
                clear = common.str("clear", base.common.clear),
                dismiss = common.str("dismiss", base.common.dismiss),
                remove = common.str("remove", base.common.remove),
                copy = common.str("copy", base.common.copy),
                copyJson = common.str("copyJson", base.common.copyJson),
                copyOutput = common.str("copyOutput", base.common.copyOutput),
                copyDiff = common.str("copyDiff", base.common.copyDiff),
                save = common.str("save", base.common.save),
                saveJson = common.str("saveJson", base.common.saveJson),
                outputFileName = common.str("outputFileName", base.common.outputFileName),
                enterFileName = common.str("enterFileName", base.common.enterFileName),
                preview = common.str("preview", base.common.preview),
                showMore = common.str("showMore", base.common.showMore),
                showMorePreview = common.str("showMorePreview", base.common.showMorePreview),
                showLessPreview = common.str("showLessPreview", base.common.showLessPreview),
                moreCharsHint = common.str("moreCharsHint", base.common.moreCharsHint),
                remaining = common.str("remaining", base.common.remaining),
                expandAll = common.str("expandAll", base.common.expandAll),
                collapseAll = common.str("collapseAll", base.common.collapseAll),
                all = common.str("all", base.common.all),
                added = common.str("added", base.common.added),
                removed = common.str("removed", base.common.removed),
                changed = common.str("changed", base.common.changed),
                modified = common.str("modified", base.common.modified),
                unchanged = common.str("unchanged", base.common.unchanged),
                same = common.str("same", base.common.same),
                changes = common.str("changes", base.common.changes),
                flags = common.str("flags", base.common.flags),
                subFlags = common.str("subFlags", base.common.subFlags),
                configs = common.str("configs", base.common.configs),
                params = common.str("params", base.common.params),
                size = common.str("size", base.common.size),
                fileSingular = common.str("fileSingular", base.common.fileSingular),
                filePlural = common.str("filePlural", base.common.filePlural),
                flagSingular = common.str("flagSingular", base.common.flagSingular),
                flagPlural = common.str("flagPlural", base.common.flagPlural),
                subFlagSingular = common.str("subFlagSingular", base.common.subFlagSingular),
                subFlagPlural = common.str("subFlagPlural", base.common.subFlagPlural),
                paramLabel = common.str("paramLabel", base.common.paramLabel),
                configLabel = common.str("configLabel", base.common.configLabel),
                invalidJsonFile = common.str("invalidJsonFile", base.common.invalidJsonFile),
                readFileFailed = common.str("readFileFailed", base.common.readFileFailed),
                saveFileFailed = common.str("saveFileFailed", base.common.saveFileFailed),
                cacheCleared = common.str("cacheCleared", base.common.cacheCleared),
                copiedToClipboard = common.str("copiedToClipboard", base.common.copiedToClipboard),
                convertAnother = common.str("convertAnother", base.common.convertAnother),
                readyToDownload = common.str("readyToDownload", base.common.readyToDownload)
            ),
            settings = SettingsTranslations(
                title = settings.str("title", base.settings.title),
                appearance = settings.str("appearance", base.settings.appearance),
                behaviour = settings.str("behaviour", base.settings.behaviour),
                notification = settings.str("notification", base.settings.notification),
                updates = settings.str("updates", base.settings.updates),
                about = settings.str("about", base.settings.about),
                theme = settings.str("theme", base.settings.theme),
                themeSystem = settings.str("themeSystem", base.settings.themeSystem),
                themeDark = settings.str("themeDark", base.settings.themeDark),
                themeLight = settings.str("themeLight", base.settings.themeLight),
                language = settings.str("language", base.settings.language),
                safetyStorage = settings.str("safetyStorage", base.settings.safetyStorage),
                confirmBeforeDelete = settings.str("confirmBeforeDelete", base.settings.confirmBeforeDelete),
                confirmBeforeDeleteSub = settings.str("confirmBeforeDeleteSub", base.settings.confirmBeforeDeleteSub),
                clearCache = settings.str("clearCache", base.settings.clearCache),
                clearCacheSub = settings.str("clearCacheSub", base.settings.clearCacheSub),
                clearCacheTitle = settings.str("clearCacheTitle", base.settings.clearCacheTitle),
                clearCacheMessage = settings.str("clearCacheMessage", base.settings.clearCacheMessage),
                clearCacheConfirm = settings.str("clearCacheConfirm", base.settings.clearCacheConfirm),
                inAppAlerts = settings.str("inAppAlerts", base.settings.inAppAlerts),
                enableNotifications = settings.str("enableNotifications", base.settings.enableNotifications),
                enableNotificationsSub = settings.str("enableNotificationsSub", base.settings.enableNotificationsSub),
                toolAlerts = settings.str("toolAlerts", base.settings.toolAlerts),
                toolAlertsSub = settings.str("toolAlertsSub", base.settings.toolAlertsSub),
                checkForUpdates = settings.str("checkForUpdates", base.settings.checkForUpdates),
                checking = settings.str("checking", base.settings.checking),
                viewVersion = settings.str("viewVersion", base.settings.viewVersion),
                preferences = settings.str("preferences", base.settings.preferences),
                autoCheckLaunch = settings.str("autoCheckLaunch", base.settings.autoCheckLaunch),
                autoCheckLaunchSub = settings.str("autoCheckLaunchSub", base.settings.autoCheckLaunchSub),
                updateCheckFailed = settings.str("updateCheckFailed", base.settings.updateCheckFailed),
                updateAvailable = settings.str("updateAvailable", base.settings.updateAvailable),
                updateMandatory = settings.str("updateMandatory", base.settings.updateMandatory),
                latestVersion = settings.str("latestVersion", base.settings.latestVersion),
                whatsNew = settings.str("whatsNew", base.settings.whatsNew),
                whatsNewEmpty = settings.str("whatsNewEmpty", base.settings.whatsNewEmpty)
            ),
            about = AboutTranslations(
                developer = about.str("developer", base.about.developer),
                leadDeveloperBio = about.str("leadDeveloperBio", base.about.leadDeveloperBio),
                developerProfile = about.str("developerProfile", base.about.developerProfile),
                developerProfileSub = about.str("developerProfileSub", base.about.developerProfileSub),
                credits = about.str("credits", base.about.credits),
                creditsSub = about.str("creditsSub", base.about.creditsSub),
                contributors = about.str("contributors", base.about.contributors),
                contributorsSub = about.str("contributorsSub", base.about.contributorsSub),
                donateUs = about.str("donateUs", base.about.donateUs),
                donateUsSub = about.str("donateUsSub", base.about.donateUsSub),
                telegramChannel = about.str("telegramChannel", base.about.telegramChannel),
                sourceCode = about.str("sourceCode", base.about.sourceCode),
                donateBody = about.str("donateBody", base.about.donateBody),
                close = about.str("close", base.about.close),
                support = about.str("support", base.about.support)
            ),
            credits = CreditsTranslations(
                intro = credits.str("intro", base.credits.intro),
                instafelRole = credits.str("instafelRole", base.credits.instafelRole),
                instaprimeRole = credits.str("instaprimeRole", base.credits.instaprimeRole),
                instaairRole = credits.str("instaairRole", base.credits.instaairRole),
                eclipse2Role = credits.str("eclipse2Role", base.credits.eclipse2Role)
            ),
            contributors = ContributorsTranslations(
                emptyText = contributors.str("emptyText", base.contributors.emptyText)
            ),
            developer = DeveloperTranslations(
                socialMedia = developer.str("socialMedia", base.developer.socialMedia),
                githubSub = developer.str("githubSub", base.developer.githubSub),
                telegramSub = developer.str("telegramSub", base.developer.telegramSub)
            ),
            flagAnalyser = FlagAnalyserTranslations(
                intro = flag.str("intro", base.flagAnalyser.intro),
                selectFile = flag.str("selectFile", base.flagAnalyser.selectFile),
                selectSub = flag.str("selectSub", base.flagAnalyser.selectSub),
                flags = flag.str("flags", base.flagAnalyser.flags),
                mapped = flag.str("mapped", base.flagAnalyser.mapped),
                categories = flag.str("categories", base.flagAnalyser.categories),
                searchPlaceholder = flag.str("searchPlaceholder", base.flagAnalyser.searchPlaceholder),
                all = flag.str("all", base.flagAnalyser.all),
                noMatches = flag.str("noMatches", base.flagAnalyser.noMatches),
                analyseAnother = flag.str("analyseAnother", base.flagAnalyser.analyseAnother),
                showMore = flag.str("showMore", base.flagAnalyser.showMore),
                remaining = flag.str("remaining", base.flagAnalyser.remaining),
                flagSingular = flag.str("flagSingular", base.flagAnalyser.flagSingular),
                flagPlural = flag.str("flagPlural", base.flagAnalyser.flagPlural),
                copiedFlag = flag.str("copiedFlag", base.flagAnalyser.copiedFlag),
                copiedCategory = flag.str("copiedCategory", base.flagAnalyser.copiedCategory),
                stillLoading = flag.str("stillLoading", base.flagAnalyser.stillLoading),
                analysing = flag.str("analysing", base.flagAnalyser.analysing),
                analysedToast = flag.str("analysedToast", base.flagAnalyser.analysedToast),
                failed = flag.str("failed", base.flagAnalyser.failed),
                copyCategory = flag.str("copyCategory", base.flagAnalyser.copyCategory),
                copyFlag = flag.str("copyFlag", base.flagAnalyser.copyFlag)
            ),
            mergeTool = MergeToolTranslations(
                intro = merge.str("intro", base.mergeTool.intro),
                addFiles = merge.str("addFiles", base.mergeTool.addFiles),
                selectHint = merge.str("selectHint", base.mergeTool.selectHint),
                selectedSuffix = merge.str("selectedSuffix", base.mergeTool.selectedSuffix),
                selectedFiles = merge.str("selectedFiles", base.mergeTool.selectedFiles),
                conflictStrategy = merge.str("conflictStrategy", base.mergeTool.conflictStrategy),
                overwriteDuplicates = merge.str("overwriteDuplicates", base.mergeTool.overwriteDuplicates),
                keepFirstValue = merge.str("keepFirstValue", base.mergeTool.keepFirstValue),
                merging = merge.str("merging", base.mergeTool.merging),
                mergeAction = merge.str("mergeAction", base.mergeTool.mergeAction),
                mergedToast = merge.str("mergedToast", base.mergeTool.mergedToast),
                mergedFailed = merge.str("mergedFailed", base.mergeTool.mergedFailed),
                savedToast = merge.str("savedToast", base.mergeTool.savedToast),
                copiedToast = merge.str("copiedToast", base.mergeTool.copiedToast),
                addedToast = merge.str("addedToast", base.mergeTool.addedToast),
                previewTitle = merge.str("previewTitle", base.mergeTool.previewTitle),
                saveTitle = merge.str("saveTitle", base.mergeTool.saveTitle)
            ),
            compareTool = CompareToolTranslations(
                intro = compare.str("intro", base.compareTool.intro),
                baseTitle = compare.str("baseTitle", base.compareTool.baseTitle),
                targetTitle = compare.str("targetTitle", base.compareTool.targetTitle),
                selectSub = compare.str("selectSub", base.compareTool.selectSub),
                comparing = compare.str("comparing", base.compareTool.comparing),
                compareAction = compare.str("compareAction", base.compareTool.compareAction),
                searchPlaceholder = compare.str("searchPlaceholder", base.compareTool.searchPlaceholder),
                completeToast = compare.str("completeToast", base.compareTool.completeToast),
                diffCopiedToast = compare.str("diffCopiedToast", base.compareTool.diffCopiedToast),
                noMatches = compare.str("noMatches", base.compareTool.noMatches),
                failed = compare.str("failed", base.compareTool.failed)
            ),
            improveSizeTool = ImproveSizeToolTranslations(
                intro = improve.str("intro", base.improveSizeTool.intro),
                selectTitle = improve.str("selectTitle", base.improveSizeTool.selectTitle),
                selectSub = improve.str("selectSub", base.improveSizeTool.selectSub),
                formattedOutput = improve.str("formattedOutput", base.improveSizeTool.formattedOutput),
                formattedOutputSub = improve.str("formattedOutputSub", base.improveSizeTool.formattedOutputSub),
                processing = improve.str("processing", base.improveSizeTool.processing),
                improveAction = improve.str("improveAction", base.improveSizeTool.improveAction),
                originalSize = improve.str("originalSize", base.improveSizeTool.originalSize),
                newSize = improve.str("newSize", base.improveSizeTool.newSize),
                configsResolved = improve.str("configsResolved", base.improveSizeTool.configsResolved),
                paramsResolved = improve.str("paramsResolved", base.improveSizeTool.paramsResolved),
                successToast = improve.str("successToast", base.improveSizeTool.successToast),
                savedToast = improve.str("savedToast", base.improveSizeTool.savedToast),
                copiedToast = improve.str("copiedToast", base.improveSizeTool.copiedToast),
                failed = improve.str("failed", base.improveSizeTool.failed),
                saveTitle = improve.str("saveTitle", base.improveSizeTool.saveTitle)
            ),
            jsonCreatorTool = JsonCreatorToolTranslations(
                intro = creator.str("intro", base.jsonCreatorTool.intro),
                paste = creator.str("paste", base.jsonCreatorTool.paste),
                loadFile = creator.str("loadFile", base.jsonCreatorTool.loadFile),
                validBadge = creator.str("validBadge", base.jsonCreatorTool.validBadge),
                needsRepairBadge = creator.str("needsRepairBadge", base.jsonCreatorTool.needsRepairBadge),
                convertFormat = creator.str("convertFormat", base.jsonCreatorTool.convertFormat),
                formattingNotes = creator.str("formattingNotes", base.jsonCreatorTool.formattingNotes),
                saveTitle = creator.str("saveTitle", base.jsonCreatorTool.saveTitle),
                savedToast = creator.str("savedToast", base.jsonCreatorTool.savedToast),
                saveFailedToast = creator.str("saveFailedToast", base.jsonCreatorTool.saveFailedToast),
                loadedToast = creator.str("loadedToast", base.jsonCreatorTool.loadedToast),
                pastedToast = creator.str("pastedToast", base.jsonCreatorTool.pastedToast),
                clipboardEmpty = creator.str("clipboardEmpty", base.jsonCreatorTool.clipboardEmpty),
                formattedToast = creator.str("formattedToast", base.jsonCreatorTool.formattedToast),
                repairFailed = creator.str("repairFailed", base.jsonCreatorTool.repairFailed),
                copiedToast = creator.str("copiedToast", base.jsonCreatorTool.copiedToast)
            ),
            compareMappingTool = CompareMappingToolTranslations(
                intro = cmpMap.str("intro", base.compareMappingTool.intro),
                olderTitle = cmpMap.str("olderTitle", base.compareMappingTool.olderTitle),
                newerTitle = cmpMap.str("newerTitle", base.compareMappingTool.newerTitle),
                selectSub = cmpMap.str("selectSub", base.compareMappingTool.selectSub),
                comparing = cmpMap.str("comparing", base.compareMappingTool.comparing),
                compareAction = cmpMap.str("compareAction", base.compareMappingTool.compareAction),
                searchPlaceholder = cmpMap.str("searchPlaceholder", base.compareMappingTool.searchPlaceholder),
                looksLikeBackup = cmpMap.str("looksLikeBackup", base.compareMappingTool.looksLikeBackup),
                noValidEntries = cmpMap.str("noValidEntries", base.compareMappingTool.noValidEntries),
                foundToastPrefix = cmpMap.str("foundToastPrefix", base.compareMappingTool.foundToastPrefix),
                foundToastSuffix = cmpMap.str("foundToastSuffix", base.compareMappingTool.foundToastSuffix),
                diffCopiedToast = cmpMap.str("diffCopiedToast", base.compareMappingTool.diffCopiedToast),
                noDifferences = cmpMap.str("noDifferences", base.compareMappingTool.noDifferences),
                noMatches = cmpMap.str("noMatches", base.compareMappingTool.noMatches),
                noSubChanges = cmpMap.str("noSubChanges", base.compareMappingTool.noSubChanges),
                failed = cmpMap.str("failed", base.compareMappingTool.failed)
            ),
            jsonToZipTool = JsonToZipToolTranslations(
                intro = j2z.str("intro", base.jsonToZipTool.intro),
                selectBackupTitle = j2z.str("selectBackupTitle", base.jsonToZipTool.selectBackupTitle),
                selectBackupSub = j2z.str("selectBackupSub", base.jsonToZipTool.selectBackupSub),
                selectDefsTitle = j2z.str("selectDefsTitle", base.jsonToZipTool.selectDefsTitle),
                selectDefsSub = j2z.str("selectDefsSub", base.jsonToZipTool.selectDefsSub),
                useLatest = j2z.str("useLatest", base.jsonToZipTool.useLatest),
                useEmpty = j2z.str("useEmpty", base.jsonToZipTool.useEmpty),
                loadedAuto = j2z.str("loadedAuto", base.jsonToZipTool.loadedAuto),
                emptyLabel = j2z.str("emptyLabel", base.jsonToZipTool.emptyLabel),
                packing = j2z.str("packing", base.jsonToZipTool.packing),
                createAction = j2z.str("createAction", base.jsonToZipTool.createAction),
                readyTitle = j2z.str("readyTitle", base.jsonToZipTool.readyTitle),
                readySub = j2z.str("readySub", base.jsonToZipTool.readySub),
                outputSize = j2z.str("outputSize", base.jsonToZipTool.outputSize),
                entries = j2z.str("entries", base.jsonToZipTool.entries),
                saveAgain = j2z.str("saveAgain", base.jsonToZipTool.saveAgain),
                saveTitle = j2z.str("saveTitle", base.jsonToZipTool.saveTitle),
                savedToast = j2z.str("savedToast", base.jsonToZipTool.savedToast),
                saveFailedToast = j2z.str("saveFailedToast", base.jsonToZipTool.saveFailedToast),
                packFailed = j2z.str("packFailed", base.jsonToZipTool.packFailed)
            ),
            zipToJsonTool = ZipToJsonToolTranslations(
                intro = z2j.str("intro", base.zipToJsonTool.intro),
                selectTitle = z2j.str("selectTitle", base.zipToJsonTool.selectTitle),
                selectSub = z2j.str("selectSub", base.zipToJsonTool.selectSub),
                decrypting = z2j.str("decrypting", base.zipToJsonTool.decrypting),
                verifiedTitle = z2j.str("verifiedTitle", base.zipToJsonTool.verifiedTitle),
                customCommentTitle = z2j.str("customCommentTitle", base.zipToJsonTool.customCommentTitle),
                noCommentTitle = z2j.str("noCommentTitle", base.zipToJsonTool.noCommentTitle),
                noCommentSub = z2j.str("noCommentSub", base.zipToJsonTool.noCommentSub),
                decryptedBadge = z2j.str("decryptedBadge", base.zipToJsonTool.decryptedBadge),
                extractedToast = z2j.str("extractedToast", base.zipToJsonTool.extractedToast),
                savedToast = z2j.str("savedToast", base.zipToJsonTool.savedToast),
                unpackFailed = z2j.str("unpackFailed", base.zipToJsonTool.unpackFailed),
                copiedToast = z2j.str("copiedToast", base.zipToJsonTool.copiedToast),
                saveTitle = z2j.str("saveTitle", base.zipToJsonTool.saveTitle)
            ),
            ibackupToJsonTool = IBackupToJsonToolTranslations(
                intro = ib2j.str("intro", base.ibackupToJsonTool.intro),
                selectTitle = ib2j.str("selectTitle", base.ibackupToJsonTool.selectTitle),
                selectSub = ib2j.str("selectSub", base.ibackupToJsonTool.selectSub),
                convertedTitle = ib2j.str("convertedTitle", base.ibackupToJsonTool.convertedTitle),
                detectedLabel = ib2j.str("detectedLabel", base.ibackupToJsonTool.detectedLabel),
                sourceLabel = ib2j.str("sourceLabel", base.ibackupToJsonTool.sourceLabel),
                formatLabel = ib2j.str("formatLabel", base.ibackupToJsonTool.formatLabel),
                previewTitle = ib2j.str("previewTitle", base.ibackupToJsonTool.previewTitle),
                saveTitle = ib2j.str("saveTitle", base.ibackupToJsonTool.saveTitle),
                savedToast = ib2j.str("savedToast", base.ibackupToJsonTool.savedToast),
                copiedToast = ib2j.str("copiedToast", base.ibackupToJsonTool.copiedToast),
                convertedToast = ib2j.str("convertedToast", base.ibackupToJsonTool.convertedToast),
                readFailed = ib2j.str("readFailed", base.ibackupToJsonTool.readFailed)
            ),
            jsonToIbackupTool = JsonToIBackupToolTranslations(
                intro = j2ib.str("intro", base.jsonToIbackupTool.intro),
                selectTitle = j2ib.str("selectTitle", base.jsonToIbackupTool.selectTitle),
                selectSub = j2ib.str("selectSub", base.jsonToIbackupTool.selectSub),
                rawSize = j2ib.str("rawSize", base.jsonToIbackupTool.rawSize),
                backupNameLabel = j2ib.str("backupNameLabel", base.jsonToIbackupTool.backupNameLabel),
                backupNamePlaceholder = j2ib.str("backupNamePlaceholder", base.jsonToIbackupTool.backupNamePlaceholder),
                authorNameLabel = j2ib.str("authorNameLabel", base.jsonToIbackupTool.authorNameLabel),
                authorNamePlaceholder = j2ib.str("authorNamePlaceholder", base.jsonToIbackupTool.authorNamePlaceholder),
                versionLabel = j2ib.str("versionLabel", base.jsonToIbackupTool.versionLabel),
                versionPlaceholder = j2ib.str("versionPlaceholder", base.jsonToIbackupTool.versionPlaceholder),
                versionHelper = j2ib.str("versionHelper", base.jsonToIbackupTool.versionHelper),
                changelogLabel = j2ib.str("changelogLabel", base.jsonToIbackupTool.changelogLabel),
                changelogPlaceholder = j2ib.str("changelogPlaceholder", base.jsonToIbackupTool.changelogPlaceholder),
                autoGenerate = j2ib.str("autoGenerate", base.jsonToIbackupTool.autoGenerate),
                changelogToast = j2ib.str("changelogToast", base.jsonToIbackupTool.changelogToast),
                creating = j2ib.str("creating", base.jsonToIbackupTool.creating),
                createAction = j2ib.str("createAction", base.jsonToIbackupTool.createAction),
                requiredError = j2ib.str("requiredError", base.jsonToIbackupTool.requiredError),
                createdToast = j2ib.str("createdToast", base.jsonToIbackupTool.createdToast),
                readyTitle = j2ib.str("readyTitle", base.jsonToIbackupTool.readyTitle),
                byWord = j2ib.str("byWord", base.jsonToIbackupTool.byWord),
                previewTitle = j2ib.str("previewTitle", base.jsonToIbackupTool.previewTitle),
                createAnother = j2ib.str("createAnother", base.jsonToIbackupTool.createAnother),
                saveTitle = j2ib.str("saveTitle", base.jsonToIbackupTool.saveTitle),
                saveAction = j2ib.str("saveAction", base.jsonToIbackupTool.saveAction),
                savedToast = j2ib.str("savedToast", base.jsonToIbackupTool.savedToast),
                saveFailedToast = j2ib.str("saveFailedToast", base.jsonToIbackupTool.saveFailedToast),
                copiedToast = j2ib.str("copiedToast", base.jsonToIbackupTool.copiedToast),
                readFailed = j2ib.str("readFailed", base.jsonToIbackupTool.readFailed)
            ),
            eclipse2Tool = Eclipse2ToolTranslations(
                intro = e2.str("intro", base.eclipse2Tool.intro),
                selectTitle = e2.str("selectTitle", base.eclipse2Tool.selectTitle),
                selectSub = e2.str("selectSub", base.eclipse2Tool.selectSub),
                modeMcOverrides = e2.str("modeMcOverrides", base.eclipse2Tool.modeMcOverrides),
                modeSettings = e2.str("modeSettings", base.eclipse2Tool.modeSettings),
                converting = e2.str("converting", base.eclipse2Tool.converting),
                compatibleTitle = e2.str("compatibleTitle", base.eclipse2Tool.compatibleTitle),
                warningsTitle = e2.str("warningsTitle", base.eclipse2Tool.warningsTitle),
                detectedPrefix = e2.str("detectedPrefix", base.eclipse2Tool.detectedPrefix),
                trimmedNote = e2.str("trimmedNote", base.eclipse2Tool.trimmedNote),
                repairedNote = e2.str("repairedNote", base.eclipse2Tool.repairedNote),
                chars = e2.str("chars", base.eclipse2Tool.chars),
                tokens = e2.str("tokens", base.eclipse2Tool.tokens),
                depth = e2.str("depth", base.eclipse2Tool.depth),
                settingsLabel = e2.str("settingsLabel", base.eclipse2Tool.settingsLabel),
                issuesFixedTitle = e2.str("issuesFixedTitle", base.eclipse2Tool.issuesFixedTitle),
                previewTitle = e2.str("previewTitle", base.eclipse2Tool.previewTitle),
                saveTitle = e2.str("saveTitle", base.eclipse2Tool.saveTitle),
                savedToast = e2.str("savedToast", base.eclipse2Tool.savedToast),
                convertedToast = e2.str("convertedToast", base.eclipse2Tool.convertedToast),
                copiedToast = e2.str("copiedToast", base.eclipse2Tool.copiedToast),
                readFailed = e2.str("readFailed", base.eclipse2Tool.readFailed)
            ),
            jsonToAirTool = JsonToAirToolTranslations(
                intro = j2a.str("intro", base.jsonToAirTool.intro),
                selectTitle = j2a.str("selectTitle", base.jsonToAirTool.selectTitle),
                selectSub = j2a.str("selectSub", base.jsonToAirTool.selectSub),
                readyTitle = j2a.str("readyTitle", base.jsonToAirTool.readyTitle),
                unwrappedNote = j2a.str("unwrappedNote", base.jsonToAirTool.unwrappedNote),
                formatLabel = j2a.str("formatLabel", base.jsonToAirTool.formatLabel),
                saveAction = j2a.str("saveAction", base.jsonToAirTool.saveAction),
                saveTitle = j2a.str("saveTitle", base.jsonToAirTool.saveTitle),
                convertedToast = j2a.str("convertedToast", base.jsonToAirTool.convertedToast),
                savedToast = j2a.str("savedToast", base.jsonToAirTool.savedToast),
                readFailed = j2a.str("readFailed", base.jsonToAirTool.readFailed)
            ),
            airToJsonTool = AirToJsonToolTranslations(
                intro = a2j.str("intro", base.airToJsonTool.intro),
                selectTitle = a2j.str("selectTitle", base.airToJsonTool.selectTitle),
                selectSub = a2j.str("selectSub", base.airToJsonTool.selectSub),
                convertedTitle = a2j.str("convertedTitle", base.airToJsonTool.convertedTitle),
                detectedLabel = a2j.str("detectedLabel", base.airToJsonTool.detectedLabel),
                formatLabel = a2j.str("formatLabel", base.airToJsonTool.formatLabel),
                saveTitle = a2j.str("saveTitle", base.airToJsonTool.saveTitle),
                convertedToast = a2j.str("convertedToast", base.airToJsonTool.convertedToast),
                savedToast = a2j.str("savedToast", base.airToJsonTool.savedToast),
                readFailed = a2j.str("readFailed", base.airToJsonTool.readFailed)
            ),
            resources = ResourcesTranslations(
                downloading = res.str("downloading", base.resources.downloading),
                preparing = res.str("preparing", base.resources.preparing),
                failedTitle = res.str("failedTitle", base.resources.failedTitle),
                retry = res.str("retry", base.resources.retry),
                noFilesFound = res.str("noFilesFound", base.resources.noFilesFound),
                downloadFailed = res.str("downloadFailed", base.resources.downloadFailed)
            ),
            updatePopup = UpdatePopupTranslations(
                released = upd.str("released", base.updatePopup.released),
                newerAvailable = upd.str("newerAvailable", base.updatePopup.newerAvailable),
                later = upd.str("later", base.updatePopup.later),
                download = upd.str("download", base.updatePopup.download),
                ok = upd.str("ok", base.updatePopup.ok)
            )
        )
    }
}
