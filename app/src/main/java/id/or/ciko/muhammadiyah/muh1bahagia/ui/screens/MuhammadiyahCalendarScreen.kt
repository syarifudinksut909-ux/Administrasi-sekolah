package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SchoolConfigEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.model.IslamicContent
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.StatusPill
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldAccent
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted
import java.time.YearMonth
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

@Composable
fun MuhammadiyahCalendarScreen(
    schoolConfig: SchoolConfigEntity,
    onBack: () -> Unit
) {
    val today = TimeUtils.todayWib()
    var currentMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var localOffset by remember(schoolConfig.hijriOffsetDays) { mutableIntStateOf(schoolConfig.hijriOffsetDays) }

    val hijriToday = remember(today, localOffset) {
        HijrahDate.from(today.plusDays(localOffset.toLong()))
    }
    val hDay = hijriToday.get(ChronoField.DAY_OF_MONTH)
    val hMonth = hijriToday.get(ChronoField.MONTH_OF_YEAR)
    val hYear = hijriToday.get(ChronoField.YEAR)
    val hMonthName = IslamicContent.hijriMonths.getOrElse(hMonth - 1) { "Hijriah" }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Kalender Muhammadiyah",
                subtitle = "Masehi & Hijriah (Koreksi Tarjih)",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Today Hijri Banner
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Hari Ini (WIB)", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Text(
                        text = "$hDay $hMonthName $hYear H",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = TimeUtils.formatFullDate(today),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(-1, 0, 1).forEach { off ->
                            FilterChip(
                                selected = localOffset == off,
                                onClick = { localOffset = off },
                                label = {
                                    Text(
                                        when (off) {
                                            -1 -> "Offset -1"
                                            1 -> "Offset +1"
                                            else -> "Standar (0)"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Month Grid
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
                        }
                        Text(
                            text = "${TimeUtils.monthNameId(currentMonth.monthValue)} ${currentMonth.year}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Ahd").forEach { d ->
                            Text(
                                text = d,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (d == "Sab" || d == "Ahd") GoldAccent else EmeraldPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))

                    val firstDayOfWeek = currentMonth.atDay(1).dayOfWeek.value // 1=Mon..7=Sun
                    val totalDays = currentMonth.lengthOfMonth()
                    val slots = (firstDayOfWeek - 1) + totalDays
                    val rows = (slots + 6) / 7

                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - (firstDayOfWeek - 1) + 1
                                if (dayNum in 1..totalDays) {
                                    val date = currentMonth.atDay(dayNum)
                                    val hd = HijrahDate.from(date.plusDays(localOffset.toLong()))
                                    val dHijri = hd.get(ChronoField.DAY_OF_MONTH)
                                    val isToday = date == today
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isToday) EmeraldPrimary else Color.Transparent)
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isToday) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "$dHijri",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isToday) Color.White.copy(alpha = 0.85f) else TextMuted
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Islamic Milestones
            Text(
                text = "Hari Besar Islam & Hari Penting Muhammadiyah",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IslamicContent.islamicMilestones.forEach { m ->
                val monthName = IslamicContent.hijriMonths.getOrElse(m.hijriMonth - 1) { "" }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (m.category == "Muhammadiyah") GoldContainer else EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${m.hijriDay}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (m.category == "Muhammadiyah") GoldOnContainer else EmeraldPrimary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("${m.hijriDay} $monthName", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        StatusPill(
                            text = if (m.category == "Muhammadiyah") "Muhammadiyah" else "Islam",
                            containerColor = if (m.category == "Muhammadiyah") GoldContainer else EmeraldContainer,
                            contentColor = if (m.category == "Muhammadiyah") GoldOnContainer else EmeraldPrimary
                        )
                    }
                }
            }
        }
    }
}
