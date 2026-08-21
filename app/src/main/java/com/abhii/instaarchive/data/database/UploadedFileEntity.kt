package com.abhii.instaarchive.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.abhii.instaarchive.domain.model.FileType
import com.abhii.instaarchive.domain.model.UploadedFileRecord

@Entity(tableName = "uploaded_files")
data class UploadedFileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "BACKUP_JSON", "ID_MAPPING", "ZIP"
    val sizeBytes: Long,
    val sizeFormatted: String,
    val entriesCount: Int,
    val uploadedAt: Long,
    val status: String,
    val rawContent: String
) {
    fun toDomain(): UploadedFileRecord {
        val fileType = try {
            FileType.valueOf(type)
        } catch (e: Exception) {
            FileType.BACKUP_JSON
        }
        return UploadedFileRecord(
            id = id,
            name = name,
            type = fileType,
            sizeBytes = sizeBytes,
            sizeFormatted = sizeFormatted,
            entriesCount = entriesCount,
            uploadedAt = uploadedAt,
            status = status,
            rawContent = rawContent
        )
    }

    companion object {
        fun fromDomain(domain: UploadedFileRecord): UploadedFileEntity {
            return UploadedFileEntity(
                id = domain.id,
                name = domain.name,
                type = domain.type.name,
                sizeBytes = domain.sizeBytes,
                sizeFormatted = domain.sizeFormatted,
                entriesCount = domain.entriesCount,
                uploadedAt = domain.uploadedAt,
                status = domain.status,
                rawContent = domain.rawContent
            )
        }
    }
}
