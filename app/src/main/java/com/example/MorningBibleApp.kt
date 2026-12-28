package com.example

import android.app.Application
import com.example.data.MorningBibleRepository
import com.example.data.db.MorningBibleDatabase
import com.example.data.importer.BibleImporter
import com.example.data.prefs.AppPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MorningBibleApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: MorningBibleDatabase by lazy {
        MorningBibleDatabase.getInstance(this)
    }

    val repository: MorningBibleRepository by lazy {
        MorningBibleRepository(database.bibleDao())
    }

    val preferencesRepository: AppPreferencesRepository by lazy {
        AppPreferencesRepository(this)
    }

    val bibleImporter: BibleImporter by lazy {
        BibleImporter(this, database.bibleDao())
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            database.ensureSeeded()
        }
    }
}
