package hu.bme.aut.android.xpedicio

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import hu.bme.aut.android.xpedicio.data.SettingsRepository
import hu.bme.aut.android.xpedicio.notification.NagScheduler
import hu.bme.aut.android.xpedicio.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Sets up Hilt, the notification channels and the next sadistic mode taunt at process start. */
@HiltAndroidApp
class XPedicioApplication : Application() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var nagScheduler: NagScheduler

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannel()
        // Re-plans the next sadistic mode taunt, in case its alarm was lost, e.g. to a force stop.
        scope.launch {
            if (settingsRepository.sadisticMode()) nagScheduler.scheduleNext()
        }
    }
}
