package com.abhii.instaarchive.data.repository

import android.content.Context
import android.net.Uri
import com.abhii.instaarchive.data.database.UploadedFileDao
import com.abhii.instaarchive.data.database.UploadedFileEntity
import com.abhii.instaarchive.data.parser.IdNameMappingParser
import com.abhii.instaarchive.data.parser.JsonToolkit
import com.abhii.instaarchive.data.parser.McOverridesParser
import com.abhii.instaarchive.domain.model.FileType
import com.abhii.instaarchive.domain.model.MappingEntry
import com.abhii.instaarchive.domain.model.UploadedFileRecord
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale
import java.util.UUID

class BackupRepository(
    private val context: Context,
    private val uploadedFileDao: UploadedFileDao
) {

    val uploadedFiles: Flow<List<UploadedFileRecord>> = uploadedFileDao.getAllFiles()
        .map { list -> list.map { it.toDomain() } }

    private var cachedMappingEntries: List<MappingEntry>? = null

    suspend fun importFile(uri: Uri, fileName: String, fileType: FileType): UploadedFileRecord = withContext(Dispatchers.IO) {
        if (fileType == FileType.ID_MAPPING) {
            if (!fileName.equals("id_name_mapping.json", ignoreCase = true)) {
                throw IllegalArgumentException("Please select id_name_mapping.json.")
            }
        }

        val content = readUriText(uri)
        
        // JSON Validation
        try {
            JsonParser.parseString(content)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid JSON file.")
        }

        val sizeBytes = content.toByteArray().size.toLong()

        val formattedSize = when {
            sizeBytes < 1024 -> "$sizeBytes B"
            sizeBytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", sizeBytes / 1024.0)
            else -> String.format(Locale.US, "%.2f MB", sizeBytes / (1024.0 * 1024.0))
        }

        val entriesCount = when (fileType) {
            FileType.BACKUP_JSON -> {
                val parsed = McOverridesParser.extractOverrides(content)
                parsed.size
            }
            FileType.ID_MAPPING -> {
                val mappings = IdNameMappingParser.parseMapping(content)
                cachedMappingEntries = mappings
                mappings.size
            }
            FileType.ZIP -> 0
        }

        val record = UploadedFileRecord(
            id = UUID.randomUUID().toString(),
            name = fileName,
            type = fileType,
            sizeBytes = sizeBytes,
            sizeFormatted = formattedSize,
            entriesCount = entriesCount,
            uploadedAt = System.currentTimeMillis(),
            status = "Imported successfully",
            rawContent = content
        )

        uploadedFileDao.insertFile(UploadedFileEntity.fromDomain(record))
        record
    }

    suspend fun importRawContent(content: String, fileName: String, fileType: FileType): UploadedFileRecord = withContext(Dispatchers.IO) {
        val sizeBytes = content.toByteArray().size.toLong()

        val formattedSize = when {
            sizeBytes < 1024 -> "$sizeBytes B"
            sizeBytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", sizeBytes / 1024.0)
            else -> String.format(Locale.US, "%.2f MB", sizeBytes / (1024.0 * 1024.0))
        }

        val entriesCount = when (fileType) {
            FileType.BACKUP_JSON -> {
                val parsed = McOverridesParser.extractOverrides(content)
                parsed.size
            }
            FileType.ID_MAPPING -> {
                val mappings = IdNameMappingParser.parseMapping(content)
                cachedMappingEntries = mappings
                mappings.size
            }
            FileType.ZIP -> 0
        }

        val record = UploadedFileRecord(
            id = UUID.randomUUID().toString(),
            name = fileName,
            type = fileType,
            sizeBytes = sizeBytes,
            sizeFormatted = formattedSize,
            entriesCount = entriesCount,
            uploadedAt = System.currentTimeMillis(),
            status = "Imported successfully",
            rawContent = content
        )

        uploadedFileDao.insertFile(UploadedFileEntity.fromDomain(record))
        record
    }

    suspend fun deleteFile(id: String) = withContext(Dispatchers.IO) {
        uploadedFileDao.deleteFileById(id)
    }

    suspend fun clearAllFiles() = withContext(Dispatchers.IO) {
        uploadedFileDao.clearAllFiles()
        cachedMappingEntries = null
    }

    suspend fun getLatestBackup(): UploadedFileRecord? = withContext(Dispatchers.IO) {
        uploadedFileDao.getLatestFileByType(FileType.BACKUP_JSON.name)?.toDomain()
    }

    suspend fun getLatestMapping(): List<MappingEntry> = withContext(Dispatchers.IO) {
        cachedMappingEntries?.let { return@withContext it }
        val mappingFile = uploadedFileDao.getLatestFileByType(FileType.ID_MAPPING.name)
        if (mappingFile != null) {
            val parsed = IdNameMappingParser.parseMapping(mappingFile.rawContent)
            cachedMappingEntries = parsed
            parsed
        } else {
            emptyList()
        }
    }

    private fun readUriText(uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).use { reader ->
                reader.readText()
            }
        } ?: ""
    }

    fun getAppCacheSizeBytes(): Long {
        return try {
            val cacheDir = context.cacheDir
            getFolderSize(cacheDir)
        } catch (e: Exception) {
            0L
        }
    }

    fun clearAppCache(): Boolean {
        return try {
            context.cacheDir.deleteRecursively()
        } catch (e: Exception) {
            false
        }
    }

    private fun getFolderSize(dir: java.io.File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var size: Long = 0
        for (file in dir.listFiles() ?: emptyArray()) {
            size += if (file.isDirectory) getFolderSize(file) else file.length()
        }
        return size
    }
}
