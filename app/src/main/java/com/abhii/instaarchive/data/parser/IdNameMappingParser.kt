package com.abhii.instaarchive.data.parser

import com.abhii.instaarchive.domain.model.MappingEntry
import com.abhii.instaarchive.domain.model.ParameterMapping

object IdNameMappingParser {

    /**
     * Parses id_name_mapping text file.
     * Line format: `stableId:universeName:paramId1:paramName1:paramId2:paramName2:...`
     */
    fun parseMapping(rawContent: String): List<MappingEntry> {
        val entries = mutableListOf<MappingEntry>()
        val lines = rawContent.lines()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) {
                continue
            }

            val parts = trimmed.split(":")
            if (parts.size >= 2) {
                val stableId = parts[0].trim()
                val universe = parts[1].trim()
                val params = mutableListOf<ParameterMapping>()

                var i = 2
                while (i + 1 < parts.size) {
                    val paramId = parts[i].trim()
                    val paramName = parts[i + 1].trim()
                    if (paramId.isNotEmpty() && paramName.isNotEmpty()) {
                        params.add(ParameterMapping(paramId = paramId, name = paramName))
                    }
                    i += 2
                }

                entries.add(
                    MappingEntry(
                        stableId = stableId,
                        universe = universe,
                        params = params,
                        rawLine = trimmed
                    )
                )
            }
        }
        return entries
    }

    /**
     * Creates a lookup map from stableId -> MappingEntry
     */
    fun createIdLookup(entries: List<MappingEntry>): Map<String, MappingEntry> {
        return entries.associateBy { it.stableId }
    }

    /**
     * Creates a lookup map from universe -> MappingEntry
     */
    fun createUniverseLookup(entries: List<MappingEntry>): Map<String, MappingEntry> {
        return entries.associateBy { it.universe.lowercase() }
    }
}
