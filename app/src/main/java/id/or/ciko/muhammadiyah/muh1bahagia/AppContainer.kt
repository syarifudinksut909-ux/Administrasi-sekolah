package id.or.ciko.muhammadiyah.muh1bahagia

import android.content.Context
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AppDatabase
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PreferencesManager
import id.or.ciko.muhammadiyah.muh1bahagia.data.repository.Muh1Repository
import id.or.ciko.muhammadiyah.muh1bahagia.data.repository.QuranRepository
import id.or.ciko.muhammadiyah.muh1bahagia.helper.LocationHelper

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase = AppDatabase.getInstance(appContext)
    val preferencesManager: PreferencesManager = PreferencesManager(appContext)
    val repository: Muh1Repository = Muh1Repository(database, preferencesManager)
    val quranRepository: QuranRepository = QuranRepository(database.cachedSurahDao())
    val locationHelper: LocationHelper = LocationHelper(appContext)
}
