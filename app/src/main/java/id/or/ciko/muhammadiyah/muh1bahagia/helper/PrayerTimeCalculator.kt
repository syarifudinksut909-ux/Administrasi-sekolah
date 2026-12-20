package id.or.ciko.muhammadiyah.muh1bahagia.helper

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerSchedule(
    val date: LocalDate,
    val imsak: LocalTime,
    val subuh: LocalTime,
    val syuruq: LocalTime,
    val dzuhur: LocalTime,
    val ashar: LocalTime,
    val maghrib: LocalTime,
    val isya: LocalTime
) {
    fun toOrderedEntries(): List<Pair<String, LocalTime>> = listOf(
        "Subuh" to subuh,
        "Dzuhur" to dzuhur,
        "Ashar" to ashar,
        "Maghrib" to maghrib,
        "Isya" to isya
    )

    fun nextPrayer(now: ZonedDateTime = TimeUtils.nowWib()): Pair<String, LocalTime> {
        val t = now.toLocalTime()
        return toOrderedEntries().firstOrNull { it.second.isAfter(t) } ?: ("Subuh" to subuh)
    }

    fun countdownToNext(now: ZonedDateTime = TimeUtils.nowWib()): String {
        val (_, target) = nextPrayer(now)
        val nowSec = now.toLocalTime().toSecondOfDay()
        var diff = target.toSecondOfDay() - nowSec
        if (diff <= 0) diff += 86400
        val h = diff / 3600
        val m = (diff % 3600) / 60
        val s = diff % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }
}

object PrayerTimeCalculator {

    // Parameter Hisab Muhammadiyah: Subuh -18° / -20° (Munas Tarjih 2021 menetapkan -18°), Isya -18°
    private const val SUBUH_ANGLE = 18.0
    private const val ISYA_ANGLE = 18.0
    private const val TIMEZONE_OFFSET_WIB = 7.0

    fun calculate(
        date: LocalDate = TimeUtils.todayWib(),
        latitude: Double = -6.716102,
        longitude: Double = 108.556718,
        subuhOffsetMin: Int = 2,
        dzuhurOffsetMin: Int = 2,
        asharOffsetMin: Int = 2,
        maghribOffsetMin: Int = 2,
        isyaOffsetMin: Int = 2
    ): PrayerSchedule {
        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd)

        val dhuhr = fixHour(12.0 + TIMEZONE_OFFSET_WIB - longitude / 15.0 - eqTime)
        val subuh = dhuhr - hourAngle(SUBUH_ANGLE, latitude, decl)
        val sunrise = dhuhr - hourAngle(0.833, latitude, decl)
        val ashar = dhuhr + asrFactorAngle(1.0, latitude, decl)
        val maghrib = dhuhr + hourAngle(0.833, latitude, decl)
        val isya = dhuhr + hourAngle(ISYA_ANGLE, latitude, decl)

        val subuhTime = hoursToLocalTime(subuh).plusMinutes(subuhOffsetMin.toLong())
        val syuruqTime = hoursToLocalTime(sunrise)
        val dzuhurTime = hoursToLocalTime(dhuhr).plusMinutes(dzuhurOffsetMin.toLong())
        val asharTime = hoursToLocalTime(ashar).plusMinutes(asharOffsetMin.toLong())
        val maghribTime = hoursToLocalTime(maghrib).plusMinutes(maghribOffsetMin.toLong())
        val isyaTime = hoursToLocalTime(isya).plusMinutes(isyaOffsetMin.toLong())
        val imsakTime = subuhTime.minusMinutes(10)

        return PrayerSchedule(
            date = date,
            imsak = imsakTime,
            subuh = subuhTime,
            syuruq = syuruqTime,
            dzuhur = dzuhurTime,
            ashar = asharTime,
            maghrib = maghribTime,
            isya = isyaTime
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan(cosDeg(e) * tanDeg(l))) / 15.0
        var raFixed = fixHour(ra)
        val lq = q / 15.0
        if (abs(raFixed - lq) > 12) {
            raFixed += if (raFixed < lq) 12 else -12
        }
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        val eqTime = (q / 15.0) - raFixed
        return decl to eqTime
    }

    private fun hourAngle(angle: Double, lat: Double, decl: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val denom = cosDeg(lat) * cosDeg(decl)
        val ratio = (numerator / denom).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun asrFactorAngle(factor: Double, lat: Double, decl: Double): Double {
        val angle = -Math.toDegrees(atan(1.0 / (factor + tanDeg(abs(lat - decl)))))
        return hourAngle(angle, lat, decl)
    }

    private fun hoursToLocalTime(hours: Double): LocalTime {
        val fixed = fixHour(hours)
        val totalMin = (fixed * 60.0 + 0.5).toInt()
        val h = (totalMin / 60) % 24
        val m = totalMin % 60
        return LocalTime.of(h, m)
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))
    private fun tanDeg(deg: Double) = tan(Math.toRadians(deg))

    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(a: Double): Double {
        val r = a - 24.0 * floor(a / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
