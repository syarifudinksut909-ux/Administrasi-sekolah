package id.or.ciko.muhammadiyah.muh1bahagia.helper

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.R
import java.time.LocalTime
import java.time.ZonedDateTime

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "Sholat"
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""

        ensureChannel(context)

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Waktunya Sholat $prayerName")
            .setContentText("Pukul $prayerTime WIB — Wilayah Kota Cirebon & Sekitarnya. Hayya 'alash shalah.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(soundUri)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(prayerName.hashCode(), notification)

        // Reschedule for tomorrow
        val parts = prayerTime.split(":")
        if (parts.size == 2) {
            val h = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            if (h != null && m != null) {
                PrayerAlarmScheduler.schedulePrayer(context, prayerName, LocalTime.of(h, m), forceTomorrow = true)
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "muh1_prayer_alarm_channel"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"

        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.prayer_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.prayer_channel_desc)
                    enableVibration(true)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }
}

object PrayerAlarmScheduler {

    fun requestCodeFor(prayerName: String): Int = when (prayerName.uppercase()) {
        "SUBUH" -> 1001
        "DZUHUR" -> 1002
        "ASHAR" -> 1003
        "MAGHRIB" -> 1004
        "ISYA" -> 1005
        else -> 1099
    }

    fun schedulePrayer(
        context: Context,
        prayerName: String,
        time: LocalTime,
        forceTomorrow: Boolean = false
    ) {
        PrayerAlarmReceiver.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, prayerName)
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_TIME, time.format(TimeUtils.TIME_HM))
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor(prayerName),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        var trigger: ZonedDateTime = TimeUtils.nowWib()
            .withHour(time.hour)
            .withMinute(time.minute)
            .withSecond(0)
            .withNano(0)

        if (forceTomorrow || !trigger.isAfter(TimeUtils.nowWib())) {
            trigger = trigger.plusDays(1)
        }
        val millis = trigger.toInstant().toEpochMilli()

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            }
        }
    }

    fun cancelPrayer(context: Context, prayerName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor(prayerName),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}
