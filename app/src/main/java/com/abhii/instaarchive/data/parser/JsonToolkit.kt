package com.abhii.instaarchive.data.parser

import com.abhii.instaarchive.domain.model.*
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.util.Locale

object JsonToolkit {

    private val prettyGson2 = GsonBuilder().setPrettyPrinting().create()

    fun formatJson(raw: String, indentSpaces: Int = 2): String {
        return try {
            val element = JsonParser.parseString(raw)
            if (indentSpaces == 4) {
                // Format with 4 spaces
                val json = prettyGson2.toJson(element)
                json.lines().joinToString("\n") { line ->
                    val leading = line.takeWhile { it == ' ' }
                    val content = line.dropWhile { it == ' ' }
                    " ".repeat(leading.length * 2) + content
                }
            } else {
                prettyGson2.toJson(element)
            }
        } catch (e: Exception) {
            raw
        }
    }

    fun minifyJson(raw: String): String {
        return try {
            val element = JsonParser.parseString(raw)
            Gson().toJson(element)
        } catch (e: Exception) {
            raw.replace("\\s+".toRegex(), "")
        }
    }

    fun autoRepairJson(raw: String): Pair<String, List<String>> {
        val fixedIssues = mutableListOf<String>()
        var working = raw.trim()

        // Replace single quotes with double quotes
        if (working.contains("'")) {
            working = working.replace("'", "\"")
            fixedIssues.add("Replaced single quotes with standard double quotes")
        }

        // Remove trailing commas before } or ]
        if (working.contains(",\\s*[\\]}]".toRegex())) {
            working = working.replace(",\\s*([}\\]])".toRegex(), "$1")
            fixedIssues.add("Removed trailing commas before closing braces")
        }

        // Add enclosing braces if missing
        if (!working.startsWith("{") && !working.startsWith("[")) {
            if (working.contains(":")) {
                working = "{\n$working\n}"
                fixedIssues.add("Enclosed unbracketed object in root curly braces")
            }
        }

        // Fix unquoted keys e.g. foo: -> "foo":
        val unquotedKeyRegex = "([{,]\\s*)([a-zA-Z0-9_$-]+)\\s*:".toRegex()
        if (unquotedKeyRegex.containsMatchIn(working)) {
            working = working.replace(unquotedKeyRegex, "$1\"$2\":")
            fixedIssues.add("Enclosed unquoted object keys in double quotes")
        }

        // Verify and format
        return try {
            val parsed = JsonParser.parseString(working)
            val formatted = prettyGson2.toJson(parsed)
            Pair(formatted, fixedIssues.ifEmpty { listOf("Normalized and verified JSON syntax") })
        } catch (e: Exception) {
            Pair(working, fixedIssues.ifEmpty { listOf("Attempted basic repairs, please check structure") })
        }
    }

    fun validateBackup(rawJson: String): BackupValidationResult {
        val issues = mutableListOf<BackupValidationIssue>()
        var totalConfigs = 0
        var totalParams = 0

        val element: JsonElement
        try {
            element = JsonParser.parseString(rawJson)
        } catch (e: Exception) {
            issues.add(
                BackupValidationIssue(
                    type = BackupValidationIssue.IssueType.ERROR,
                    title = "Syntax Error",
                    detail = e.message ?: "Invalid JSON syntax"
                )
            )
            return BackupValidationResult(
                isValid = false,
                totalConfigs = 0,
                totalParams = 0,
                issues = issues,
                autoFixAvailable = true
            )
        }

        if (!element.isJsonObject) {
            issues.add(
                BackupValidationIssue(
                    type = BackupValidationIssue.IssueType.ERROR,
                    title = "Invalid Root Type",
                    detail = "Root must be a JSON Object containing config identifiers."
                )
            )
            return BackupValidationResult(false, 0, 0, issues)
        }

        val rootObj = element.asJsonObject
        totalConfigs = rootObj.entrySet().size

        if (totalConfigs == 0) {
            issues.add(
                BackupValidationIssue(
                    type = BackupValidationIssue.IssueType.WARNING,
                    title = "Empty Backup",
                    detail = "The backup file contains zero configuration entries."
                )
            )
        }

        for ((configKey, configVal) in rootObj.entrySet()) {
            if (!configVal.isJsonObject) {
                issues.add(
                    BackupValidationIssue(
                        type = BackupValidationIssue.IssueType.ERROR,
                        title = "Malformed Config Block",
                        detail = "Config '$configKey' should be an object mapping parameter IDs to values.",
                        configId = configKey
                    )
                )
                continue
            }

            val paramsObj = configVal.asJsonObject
            if (paramsObj.entrySet().isEmpty()) {
                issues.add(
                    BackupValidationIssue(
                        type = BackupValidationIssue.IssueType.WARNING,
                        title = "Empty Config Block",
                        detail = "Config '$configKey' has no parameters defined.",
                        configId = configKey
                    )
                )
            }

            for ((paramKey, paramVal) in paramsObj.entrySet()) {
                totalParams++
                if (paramVal.isJsonObject) {
                    val inner = paramVal.asJsonObject
                    if (!inner.has("value")) {
                        issues.add(
                            BackupValidationIssue(
                                type = BackupValidationIssue.IssueType.WARNING,
                                title = "Missing 'value' Key",
                                detail = "Parameter '$paramKey' in '$configKey' is missing a 'value' property.",
                                configId = configKey
                            )
                        )
                    }
                }
            }
        }

        val hasErrors = issues.any { it.type == BackupValidationIssue.IssueType.ERROR }
        return BackupValidationResult(
            isValid = !hasErrors,
            totalConfigs = totalConfigs,
            totalParams = totalParams,
            issues = issues,
            autoFixAvailable = issues.isNotEmpty()
        )
    }

