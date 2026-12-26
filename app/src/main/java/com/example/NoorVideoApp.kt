package com.example

import android.app.Application
import com.example.data.local.NoorDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.model.EncoderCapabilities
import com.example.data.repository.NoorRepository
import com.example.video.EncoderCapabilitiesDetector
import com.example.video.VideoExportEngine

class AppContainer(application: Application) {
    val database: NoorDatabase = NoorDatabase.getInstance(application)
    val settingsStore: SettingsDataStore = SettingsDataStore(application)
    val repository: NoorRepository = NoorRepository(
        context = application,
        dao = database.noorDao(),
        settingsStore = settingsStore
    )
    val exportEngine: VideoExportEngine = VideoExportEngine(application)
    val encoderCapabilities: EncoderCapabilities = EncoderCapabilitiesDetector.detect()
}

class NoorVideoApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
