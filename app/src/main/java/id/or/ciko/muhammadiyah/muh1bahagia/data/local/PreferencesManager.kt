package id.or.ciko.muhammadiyah.muh1bahagia.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "muh1_preferences")

data class SessionPrefs(
    val loggedInTeacherId: Long = -1L,
    val lastTeacherId: Long = -1L,
    val biometricEnabled: Boolean = false,
    val testingBypassEnabled: Boolean = false,
    val bookmarkSurahNumber: Int = 1,
    val bookmarkSurahName: String = "Al-Fatihah",
    val bookmarkAyahNumber: Int = 1,
    val alarmSubuh: Boolean = true,
    val alarmDzuhur: Boolean = true,
    val alarmAshar: Boolean = true,
    val alarmMaghrib: Boolean = true,
    val alarmIsya: Boolean = true
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LOGGED_IN_TEACHER_ID = longPreferencesKey("logged_in_teacher_id")
        val LAST_TEACHER_ID = longPreferencesKey("last_teacher_id")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val TESTING_BYPASS = booleanPreferencesKey("testing_bypass")
        val BOOKMARK_SURAH_NUM = intPreferencesKey("bookmark_surah_num")
        val BOOKMARK_SURAH_NAME = stringPreferencesKey("bookmark_surah_name")
        val BOOKMARK_AYAH_NUM = intPreferencesKey("bookmark_ayah_num")
        val ALARM_SUBUH = booleanPreferencesKey("alarm_subuh")
        val ALARM_DZUHUR = booleanPreferencesKey("alarm_dzuhur")
        val ALARM_ASHAR = booleanPreferencesKey("alarm_ashar")
        val ALARM_MAGHRIB = booleanPreferencesKey("alarm_maghrib")
        val ALARM_ISYA = booleanPreferencesKey("alarm_isya")
    }

    val prefsFlow: Flow<SessionPrefs> = context.dataStore.data.map { prefs ->
        SessionPrefs(
            loggedInTeacherId = prefs[Keys.LOGGED_IN_TEACHER_ID] ?: -1L,
            lastTeacherId = prefs[Keys.LAST_TEACHER_ID] ?: -1L,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            testingBypassEnabled = prefs[Keys.TESTING_BYPASS] ?: false,
            bookmarkSurahNumber = prefs[Keys.BOOKMARK_SURAH_NUM] ?: 1,
            bookmarkSurahName = prefs[Keys.BOOKMARK_SURAH_NAME] ?: "Al-Fatihah",
            bookmarkAyahNumber = prefs[Keys.BOOKMARK_AYAH_NUM] ?: 1,
            alarmSubuh = prefs[Keys.ALARM_SUBUH] ?: true,
            alarmDzuhur = prefs[Keys.ALARM_DZUHUR] ?: true,
            alarmAshar = prefs[Keys.ALARM_ASHAR] ?: true,
            alarmMaghrib = prefs[Keys.ALARM_MAGHRIB] ?: true,
            alarmIsya = prefs[Keys.ALARM_ISYA] ?: true
        )
    }

    suspend fun saveLoginSession(teacherId: Long, biometricEnabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN_TEACHER_ID] = teacherId
            prefs[Keys.LAST_TEACHER_ID] = teacherId
            prefs[Keys.BIOMETRIC_ENABLED] = biometricEnabled
        }
    }

    suspend fun clearLoginSessionKeepLast() {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN_TEACHER_ID] = -1L
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun setTestingBypass(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TESTING_BYPASS] = enabled
        }
    }

    suspend fun saveQuranBookmark(surahNumber: Int, surahName: String, ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BOOKMARK_SURAH_NUM] = surahNumber
            prefs[Keys.BOOKMARK_SURAH_NAME] = surahName
            prefs[Keys.BOOKMARK_AYAH_NUM] = ayahNumber
        }
    }

    suspend fun setPrayerAlarm(name: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (name.uppercase()) {
                "SUBUH" -> prefs[Keys.ALARM_SUBUH] = enabled
                "DZUHUR" -> prefs[Keys.ALARM_DZUHUR] = enabled
                "ASHAR" -> prefs[Keys.ALARM_ASHAR] = enabled
                "MAGHRIB" -> prefs[Keys.ALARM_MAGHRIB] = enabled
                "ISYA" -> prefs[Keys.ALARM_ISYA] = enabled
            }
        }
    }
}
