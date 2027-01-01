package com.abhii.instaarchive.util

import com.abhii.instaarchive.data.BackupComparisonResult
import com.abhii.instaarchive.data.BackupDiffItem
import com.abhii.instaarchive.data.BackupStats
import com.abhii.instaarchive.data.DiffChangeType
import com.abhii.instaarchive.data.ImproveBackupResult
import com.abhii.instaarchive.data.MappingDiffItem
import com.abhii.instaarchive.data.MappingDiffType
import com.abhii.instaarchive.data.MappingEntry
import com.abhii.instaarchive.data.MappingLookupIndex
import com.abhii.instaarchive.data.MappingSubFlagDiff
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

data class JsonFormatResult(val ok: Boolean, val output: String)
data class JsonRepairResult(val repaired: String, val fixes: List<String>, val isValid: Boolean)

private data class CompareLeafEntry(
    val configId: String,
    val paramId: String,
    val inlineConfigName: String? = null,
    val inlineParamName: String? = null,
    val value: Any?
)

/**
 * Natural numeric comparator matching JS localeCompare(..., { numeric: true }).
 */
internal fun naturalCompare(a: String, b: String): Int {
    val pa = Regex("(\\d+|\\D+)").findAll(a).map { it.value }.toList()
    val pb = Regex("(\\d+|\\D+)").findAll(b).map { it.value }.toList()
    val len = max(pa.size, pb.size)
    for (i in 0 until len) {
        val sa = pa.getOrNull(i) ?: return -1
        val sb = pb.getOrNull(i) ?: return 1
        val na = sa.toBigIntegerOrNull()
        val nb = sb.toBigIntegerOrNull()
        val cmp = if (na != null && nb != null) na.compareTo(nb) else sa.compareTo(sb, ignoreCase = true)
        if (cmp != 0) return cmp
    }
    return 0
}

object JsonToolkit {
    private fun stripBom(raw: String): String = raw.removePrefix("\uFEFF")

    private fun parseAnyJson(raw: String): Any {
        val clean = stripBom(raw).trim()
        return when {
            clean.startsWith('{') -> JSONObject(clean)
            clean.startsWith('[') -> JSONArray(clean)
            else -> throw IllegalArgumentException("Expected JSON object or array")
        }
    }

    fun tryFormatJson(raw: String, indentSpaces: Int = 2): JsonFormatResult {
        return try {
            val parsed = parseAnyJson(raw)
            val out = when (parsed) {
                is JSONObject -> parsed.toString(indentSpaces)
                is JSONArray -> parsed.toString(indentSpaces)
                else -> raw
            }
            JsonFormatResult(true, out)
        } catch (_: Exception) {
            JsonFormatResult(false, raw)
        }
    }

    fun minifyJson(raw: String): String {
        return try {
            when (val parsed = parseAnyJson(raw)) {
                is JSONObject -> parsed.toString()
                is JSONArray -> parsed.toString()
                else -> raw.replace(Regex("\\s+"), "")
            }
        } catch (_: Exception) {
            raw.replace(Regex("\\s+"), "")
        }
    }

    fun tryMinifyJson(raw: String): JsonFormatResult {
        return try {
            val out = when (val parsed = parseAnyJson(raw)) {
                is JSONObject -> parsed.toString()
                is JSONArray -> parsed.toString()
                else -> return JsonFormatResult(false, raw)
            }
            JsonFormatResult(true, out)
        } catch (_: Exception) {
            JsonFormatResult(false, raw)
        }
    }

