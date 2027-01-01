package com.abhii.instaarchive.util

import org.json.JSONArray
import org.json.JSONObject

const val ECLIPSE2_MAX_CHARS = 200_000
const val ECLIPSE2_MAX_TOKENS = 16_384
const val ECLIPSE2_MAX_DEPTH = 32

private val ECLIPSE2_NEVER_RESTORED_SETTINGS = setOf(
    "lockDirectPasscode",
    "lockDirectSalt",
    "downloaderCustomUri",
    "downloaderCustomPath",
    "customFontPath",
    "customEmojiPath",
    "customFontCatalogId",
    "customEmojiCatalogId",
    "crashReportUri",
    "crashReportPath",
    "crashRawOnce",
    "focusLockUntil",
    "focusSchedule",
    "isExtremeMode",
    "isDistractionFree",
    "isGhostModeEnabled"
)

enum class Eclipse2Mode {
    MC_OVERRIDES,
    SETTINGS
}

data class Eclipse2Metrics(
    val chars: Int,
    val tokens: Int,
    val maxDepth: Int,
    val hasBom: Boolean,
    val isStrictObject: Boolean,
    val passed: Boolean,
    val issues: List<String>
)

sealed interface Eclipse2ConvertResult {
    data class Success(
        val mode: Eclipse2Mode,
        val detectedFormat: String,
        val outputJson: String,
        val outputFileName: String,
        val before: Eclipse2Metrics,
        val after: Eclipse2Metrics,
        val configCount: Int,
        val itemCount: Int,
        val strippedNamesCount: Int,
        val removedMetadataCount: Int,
        val trimmedConfigCount: Int,
        val repairedSyntax: Boolean
    ) : Eclipse2ConvertResult

    data class Error(val error: String) : Eclipse2ConvertResult
}

object Eclipse2Codec {
    private fun measureJsonStructure(value: Any?): Pair<Int, Int> {
        var tokens = 0
        var maxDepth = 0

        fun walk(node: Any?, depth: Int) {
            when (node) {
                is JSONArray -> {
                    val nextDepth = depth + 1
                    if (nextDepth > maxDepth) maxDepth = nextDepth
                    tokens += 1
                    for (i in 0 until node.length()) walk(node.opt(i), nextDepth)
                    tokens += 1
                }
                is JSONObject -> {
                    val nextDepth = depth + 1
                    if (nextDepth > maxDepth) maxDepth = nextDepth
                    tokens += 1
                    val it = node.keys()
                    while (it.hasNext()) {
                        val k = it.next()
                        tokens += 1
                        walk(node.opt(k), nextDepth)
                    }
                    tokens += 1
                }
                else -> tokens += 1
            }
        }

        walk(value, 0)
        return tokens to maxDepth
    }

    fun analyzeRawText(rawText: String): Eclipse2Metrics {
        val hasBom = rawText.isNotEmpty() && rawText[0] == '\uFEFF'
        val trimmed = rawText.removePrefix("\uFEFF").trim()
        val chars = trimmed.length
        val issues = mutableListOf<String>()

        if (hasBom) {
            issues.add("Contains UTF-8 BOM header (Eclipse 2 rejects non-strict JSON).")
        }

        var isStrictObject = false
        var tokens = 0
        var maxDepth = 0

        try {
            if (!trimmed.startsWith('{') || !trimmed.endsWith('}')) {
                throw IllegalArgumentException("Root is not a JSON object.")
            }
            val parsed = JSONObject(trimmed)
            isStrictObject = true
            val measured = measureJsonStructure(parsed)
            tokens = measured.first
            maxDepth = measured.second
        } catch (_: Exception) {
            issues.add("Not a strict RFC JSON object ({...}).")
        }

        if (chars > ECLIPSE2_MAX_CHARS) {
            issues.add(
                "Exceeds Eclipse 2's ${formatCount(ECLIPSE2_MAX_CHARS)} character limit (${formatCount(chars)} chars)."
            )
        }
        if (isStrictObject && tokens > ECLIPSE2_MAX_TOKENS) {
            issues.add(
                "Exceeds Eclipse 2's ${formatCount(ECLIPSE2_MAX_TOKENS)} token limit (${formatCount(tokens)} tokens)."
            )
        }
        if (isStrictObject && maxDepth > ECLIPSE2_MAX_DEPTH) {
            issues.add(
                "Exceeds Eclipse 2's max nesting depth of $ECLIPSE2_MAX_DEPTH (depth $maxDepth)."
            )
        }

        return Eclipse2Metrics(
            chars = chars,
            tokens = tokens,
            maxDepth = maxDepth,
            hasBom = hasBom,
            isStrictObject = isStrictObject,
            passed = issues.isEmpty() && isStrictObject,
            issues = issues
        )
    }

