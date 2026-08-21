package com.abhii.instaarchive.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [UploadedFileEntity::class], version = 1, exportSchema = false)
abstract class InstaArchiveDatabase : RoomDatabase() {

    abstract fun uploadedFileDao(): UploadedFileDao

    companion object {
        @Volatile
        private var INSTANCE: InstaArchiveDatabase? = null

        fun getDatabase(context: Context): InstaArchiveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InstaArchiveDatabase::class.java,
                    "insta_archive_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