    fun autoRepairJson(raw: String): JsonRepairResult {
        val fixes = mutableListOf<String>()
        var working = stripBom(raw).trim()

        if (working.contains('\'')) {
            working = working.replace('\'', '"')
            fixes.add("Replaced single quotes with standard double quotes")
        }
        val trailingComma = Regex(",\\s*([}\\]])")
        if (trailingComma.containsMatchIn(working)) {
            working = working.replace(trailingComma, "$1")
            fixes.add("Removed trailing commas before closing braces")
        }
        if (!working.startsWith('{') && !working.startsWith('[') && working.contains(':')) {
            working = "{\n$working\n}"
            fixes.add("Enclosed unbracketed object in root curly braces")
        }
        val unquotedKey = Regex("([{,]\\s*)([a-zA-Z0-9_$-]+)\\s*:")
        if (unquotedKey.containsMatchIn(working)) {
            working = working.replace(unquotedKey, "$1\"$2\":")
            fixes.add("Enclosed unquoted object keys in double quotes")
        }

        return try {
            val parsed = parseAnyJson(working)
            val formatted = when (parsed) {
                is JSONObject -> parsed.toString(2)
                is JSONArray -> parsed.toString(2)
                else -> working
            }
            JsonRepairResult(
                repaired = formatted,
                fixes = if (fixes.isNotEmpty()) fixes else listOf("Normalized and verified JSON syntax"),
                isValid = true
            )
        } catch (_: Exception) {
            JsonRepairResult(
                repaired = working,
                fixes = if (fixes.isNotEmpty()) fixes else listOf("Attempted basic repairs, please check structure"),
                isValid = false
            )
        }
    }

    private fun coercePrimitiveValue(raw: String): Any? {
        val trimmed = raw.trim()
        return when {
            trimmed == "true" -> true
            trimmed == "false" -> false
            trimmed == "null" -> null
            trimmed.isNotEmpty() -> {
                val d = trimmed.toDoubleOrNull()
                if (d != null && d.isFinite()) {
                    trimmed.toLongOrNull() ?: d
                } else trimmed
            }
            else -> trimmed
        }
    }

    private fun stringifyValue(value: Any?): String = when (value) {
        null, JSONObject.NULL -> "null"
        is JSONObject -> value.toString()
        is JSONArray -> value.toString()
        else -> value.toString()
    }

    private fun isInstaPrimeBackupObject(obj: JSONObject): Boolean {
        val it = obj.keys()
        var sample = 0
        while (it.hasNext() && sample < 15) {
            sample++
            val k = it.next()
            val v = obj.opt(k)
            if (k.contains(':') && v is JSONArray) return true
            if (v is JSONObject) {
                val pit = v.keys()
                if (pit.hasNext()) {
                    val pv = v.opt(pit.next())
                    if (pv is JSONObject && pv.has("value")) return true
                }
            }
        }
        return false
    }

    private fun flattenGeneralLeaves(
        value: Any?,
        prefix: String,
        rootConfigId: String,
        out: MutableMap<String, CompareLeafEntry>
    ) {
        when (value) {
            is JSONObject -> {
                if (value.length() == 0 && prefix.isNotEmpty()) {
                    out[prefix] = CompareLeafEntry(rootConfigId, prefix, value = "{}")
                    return
                }
                val it = value.keys()
                while (it.hasNext()) {
                    val k = it.next()
                    val next = if (prefix.isNotEmpty()) "$prefix.$k" else k
                    flattenGeneralLeaves(value.opt(k), next, rootConfigId, out)
                }
            }
            is JSONArray -> {
                if (value.length() == 0 && prefix.isNotEmpty()) {
                    out[prefix] = CompareLeafEntry(rootConfigId, prefix, value = "[]")
                    return
                }
                for (idx in 0 until value.length()) {
                    val next = if (prefix.isNotEmpty()) "$prefix[$idx]" else "[$idx]"
                    flattenGeneralLeaves(value.opt(idx), next, rootConfigId, out)
                }
            }
            else -> {
                val key = prefix.ifEmpty { "_root" }
                out[key] = CompareLeafEntry(rootConfigId, key, value = value)
            }
        }
    }

