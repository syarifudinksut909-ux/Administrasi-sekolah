package id.or.ciko.muhammadiyah.muh1bahagia

import android.app.Application
import id.or.ciko.muhammadiyah.muh1bahagia.helper.PrayerAlarmReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class Muh1Application : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        PrayerAlarmReceiver.ensureChannel(this)
        appScope.launch {
            container.repository.ensureSeeded()
        }
    }
}
