package id.or.ciko.muhammadiyah.muh1bahagia.helper

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object TimeUtils {
    val WIB_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")
    val ID_LOCALE: Locale = Locale.forLanguageTag("id-ID")

    val DATE_ISO: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    val TIME_HM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", ID_LOCALE)
    val TIME_HMS: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", ID_LOCALE)
    val DATE_FULL: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID_LOCALE)
    val DATE_SHORT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", ID_LOCALE)
    val MONTH_YEAR: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", ID_LOCALE)

    fun nowWib(): ZonedDateTime = ZonedDateTime.now(WIB_ZONE)
    fun todayWib(): LocalDate = LocalDate.now(WIB_ZONE)
    fun currentTimeWib(): LocalTime = LocalTime.now(WIB_ZONE)

    fun todayIso(): String = todayWib().format(DATE_ISO)
    fun currentTimeHm(): String = currentTimeWib().format(TIME_HM)
    fun currentYearMonth(): String = YearMonth.from(todayWib()).toString()

    fun formatFullDate(date: LocalDate): String = date.format(DATE_FULL)
    fun formatFullDate(isoDate: String): String {
        return runCatching { LocalDate.parse(isoDate).format(DATE_FULL) }.getOrDefault(isoDate)
    }

    fun formatShortDate(isoDate: String): String {
        return runCatching { LocalDate.parse(isoDate).format(DATE_SHORT) }.getOrDefault(isoDate)
    }

    fun dayNameId(date: LocalDate): String {
        return date.dayOfWeek.getDisplayName(TextStyle.FULL, ID_LOCALE)
            .replaceFirstChar { it.uppercaseChar() }
    }

    fun monthNameId(month: Int): String {
        val months = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        return months.getOrElse(month - 1) { "Januari" }
    }

    fun formatMonthYear(yearMonth: String): String {
        return runCatching {
            val ym = YearMonth.parse(yearMonth)
            "${monthNameId(ym.monthValue)} ${ym.year}"
        }.getOrDefault(yearMonth)
    }

    fun isSchoolDay(date: LocalDate = todayWib()): Boolean {
        return date.dayOfWeek != DayOfWeek.SATURDAY && date.dayOfWeek != DayOfWeek.SUNDAY
    }

    fun isWithinOperationalHours(
        time: LocalTime = currentTimeWib(),
        openTimeStr: String = "06:45",
        closeTimeStr: String = "16:00"
    ): Boolean {
        val open = runCatching { LocalTime.parse(openTimeStr) }.getOrDefault(LocalTime.of(6, 45))
        val close = runCatching { LocalTime.parse(closeTimeStr) }.getOrDefault(LocalTime.of(16, 0))
        return !time.isBefore(open) && !time.isAfter(close)
    }

    fun getWeekMondayToFriday(referenceDate: LocalDate = todayWib()): List<LocalDate> {
        val monday = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return (0L..4L).map { monday.plusDays(it) }
    }

    fun countEffectiveSchoolDaysInMonth(yearMonth: String): Int {
        val ym = runCatching { YearMonth.parse(yearMonth) }.getOrDefault(YearMonth.from(todayWib()))
        var count = 0
        for (day in 1..ym.lengthOfMonth()) {
            val date = ym.atDay(day)
            if (isSchoolDay(date)) count++
        }
        return count.coerceAtLeast(1)
    }

    fun formatCurrencyIdr(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        val absStr = kotlin.math.abs(amount).toString()
        val formatted = absStr.reversed().chunked(3).joinToString(".").reversed()
        return "${sign}Rp $formatted"
    }

    fun greetingWib(): String {
        val hour = currentTimeWib().hour
        return when (hour) {
            in 4..10 -> "Assalamu'alaikum, Selamat Pagi"
            in 11..14 -> "Assalamu'alaikum, Selamat Siang"
            in 15..17 -> "Assalamu'alaikum, Selamat Sore"
            else -> "Assalamu'alaikum, Selamat Malam"
        }
    }
}