    private fun flattenBackupForCompare(parsed: Any?): Map<String, CompareLeafEntry> {
        val out = linkedMapOf<String, CompareLeafEntry>()
        if (parsed is JSONObject) {
            val looksLikeMcBackup = isInstaPrimeBackupObject(parsed)
            val it = parsed.keys()
            while (it.hasNext()) {
                val rawConfigKey = it.next()
                val configVal = parsed.opt(rawConfigKey)
                val (configId, inlineUniverse) = splitConfigKey(rawConfigKey)
                val normalizedConfigId = configId.ifEmpty { rawConfigKey }
                val inlineCfg = inlineUniverse.ifEmpty { null }

                when (configVal) {
                    is JSONArray -> {
                        if (configVal.length() == 0) {
                            out["$normalizedConfigId::_empty"] = CompareLeafEntry(
                                normalizedConfigId, "_empty", inlineCfg, value = "[]"
                            )
                            continue
                        }
                        for (idx in 0 until configVal.length()) {
                            val item = configVal.opt(idx)
                            if (item is String) {
                                val parsedItem = splitOverrideArrayItem(item)
                                if (parsedItem != null && parsedItem.paramId.isNotEmpty()) {
                                    out["$normalizedConfigId::${parsedItem.paramId}"] = CompareLeafEntry(
                                        configId = normalizedConfigId,
                                        paramId = parsedItem.paramId,
                                        inlineConfigName = inlineCfg,
                                        inlineParamName = parsedItem.inlineParamName.ifEmpty { null },
                                        value = coercePrimitiveValue(parsedItem.valueRaw)
                                    )
                                    continue
                                }
                            }
                            out["$normalizedConfigId::[$idx]"] = CompareLeafEntry(
                                normalizedConfigId, "[$idx]", inlineCfg, value = item
                            )
                        }
                    }
                    is JSONObject -> {
                        if (configVal.length() == 0) {
                            out["$normalizedConfigId::_empty"] = CompareLeafEntry(
                                normalizedConfigId, "_empty", inlineCfg, value = "{}"
                            )
                            continue
                        }
                        val subIt = configVal.keys()
                        while (subIt.hasNext()) {
                            val paramKey = subIt.next()
                            val paramVal = configVal.opt(paramKey)
                            when {
                                paramVal is JSONObject && paramVal.has("value") -> {
                                    out["$normalizedConfigId::$paramKey"] = CompareLeafEntry(
                                        normalizedConfigId, paramKey, inlineCfg, value = paramVal.opt("value")
                                    )
                                }
                                looksLikeMcBackup || paramVal !is JSONObject -> {
                                    val v = if (paramVal is JSONObject || paramVal is JSONArray) {
                                        paramVal.toString()
                                    } else paramVal
                                    out["$normalizedConfigId::$paramKey"] = CompareLeafEntry(
                                        normalizedConfigId, paramKey, inlineCfg, value = v
                                    )
                                }
                                else -> flattenGeneralLeaves(
                                    paramVal,
                                    "$normalizedConfigId.$paramKey",
                                    normalizedConfigId,
                                    out
                                )
                            }
                        }
                    }
                    else -> {
                        out["$normalizedConfigId::_value"] = CompareLeafEntry(
                            normalizedConfigId, "_value", inlineCfg, value = configVal
                        )
                    }
                }
            }
            return out
        }
        flattenGeneralLeaves(parsed, "", "_root", out)
        return out
    }

    fun calculateStats(rawJson: String): BackupStats {
        val rawSizeBytes = rawJson.toByteArray(Charsets.UTF_8).size
        var totalConfigs = 0
        var totalParams = 0
        var booleanCount = 0
        var numberCount = 0
        var stringCount = 0

        try {
            val parsed = parseAnyJson(rawJson)
            totalConfigs = when (parsed) {
                is JSONObject -> parsed.length()
                is JSONArray -> parsed.length()
                else -> 1
            }
            val leaves = flattenBackupForCompare(parsed)
            totalParams = leaves.size
            for (item in leaves.values) {
                when (item.value) {
                    is Boolean -> booleanCount++
                    is Number -> numberCount++
                    else -> stringCount++
                }
            }
        } catch (_: Exception) {
            // Leave zero counts
        }

        return BackupStats(
            totalConfigs = totalConfigs,
            totalParams = totalParams,
            booleanCount = booleanCount,
            numberCount = numberCount,
            stringCount = stringCount,
            rawSizeBytes = rawSizeBytes,
            formattedSize = formatByteSize(rawSizeBytes)
        )
    }

