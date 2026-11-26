package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.PreferencesRepository
import com.example.data.ScheduleRepository
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CampusBellApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var scheduleRepository: ScheduleRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferencesRepository = PreferencesRepository(this)
        scheduleRepository = ScheduleRepository(
            context = this,
            dao = database.scheduleDao(),
            preferencesRepository = preferencesRepository
        )
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            val prefs = preferencesRepository.getSnapshot()
            NotificationHelper.createChannels(this@CampusBellApp, prefs)
        }
    }
}
