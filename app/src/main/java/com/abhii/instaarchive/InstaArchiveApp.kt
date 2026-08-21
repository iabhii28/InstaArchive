package com.abhii.instaarchive

import android.app.Application
import com.abhii.instaarchive.data.database.InstaArchiveDatabase
import com.abhii.instaarchive.data.datastore.UserPreferencesRepository

class InstaArchiveApp : Application() {

    lateinit var database: InstaArchiveDatabase
        private set

    lateinit var userPreferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = InstaArchiveDatabase.getDatabase(this)
        userPreferencesRepository = UserPreferencesRepository(this)
    }

    companion object {
        lateinit var instance: InstaArchiveApp
            private set
    }
}