    fun improveBackupWithMapping(
        rawJson: String,
        mappingIndex: MappingLookupIndex,
        pretty: Boolean = true
    ): ImproveBackupResult {
        val clean = stripBom(rawJson)
        val originalSizeBytes = clean.toByteArray(Charsets.UTF_8).size
        val parsed = try {
            JSONObject(clean.trim())
        } catch (_: Exception) {
            throw IllegalArgumentException(
                "Backup JSON must have a root object (e.g. {\"55416:\": [\"1: : 100\"]})."
            )
        }

        val output = JSONObject()
        var totalConfigs = 0
        var resolvedConfigs = 0
        var totalParams = 0
        var resolvedParams = 0

        val it = parsed.keys()
        while (it.hasNext()) {
            val rawConfigKey = it.next()
            val configVal = parsed.opt(rawConfigKey)
            totalConfigs++
            val (configId, inlineUniverse) = splitConfigKey(rawConfigKey)
            val idKey = configId.ifEmpty { rawConfigKey }
            val mapped = mappingIndex.byId[idKey]
            val resolvedUniverse = mapped?.universe?.ifEmpty { null } ?: inlineUniverse
            if (!mapped?.universe.isNullOrEmpty()) resolvedConfigs++

            val outKey = "$idKey:$resolvedUniverse"

            when (configVal) {
                is JSONArray -> {
                    val enriched = JSONArray()
                    for (idx in 0 until configVal.length()) {
                        val item = configVal.opt(idx)
                        totalParams++
                        if (item is String) {
                            val p = splitOverrideArrayItem(item)
                            if (p != null && p.paramId.isNotEmpty()) {
                                val mappedParam = mapped?.params?.get(p.paramId)
                                val paramName = mappedParam?.ifEmpty { null } ?: p.inlineParamName
                                if (!mappedParam.isNullOrEmpty()) resolvedParams++
                                enriched.put(
                                    if (paramName.isNotEmpty()) "${p.paramId}: $paramName: ${p.valueRaw}"
                                    else "${p.paramId}: : ${p.valueRaw}"
                                )
                                continue
                            }
                        }
                        enriched.put(if (item is String) item else stringifyValue(item))
                    }
                    output.put(outKey, enriched)
                }
                is JSONObject -> {
                    val enriched = JSONArray()
                    val pit = configVal.keys()
                    while (pit.hasNext()) {
                        val paramKey = pit.next()
                        val paramVal = configVal.opt(paramKey)
                        totalParams++
                        val mappedParam = mapped?.params?.get(paramKey).orEmpty()
                        if (mappedParam.isNotEmpty()) resolvedParams++
                        val actual = if (paramVal is JSONObject && paramVal.has("value")) {
                            paramVal.opt("value")
                        } else paramVal
                        val formatted = if (actual is String) actual else stringifyValue(actual)
                        enriched.put(
                            if (mappedParam.isNotEmpty()) "$paramKey: $mappedParam: $formatted"
                            else "$paramKey: : $formatted"
                        )
                    }
                    output.put(outKey, enriched)
                }
                else -> {
                    totalParams++
                    output.put(if (resolvedUniverse.isNotEmpty()) outKey else rawConfigKey, configVal)
                }
            }
        }

        val improvedJson = if (pretty) output.toString(2) else output.toString()
        return ImproveBackupResult(
            improvedJson = improvedJson,
            originalSizeBytes = originalSizeBytes,
            improvedSizeBytes = improvedJson.toByteArray(Charsets.UTF_8).size,
            totalConfigs = totalConfigs,
            resolvedConfigs = resolvedConfigs,
            totalParams = totalParams,
            resolvedParams = resolvedParams
        )
    }

