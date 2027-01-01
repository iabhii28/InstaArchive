package com.abhii.instaarchive.util

import com.abhii.instaarchive.data.MappingEntry
import com.abhii.instaarchive.data.MappingEntryIndex
import com.abhii.instaarchive.data.MappingLookupIndex
import com.abhii.instaarchive.data.ParameterMapping
import org.json.JSONArray
import org.json.JSONObject

object IdNameMappingParser {
    private fun parseMappingLine(line: String): MappingEntry? {
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) return null
        val parts = trimmed.split(":")
        if (parts.size < 2) return null
        val stableId = parts[0].trim()
        val universe = parts[1].trim()
        if (stableId.isEmpty() || universe.isEmpty()) return null

        val params = mutableListOf<ParameterMapping>()
        var i = 2
        while (i + 1 < parts.size) {
            val paramId = parts[i].trim()
            val paramName = parts[i + 1].trim()
            if (paramId.isNotEmpty() && paramName.isNotEmpty()) {
                params.add(ParameterMapping(paramId, paramName))
            }
            i += 2
        }
        return MappingEntry(stableId, universe, params)
    }

    private fun looksLikeBackupOverrideObject(obj: JSONObject): Boolean {
        val keys = obj.keys().asSequence().toList()
        if (keys.isEmpty()) return false

        var backupSignals = 0
        var mappingSignals = 0
        for (key in keys.take(40)) {
            val trimmedKey = key.trim()
            if (trimmedKey.endsWith(":")) backupSignals += 2
            val value = obj.opt(key)
            when (value) {
                is Boolean, is Number -> backupSignals += 2
                is JSONArray -> {
                    var hasOverrideStrings = false
                    for (idx in 0 until value.length()) {
                        val item = value.opt(idx)
                        if (item is String) {
                            val t = item.trim()
                            val parts = t.split(":")
                            if (Regex("^\\d+\\s*:\\s*:").containsMatchIn(t) ||
                                (parts.size >= 3 && parts[1].trim().isEmpty())
                            ) {
                                hasOverrideStrings = true
                                break
                            }
                        }
                    }
                    if (hasOverrideStrings || trimmedKey.endsWith(":")) backupSignals += 3
                }
                is JSONObject -> {
                    if (value.has("universe") || value.has("universeName") || value.opt("params") is JSONArray) {
                        mappingSignals += 2
                    } else {
                        val nestedKeys = value.keys().asSequence().toList()
                        if (nestedKeys.any { it.trim().endsWith(":") } ||
                            nestedKeys.any { k ->
                                val nv = value.opt(k)
                                nv is Boolean || nv is Number
                            }
                        ) {
                            backupSignals += 2
                        }
                    }
                }
                is String -> if (!trimmedKey.endsWith(":")) mappingSignals += 1
            }
        }
        return backupSignals > 0 && backupSignals >= mappingSignals
    }

    fun isLikelyBackupContent(rawContent: String): Boolean {
        val clean = rawContent.removePrefix("\uFEFF").trim()
        if (!clean.startsWith('{')) return false
        return try {
            looksLikeBackupOverrideObject(JSONObject(clean))
        } catch (_: Exception) {
            false
        }
    }

    fun parseMapping(rawContent: String): List<MappingEntry> {
        val clean = rawContent.removePrefix("\uFEFF").trim()
        if (clean.isEmpty()) return emptyList()

        if (clean.startsWith('[') || clean.startsWith('{')) {
            try {
                if (clean.startsWith('[')) {
                    val arr = JSONArray(clean)
                    val entries = mutableListOf<MappingEntry>()
                    for (i in 0 until arr.length()) {
                        val item = arr.opt(i)
                        if (item is String) {
                            parseMappingLine(item)?.let { entries.add(it) }
                        } else if (item is JSONObject) {
                            val stableId = listOf("stableId", "id", "configId")
                                .firstNotNullOfOrNull { item.optString(it).trim().takeIf { s -> s.isNotEmpty() && s != "null" } }
                                .orEmpty()
                            val universe = listOf("universe", "name", "universeName")
                                .firstNotNullOfOrNull { item.optString(it).trim().takeIf { s -> s.isNotEmpty() && s != "null" } }
                                .orEmpty()
                            if (stableId.isNotEmpty() && universe.isNotEmpty()) {
                                val params = parseParamsAny(item.opt("params"))
                                entries.add(MappingEntry(stableId, universe, params))
                            }
                        }
                    }
                    return entries
                } else {
                    val objMap = JSONObject(clean)
                    if (looksLikeBackupOverrideObject(objMap)) return emptyList()
                    val entries = mutableListOf<MappingEntry>()
                    val keys = objMap.keys()
                    while (keys.hasNext()) {
                        val rawKey = keys.next()
                        val cleanKey = rawKey.trim()
                        if (cleanKey.isEmpty() || cleanKey.endsWith(":")) continue
                        val value = objMap.opt(rawKey)
                        if (value is String) {
                            parseMappingLine("$cleanKey:$value")?.let { entries.add(it) }
                        } else if (value is JSONObject) {
                            val universe = listOf("universe", "name", "universeName")
                                .firstNotNullOfOrNull { value.optString(it).trim().takeIf { s -> s.isNotEmpty() && s != "null" } }
                                .orEmpty()
                            val paramsAny = value.opt("params")
                            if (universe.isEmpty() && paramsAny !is JSONArray && paramsAny !is JSONObject) {
                                continue
                            }
                            entries.add(
                                MappingEntry(
                                    stableId = cleanKey,
                                    universe = universe.ifEmpty { cleanKey },
                                    params = parseParamsAny(paramsAny)
                                )
                            )
                        }
                    }
                    return entries
                }
            } catch (_: Exception) {
                // Fall through to line-by-line parser
            }
        }

        val entries = mutableListOf<MappingEntry>()
        for (line in clean.split(Regex("\\r?\\n"))) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() ||
                trimmed == "{" || trimmed == "}" ||
                trimmed == "[" || trimmed == "]" ||
                trimmed.startsWith("\"")
            ) continue
            parseMappingLine(trimmed)?.let { entries.add(it) }
        }
        return entries
    }

    private fun parseParamsAny(raw: Any?): List<ParameterMapping> {
        val params = mutableListOf<ParameterMapping>()
        when (raw) {
            is JSONArray -> {
                for (i in 0 until raw.length()) {
                    val po = raw.optJSONObject(i) ?: continue
                    val pid = listOf("paramId", "id")
                        .firstNotNullOfOrNull { po.optString(it).trim().takeIf { s -> s.isNotEmpty() && s != "null" } }
                        .orEmpty()
                    val pname = listOf("name", "paramName")
                        .firstNotNullOfOrNull { po.optString(it).trim().takeIf { s -> s.isNotEmpty() && s != "null" } }
                        .orEmpty()
                    if (pid.isNotEmpty() && pname.isNotEmpty()) {
                        params.add(ParameterMapping(pid, pname))
                    }
                }
            }
            is JSONObject -> {
                val it = raw.keys()
                while (it.hasNext()) {
                    val pid = it.next()
                    val pname = raw.opt(pid)
                    if (pname is String && pname.trim().isNotEmpty()) {
                        params.add(ParameterMapping(pid, pname.trim()))
                    }
                }
            }
        }
        return params
    }

    fun buildLookupIndex(entries: List<MappingEntry>): MappingLookupIndex {
        val byId = linkedMapOf<String, MappingEntryIndex>()
        var totalParams = 0
        for (entry in entries) {
            val existing = byId.getOrPut(entry.stableId) { MappingEntryIndex(entry.universe) }
            if (existing.universe.isEmpty() && entry.universe.isNotEmpty()) {
                existing.universe = entry.universe
            }
            for (p in entry.params) {
                if (!existing.params.containsKey(p.paramId)) {
                    totalParams++
                }
                existing.params[p.paramId] = p.name
            }
        }
        return MappingLookupIndex(byId, totalParams)
    }
}
