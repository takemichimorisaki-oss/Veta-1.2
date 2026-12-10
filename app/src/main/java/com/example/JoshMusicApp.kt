package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.LocalMediaRepository
import com.example.data.local.PreferencesRepository
import com.example.data.remote.StreamingRepository
import com.example.player.AudioEngineController

class AppContainer(application: Application) {
    private val database = AppDatabase.getInstance(application)
    val preferencesRepository = PreferencesRepository(application)
    val localMediaRepository = LocalMediaRepository(application, database.musicDao())
    val streamingRepository = StreamingRepository(application, localMediaRepository)
    val audioEngineController = AudioEngineController(application, localMediaRepository, preferencesRepository)
}

class JoshMusicApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