    private fun isSettingsBackupShape(obj: JSONObject): Boolean {
        if (obj.opt("version") !is Number || obj.opt("settings") !is JSONObject) return false
        val it = obj.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (k != "version" && k != "settings") return false
        }
        return true
    }

    private fun detectOverridesFormat(obj: JSONObject): String {
        val keys = obj.keys().asSequence().take(40).toList()
        if (keys.isEmpty()) return "MetaConfig Overrides"
        var arrayCount = 0
        var nestedCount = 0
        var hasNames = false
        for (k in keys) {
            val v = obj.opt(k)
            if (k.contains(':')) {
                if (splitConfigKey(k).inlineUniverse.isNotEmpty()) hasNames = true
                if (v is JSONArray) {
                    arrayCount++
                    for (i in 0 until minOf(10, v.length())) {
                        val item = v.opt(i)
                        if (item is String && !splitOverrideArrayItem(item)?.inlineParamName.isNullOrEmpty()) {
                            hasNames = true
                        }
                    }
                }
            } else if (v is JSONArray) {
                arrayCount++
            } else if (v is JSONObject) {
                nestedCount++
            }
        }
        return when {
            arrayCount > 0 -> if (hasNames) "Enriched MetaConfig" else "MetaConfig Overrides"
            nestedCount > 0 -> "Nested MetaConfig Object"
            else -> "Generic JSON Object"
        }
    }

    private fun normalizeOverrideValue(raw: Any?): String = when (raw) {
        null, JSONObject.NULL -> "null"
        is Boolean, is Number -> raw.toString()
        is String -> raw.trim()
        else -> raw.toString()
    }

    private data class CompactResult(
        val compact: LinkedHashMap<String, List<String>>,
        val strippedNamesCount: Int,
        val flagCount: Int
    )

    private fun compactToOverrides(obj: JSONObject): CompactResult {
        val configMap = linkedMapOf<String, LinkedHashMap<String, String>>()
        var strippedNames = 0

        fun setParam(configId: String, paramId: String, valueStr: String) {
            configMap.getOrPut("$configId:") { linkedMapOf() }[paramId] = valueStr
        }

        val it = obj.keys()
        while (it.hasNext()) {
            val rawKey = it.next()
            if (rawKey == "manifest_version" || rawKey == "info" || rawKey == "_flag_sync_info") continue
            val value = obj.opt(rawKey)
            val (configId, inlineUniverse) = splitConfigKey(rawKey)
            val cleanId = configId.ifEmpty { rawKey.trim() }
            if (cleanId.isEmpty()) continue
            if (inlineUniverse.isNotEmpty()) strippedNames++

            when (value) {
                is JSONArray -> {
                    for (i in 0 until value.length()) {
                        val item = value.opt(i)
                        if (item is String) {
                            val p = splitOverrideArrayItem(item)
                            if (p != null && p.paramId.isNotEmpty()) {
                                if (p.inlineParamName.isNotEmpty()) strippedNames++
                                setParam(cleanId, p.paramId, p.valueRaw)
                            }
                        }
                    }
                }
                is JSONObject -> {
                    val pit = value.keys()
                    while (pit.hasNext()) {
                        val rawParamKey = pit.next()
                        val paramVal = value.opt(rawParamKey)
                        val cleanParamId = if (rawParamKey.contains(':')) {
                            strippedNames++
                            rawParamKey.substringBefore(':').trim()
                        } else rawParamKey.trim()
                        if (cleanParamId.isEmpty()) continue
                        if (paramVal is JSONObject && paramVal.has("value")) {
                            if (paramVal.length() > 1) strippedNames++
                            setParam(cleanId, cleanParamId, normalizeOverrideValue(paramVal.opt("value")))
                        } else {
                            setParam(cleanId, cleanParamId, normalizeOverrideValue(paramVal))
                        }
                    }
                }
            }
        }

        val compact = linkedMapOf<String, List<String>>()
        var flagCount = 0
        for ((cfgKey, params) in configMap) {
            val arr = params.entries.map { (pid, v) -> "$pid: : $v" }
            if (arr.isNotEmpty()) {
                compact[cfgKey] = arr
                flagCount += arr.size
            }
        }
        return CompactResult(compact, strippedNames, flagCount)
    }

    private fun toJsonObject(map: Map<String, List<String>>): JSONObject {
        val obj = JSONObject()
        for ((k, list) in map) {
            val arr = JSONArray()
            list.forEach { arr.put(it) }
            obj.put(k, arr)
        }
        return obj
    }

    private fun trimToLimit(compact: Map<String, List<String>>): Triple<LinkedHashMap<String, List<String>>, Int, Int> {
        val trimmed = linkedMapOf<String, List<String>>()
        var currentChars = 2 // {}
        var currentTokens = 2
        var keptFlags = 0
        var trimmedConfigs = 0

        for ((k, arrList) in compact) {
            val arr = JSONArray().also { a -> arrList.forEach { a.put(it) } }
            val entryJson = "${if (trimmed.isNotEmpty()) "," else ""}${JSONObject.quote(k)}:$arr"
            val entryTokens = 1 + 1 + arrList.size + 1
            if (currentChars + entryJson.length <= ECLIPSE2_MAX_CHARS &&
                currentTokens + entryTokens <= ECLIPSE2_MAX_TOKENS
            ) {
                trimmed[k] = arrList
                currentChars += entryJson.length
                currentTokens += entryTokens
                keptFlags += arrList.size
            } else {
                trimmedConfigs++
            }
        }
        return Triple(trimmed, trimmedConfigs, keptFlags)
    }

    private fun convertToSettingsBackup(obj: JSONObject): Triple<JSONObject, Int, Int> {
        val source = if (obj.opt("settings") is JSONObject && obj.length() <= 2) {
            obj.getJSONObject("settings")
        } else obj
        val settings = JSONObject()
        var removed = 0

        val it = source.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (k in ECLIPSE2_NEVER_RESTORED_SETTINGS || k.startsWith("__")) {
                removed++
                continue
            }
            val v = source.opt(k)
            when {
                v is Boolean || v is String -> settings.put(k, v)
                v is Number && v.toDouble().isFinite() -> settings.put(k, v)
                else -> removed++
            }
        }

        if (settings.opt("keepViewedInstants") == true) {
            settings.put("keepInstantHistory", true)
        }
        if (settings.opt("confirmFollow") == true || settings.opt("confirmUnfollow") == true) {
            settings.put("confirmFollows", true)
        }
        if (settings.opt("confirm_refresh") == true) {
            settings.put("confirmFeedRefresh", true)
        }
        settings.remove("confirmFollow")
        settings.remove("confirmUnfollow")
        settings.remove("confirm_refresh")

        val wrapped = JSONObject().apply {
            put("version", 1)
            put("settings", settings)
        }
        return Triple(wrapped, removed, settings.length())
    }

    fun detectMode(fileName: String, rawText: String): Eclipse2Mode {
        val cleaned = rawText.removePrefix("\uFEFF").trim()
        if (fileName.lowercase().endsWith(".ibackup")) return Eclipse2Mode.MC_OVERRIDES
        return try {
            if (isSettingsBackupShape(JSONObject(cleaned))) Eclipse2Mode.SETTINGS
            else Eclipse2Mode.MC_OVERRIDES
        } catch (_: Exception) {
            Eclipse2Mode.MC_OVERRIDES
        }
    }

    fun convert(
        fileName: String,
        rawText: String,
        mode: Eclipse2Mode,
        autoTrimToLimit: Boolean = true
    ): Eclipse2ConvertResult {
        val before = analyzeRawText(rawText)
        var workingText = rawText.removePrefix("\uFEFF").trim()
        var detectedFormat = "Generic JSON Object"
        var repairedSyntax = false
        var removedMetadata = 0

        if (workingText.isEmpty()) {
            return Eclipse2ConvertResult.Error("Selected file is empty.")
        }

        if (fileName.lowercase().endsWith(".ibackup") ||
            workingText.startsWith("<?xml") ||
            workingText.startsWith("<plist")
        ) {
            when (val res = IBackupCodec.convertIBackupToJson(fileName, workingText, false)) {
                is IBackupToJsonResult.Success -> {
                    workingText = res.outputJson
                    detectedFormat = if (res.detectedFormat == "Plist XML") {
                        "Plist XML iBackup"
                    } else "Wrapped iBackup JSON"
                }
                is IBackupToJsonResult.Error -> return Eclipse2ConvertResult.Error(res.error)
            }
        }

        val parsed = try {
            JSONObject(workingText)
        } catch (_: Exception) {
            val repair = JsonToolkit.autoRepairJson(workingText)
            if (!repair.isValid) {
                return Eclipse2ConvertResult.Error(
                    "Unable to parse file as valid JSON. Please check brackets or quotes."
                )
            }
            repairedSyntax = true
            try {
                JSONObject(repair.repaired)
            } catch (_: Exception) {
                return Eclipse2ConvertResult.Error(
                    "Eclipse 2 only accepts a JSON object ({ ... }), not an array or plain value."
                )
            }
        }

        var rootObj = JSONObject()
        val it = parsed.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (k == "manifest_version" || k == "info" || k == "_flag_sync_info") {
                removedMetadata++
                continue
            }
            rootObj.put(k, parsed.opt(k))
        }
        val nestedBackup = rootObj.opt("backup")
        if (nestedBackup is JSONObject) {
            rootObj = nestedBackup
            detectedFormat = "Wrapped iBackup JSON"
            removedMetadata++
        }

        if (mode == Eclipse2Mode.SETTINGS) {
            val (wrapped, removedSettings, itemCount) = convertToSettingsBackup(rootObj)
            val outputJson = wrapped.toString()
            val after = analyzeRawText(outputJson)
            return Eclipse2ConvertResult.Success(
                mode = mode,
                detectedFormat = "Eclipse 2 Settings Backup",
                outputJson = outputJson,
                outputFileName = "eclipse2_settings.json",
                before = before,
                after = after,
                configCount = itemCount,
                itemCount = itemCount,
                strippedNamesCount = 0,
                removedMetadataCount = removedMetadata + removedSettings,
                trimmedConfigCount = 0,
                repairedSyntax = repairedSyntax
            )
        }

        if (isSettingsBackupShape(parsed)) {
            return Eclipse2ConvertResult.Error(
                "This file is an Eclipse 2 Settings Backup ({\"version\":1,\"settings\":{...}}), not a MetaConfig overrides file."
            )
        }

        if (detectedFormat == "Generic JSON Object") {
            detectedFormat = detectOverridesFormat(rootObj)
        }

        val compacted = compactToOverrides(rootObj)
        if (compacted.compact.isEmpty()) {
            return Eclipse2ConvertResult.Error(
                "No MetaConfig overrides (configId -> param overrides) were found in this file."
            )
        }

        var finalMap: Map<String, List<String>> = compacted.compact
        var finalFlagCount = compacted.flagCount
        var trimmedConfigs = 0
        var outputJson = toJsonObject(finalMap).toString()
        var after = analyzeRawText(outputJson)

        if (!after.passed && autoTrimToLimit) {
            val (trimmed, tConfigs, kept) = trimToLimit(compacted.compact)
            finalMap = trimmed
            trimmedConfigs = tConfigs
            finalFlagCount = kept
            outputJson = toJsonObject(finalMap).toString()
            after = analyzeRawText(outputJson)
        }

        return Eclipse2ConvertResult.Success(
            mode = mode,
            detectedFormat = detectedFormat,
            outputJson = outputJson,
            outputFileName = "mc_overrides.json",
            before = before,
            after = after,
            configCount = finalMap.size,
            itemCount = finalFlagCount,
            strippedNamesCount = compacted.strippedNamesCount,
            removedMetadataCount = removedMetadata,
            trimmedConfigCount = trimmedConfigs,
            repairedSyntax = repairedSyntax
        )
    }
}
