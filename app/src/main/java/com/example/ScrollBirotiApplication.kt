package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.local.AppShieldDatabase
import com.example.data.preferences.ShieldPreferencesStore
import com.example.data.repository.ShieldRepository
import com.example.service.NotificationHelper
import com.example.service.SmartNotificationScheduler
import com.example.ui.i18n.AppStringsCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    private val database: AppShieldDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppShieldDatabase::class.java,
            "scroll_biroti_db"
        )
            .addMigrations(AppShieldDatabase.MIGRATION_1_2)
            .build()
    }

    private val preferencesStore: ShieldPreferencesStore by lazy {
        ShieldPreferencesStore(application)
    }

    val shieldRepository: ShieldRepository by lazy {
        ShieldRepository(
            context = application,
            shieldDao = database.shieldDao(),
            preferencesStore = preferencesStore
        )
    }
}

class ScrollBirotiApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannels(this)
        appScope.launch {
            val prefs = container.shieldRepository.prefsFlow.first()
            NotificationHelper.ensureChannels(
                this@ScrollBirotiApplication,
                AppStringsCatalog.forLanguage(prefs.appLanguage)
            )
            if (prefs.notifyDailyReminderEnabled) {
                SmartNotificationScheduler.scheduleDailyTaskReminder(
                    context = this@ScrollBirotiApplication,
                    reminderMinutes = prefs.dailyReminderMinutes
                )
            }
        }
    }
}