    fun compareBackups(
        file1Name: String,
        json1: String,
        file2Name: String,
        json2: String,
        mappingIndex: MappingLookupIndex?
    ): BackupComparisonResult {
        val map1 = try { flattenBackupForCompare(parseAnyJson(json1)) } catch (_: Exception) { emptyMap() }
        val map2 = try { flattenBackupForCompare(parseAnyJson(json2)) } catch (_: Exception) { emptyMap() }

        val allKeys = (map1.keys + map2.keys).sorted()
        val diffs = mutableListOf<BackupDiffItem>()
        var added = 0
        var removed = 0
        var changed = 0
        var unchanged = 0

        for (fullKey in allKeys) {
            val e1 = map1[fullKey]
            val e2 = map2[fullKey]
            val meta = e2 ?: e1!!
            val mapped = mappingIndex?.byId?.get(meta.configId)
            val configName = mapped?.universe?.ifEmpty { null }
                ?: e2?.inlineConfigName
                ?: e1?.inlineConfigName
            val paramName = mapped?.params?.get(meta.paramId)?.ifEmpty { null }
                ?: e2?.inlineParamName
                ?: e1?.inlineParamName

            when {
                e1 == null && e2 != null -> {
                    added++
                    diffs.add(
                        BackupDiffItem(
                            configId = meta.configId,
                            paramId = meta.paramId,
                            configName = configName,
                            paramName = paramName,
                            changeType = DiffChangeType.ADDED,
                            newValue = stringifyValue(e2.value)
                        )
                    )
                }
                e1 != null && e2 == null -> {
                    removed++
                    diffs.add(
                        BackupDiffItem(
                            configId = meta.configId,
                            paramId = meta.paramId,
                            configName = configName,
                            paramName = paramName,
                            changeType = DiffChangeType.REMOVED,
                            oldValue = stringifyValue(e1.value)
                        )
                    )
                }
                e1 != null && e2 != null -> {
                    val s1 = stringifyValue(e1.value)
                    val s2 = stringifyValue(e2.value)
                    if (s1 == s2) {
                        unchanged++
                        diffs.add(
                            BackupDiffItem(
                                configId = meta.configId,
                                paramId = meta.paramId,
                                configName = configName,
                                paramName = paramName,
                                changeType = DiffChangeType.UNCHANGED,
                                oldValue = s1,
                                newValue = s2
                            )
                        )
                    } else {
                        changed++
                        diffs.add(
                            BackupDiffItem(
                                configId = meta.configId,
                                paramId = meta.paramId,
                                configName = configName,
                                paramName = paramName,
                                changeType = DiffChangeType.CHANGED,
                                oldValue = s1,
                                newValue = s2
                            )
                        )
                    }
                }
            }
        }

        return BackupComparisonResult(file1Name, file2Name, added, removed, changed, unchanged, diffs)
    }

    private fun deepMergeValues(base: Any?, incoming: Any?, strategy: String): Any? {
        if (base is JSONObject && incoming is JSONObject) {
            val result = JSONObject()
            val bIt = base.keys()
            while (bIt.hasNext()) {
                val k = bIt.next()
                result.put(k, base.opt(k))
            }
            val iIt = incoming.keys()
            while (iIt.hasNext()) {
                val k = iIt.next()
                val v = incoming.opt(k)
                if (result.has(k)) {
                    val cur = result.opt(k)
                    if (cur is JSONObject && v is JSONObject) {
                        result.put(k, deepMergeValues(cur, v, strategy))
                    } else if (strategy == "overwrite") {
                        result.put(k, v)
                    }
                } else {
                    result.put(k, v)
                }
            }
            return result
        }
        if (base is JSONArray && incoming is JSONArray) {
            val merged = JSONArray()
            for (i in 0 until base.length()) merged.put(base.opt(i))
            for (i in 0 until incoming.length()) merged.put(incoming.opt(i))
            return merged
        }
        return if (strategy == "keep_first") base else incoming
    }

    fun mergeBackups(jsons: List<String>, strategy: String = "overwrite"): String {
        var acc: Any? = null
        for (raw in jsons) {
            try {
                val parsed = parseAnyJson(raw)
                acc = if (acc == null) parsed else deepMergeValues(acc, parsed, strategy)
            } catch (_: Exception) {
                // Skip invalid json
            }
        }
        return when (acc) {
            is JSONObject -> acc.toString(2)
            is JSONArray -> acc.toString(2)
            else -> "{}"
        }
    }