    fun calculateStats(rawJson: String): BackupStats {
        val parsed = McOverridesParser.parseJson(rawJson)
        var totalParams = 0
        var bools = 0
        var nums = 0
        var strings = 0

        for ((_, params) in parsed) {
            for ((_, value) in params) {
                totalParams++
                when (value) {
                    is Boolean -> bools++
                    is Number -> nums++
                    else -> strings++
                }
            }
        }

        val bytes = rawJson.toByteArray().size.toLong()
        val formattedSize = when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
            else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
        }

        return BackupStats(
            totalConfigs = parsed.size,
            totalParams = totalParams,
            booleanCount = bools,
            numberCount = nums,
            stringCount = strings,
            rawSizeBytes = bytes,
            formattedSize = formattedSize
        )
    }

    fun compareBackups(
        file1Name: String,
        json1: String,
        file2Name: String,
        json2: String
    ): BackupComparisonResult {
        val map1 = McOverridesParser.parseJson(json1)
        val map2 = McOverridesParser.parseJson(json2)

        val diffs = mutableListOf<BackupDiffItem>()
        var added = 0
        var removed = 0
        var changed = 0
        var unchanged = 0

        val allConfigs = (map1.keys + map2.keys).toSortedSet()

        for (cfg in allConfigs) {
            val p1 = map1[cfg] ?: emptyMap()
            val p2 = map2[cfg] ?: emptyMap()
            val allParams = (p1.keys + p2.keys).toSortedSet()

            for (p in allParams) {
                val has1 = p1.containsKey(p)
                val has2 = p2.containsKey(p)

                when {
                    !has1 && has2 -> {
                        added++
                        diffs.add(
                            BackupDiffItem(
                                configId = cfg,
                                paramId = p,
                                changeType = BackupDiffItem.ChangeType.ADDED,
                                newValue = p2[p]
                            )
                        )
                    }
                    has1 && !has2 -> {
                        removed++
                        diffs.add(
                            BackupDiffItem(
                                configId = cfg,
                                paramId = p,
                                changeType = BackupDiffItem.ChangeType.REMOVED,
                                oldValue = p1[p]
                            )
                        )
                    }
                    has1 && has2 -> {
                        val v1 = p1[p]
                        val v2 = p2[p]
                        if (v1 == v2) {
                            unchanged++
                            diffs.add(
                                BackupDiffItem(
                                    configId = cfg,
                                    paramId = p,
                                    changeType = BackupDiffItem.ChangeType.UNCHANGED,
                                    oldValue = v1,
                                    newValue = v2
                                )
                            )
                        } else {
                            changed++
                            diffs.add(
                                BackupDiffItem(
                                    configId = cfg,
                                    paramId = p,
                                    changeType = BackupDiffItem.ChangeType.CHANGED,
                                    oldValue = v1,
                                    newValue = v2
                                )
                            )
                        }
                    }
                }
            }
        }

        return BackupComparisonResult(
            file1Name = file1Name,
            file2Name = file2Name,
            addedCount = added,
            removedCount = removed,
            changedCount = changed,
            unchangedCount = unchanged,
            diffs = diffs
        )
    }

    fun mergeBackups(
        jsons: List<String>,
        strategy: String = "overwrite" // "overwrite", "keep_first"
    ): String {
        val merged = mutableMapOf<String, MutableMap<String, Any>>()

        for (json in jsons) {
            val parsed = McOverridesParser.parseJson(json)
            for ((configId, params) in parsed) {
                val existing = merged.getOrPut(configId) { mutableMapOf() }
                for ((paramId, value) in params) {
                    if (strategy == "keep_first") {
                        if (!existing.containsKey(paramId)) {
                            existing[paramId] = value
                        }
                    } else {
                        existing[paramId] = value
                    }
                }
            }
        }

        return McOverridesParser.toJsonString(merged, pretty = true)
    }

    fun cleanBackup(rawJson: String): BackupCleanResult {
        val originalBytes = rawJson.toByteArray().size.toLong()
        val parsed = McOverridesParser.parseJson(rawJson)

        var emptyRemoved = 0
        val cleaned = mutableMapOf<String, MutableMap<String, Any>>()

        for ((cfg, params) in parsed) {
            if (params.isEmpty()) {
                emptyRemoved++
            } else {
                cleaned[cfg] = params.toMutableMap()
            }
        }

        val cleanedJson = McOverridesParser.toJsonString(cleaned, pretty = true)
        val cleanedBytes = cleanedJson.toByteArray().size.toLong()

        return BackupCleanResult(
            originalSizeBytes = originalBytes,
            cleanedSizeBytes = cleanedBytes,
            emptyConfigsRemoved = emptyRemoved,
            duplicatesResolved = 0,
            cleanedJson = cleanedJson
        )
    }
}
