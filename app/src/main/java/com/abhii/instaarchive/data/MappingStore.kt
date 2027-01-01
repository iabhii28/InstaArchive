package com.abhii.instaarchive.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object MappingStore {
    private const val PREFS_NAME = "insta_archive_mapping"
    private const val CONTENT_FILE = "active_mapping_content.txt"

    suspend fun getActiveMapping(context: Context): ActiveMappingState? =
        withContext(Dispatchers.IO) {
            try {
                val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val id = prefs.getString("id", null) ?: return@withContext null
                val name = prefs.getString("name", null) ?: return@withContext null
                val file = File(context.filesDir, CONTENT_FILE)
                if (!file.exists()) return@withContext null
                val raw = file.readText(Charsets.UTF_8)
                if (raw.isEmpty()) return@withContext null
                ActiveMappingState(
                    id = id,
                    name = name,
                    rawContent = raw,
                    entriesCount = prefs.getInt("entriesCount", 0),
                    paramsCount = prefs.getInt("paramsCount", 0),
                    sizeBytes = prefs.getInt("sizeBytes", raw.toByteArray(Charsets.UTF_8).size),
                    source = prefs.getString("source", "remote") ?: "remote",
                    downloadedAt = prefs.getLong("downloadedAt", 0L)
                )
            } catch (_: Exception) {
                null
            }
        }

    suspend fun saveActiveMapping(context: Context, state: ActiveMappingState) =
        withContext(Dispatchers.IO) {
            val file = File(context.filesDir, CONTENT_FILE)
            file.writeText(state.rawContent, Charsets.UTF_8)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("id", state.id)
                .putString("name", state.name)
                .putInt("entriesCount", state.entriesCount)
                .putInt("paramsCount", state.paramsCount)
                .putInt("sizeBytes", state.sizeBytes)
                .putString("source", state.source)
                .putLong("downloadedAt", state.downloadedAt)
                .apply()
        }

    suspend fun clearActiveMapping(context: Context) = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, CONTENT_FILE)
        if (file.exists()) file.delete()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