    fun compareMappings(
        mapping1: List<MappingEntry>,
        mapping2: List<MappingEntry>
    ): List<MappingDiffItem> {
        val map1 = mapping1.associateBy { it.stableId }
        val map2 = mapping2.associateBy { it.stableId }
        val allIds = (map1.keys + map2.keys).sortedWith(::naturalCompare)
        val diffs = mutableListOf<MappingDiffItem>()

        for (id in allIds) {
            val e1 = map1[id]
            val e2 = map2[id]
            when {
                e1 == null && e2 != null -> {
                    val subs = e2.params.sortedWith { a, b -> naturalCompare(a.paramId, b.paramId) }
                        .map { MappingSubFlagDiff(it.paramId, MappingDiffType.ADDED, name = it.name) }
                    diffs.add(
                        MappingDiffItem(
                            stableId = id,
                            universe = e2.universe,
                            newUniverse = e2.universe,
                            diffType = MappingDiffType.ADDED,
                            detail = "New flag with ${subs.size} sub-flag${if (subs.size == 1) "" else "s"}",
                            subFlags = subs,
                            addedSubCount = subs.size,
                            removedSubCount = 0,
                            modifiedSubCount = 0
                        )
                    )
                }
                e1 != null && e2 == null -> {
                    val subs = e1.params.sortedWith { a, b -> naturalCompare(a.paramId, b.paramId) }
                        .map { MappingSubFlagDiff(it.paramId, MappingDiffType.REMOVED, name = it.name) }
                    diffs.add(
                        MappingDiffItem(
                            stableId = id,
                            universe = e1.universe,
                            oldUniverse = e1.universe,
                            diffType = MappingDiffType.REMOVED,
                            detail = "Removed flag (${subs.size} sub-flag${if (subs.size == 1) "" else "s"})",
                            subFlags = subs,
                            addedSubCount = 0,
                            removedSubCount = subs.size,
                            modifiedSubCount = 0
                        )
                    )
                }
                e1 != null && e2 != null -> {
                    val p1 = e1.params.associate { it.paramId to it.name }
                    val p2 = e2.params.associate { it.paramId to it.name }
                    val subs = mutableListOf<MappingSubFlagDiff>()
                    var added = 0
                    var removed = 0
                    var modified = 0

                    for ((pid, name2) in p2) {
                        val name1 = p1[pid]
                        if (name1 == null) {
                            added++
                            subs.add(MappingSubFlagDiff(pid, MappingDiffType.ADDED, name = name2))
                        } else if (name1 != name2) {
                            modified++
                            subs.add(
                                MappingSubFlagDiff(
                                    pid,
                                    MappingDiffType.MODIFIED,
                                    oldName = name1,
                                    newName = name2
                                )
                            )
                        }
                    }
                    for ((pid, name1) in p1) {
                        if (!p2.containsKey(pid)) {
                            removed++
                            subs.add(MappingSubFlagDiff(pid, MappingDiffType.REMOVED, name = name1))
                        }
                    }
                    subs.sortWith { a, b -> naturalCompare(a.paramId, b.paramId) }

                    val universeChanged = e1.universe != e2.universe
                    if (universeChanged || added > 0 || removed > 0 || modified > 0) {
                        val parts = mutableListOf<String>()
                        if (universeChanged) parts.add("Flag renamed")
                        if (added > 0) parts.add("+$added added")
                        if (removed > 0) parts.add("-$removed removed")
                        if (modified > 0) parts.add("~$modified modified")
                        diffs.add(
                            MappingDiffItem(
                                stableId = id,
                                universe = if (universeChanged) "${e1.universe} → ${e2.universe}" else e1.universe,
                                oldUniverse = e1.universe,
                                newUniverse = e2.universe,
                                universeRenamed = universeChanged,
                                diffType = MappingDiffType.MODIFIED,
                                detail = parts.joinToString(" · "),
                                subFlags = subs,
                                addedSubCount = added,
                                removedSubCount = removed,
                                modifiedSubCount = modified
                            )
                        )
                    }
                }
            }
        }
        return diffs
    }
}
