package com.abhii.instaarchive.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UploadedFileDao {

    @Query("SELECT * FROM uploaded_files ORDER BY uploadedAt DESC")
    fun getAllFiles(): Flow<List<UploadedFileEntity>>

    @Query("SELECT * FROM uploaded_files WHERE id = :id LIMIT 1")
    suspend fun getFileById(id: String): UploadedFileEntity?

    @Query("SELECT * FROM uploaded_files WHERE type = :type ORDER BY uploadedAt DESC LIMIT 1")
    suspend fun getLatestFileByType(type: String): UploadedFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: UploadedFileEntity)

    @Query("DELETE FROM uploaded_files WHERE id = :id")
    suspend fun deleteFileById(id: String)

    @Query("DELETE FROM uploaded_files")
    suspend fun clearAllFiles()
}
