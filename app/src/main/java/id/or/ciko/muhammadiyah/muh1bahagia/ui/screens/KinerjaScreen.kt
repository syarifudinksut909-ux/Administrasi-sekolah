package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PointLogEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.StatusPill
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldAccent
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDanger
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDangerContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted

@Composable
fun KinerjaScreen(
    user: TeacherEntity,
    teachers: List<TeacherEntity>,
    attendances: List<AttendanceEntity>,
    pointLogs: List<PointLogEntity>
) {
    val isPrincipal = user.role == UserRole.KEPALA_SEKOLAH
    var selectedTab by remember { mutableIntStateOf(0) }

    val myAtt = remember(attendances, user.id) { attendances.filter { it.teacherId == user.id } }
    val myLogs = remember(pointLogs, user.id) { pointLogs.filter { it.teacherId == user.id } }
    val totalPoints = myLogs.sumOf { it.pointsDelta }
    val tepat = myAtt.count { it.status == "TEPAT_WAKTU" }
    val telat = myAtt.count { it.status == "TERLAMBAT" }
    val pulangCepat = myAtt.count { it.status == "PULANG_CEPAT" }
    val onTimePct = if (myAtt.isEmpty()) 100.0 else (tepat.toDouble() / myAtt.size) * 100.0

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Kinerja & Poin Guru",
                subtitle = "Rekap Ketepatan Waktu & Log Poin"
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (isPrincipal) {
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Kinerja Saya") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Monitor Semua Guru") })
                }
            }

            if (selectedTab == 0 || !isPrincipal) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = EmeraldPrimary)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Total Poin Kinerja", style = MaterialTheme.typography.labelMedium, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f))
                                    Text("$totalPoints Poin", style = MaterialTheme.typography.displaySmall, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                                }
                                Surface(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(14.dp)) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("%.0f%%".format(onTimePct), style = MaterialTheme.typography.titleLarge, color = GoldContainer, fontWeight = FontWeight.Bold)
                                        Text("Tepat Waktu", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Grafik Kehadiran Bulanan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val chartData = listOf(
                                    Triple("Tepat Waktu", tepat, EmeraldPrimary),
                                    Triple("Terlambat", telat, StatusDanger),
                                    Triple("Pulang Cepat", pulangCepat, GoldAccent)
                                )
                                val maxVal = (chartData.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                                Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                                    val barW = size.width / (chartData.size * 2f)
                                    chartData.forEachIndexed { idx, (_, count, color) ->
                                        val x = (idx * 2f + 0.5f) * barW
                                        val h = (count.toFloat() / maxVal.toFloat()) * (size.height - 16f)
                                        drawRoundRect(
                                            color = color,
                                            topLeft = Offset(x, size.height - h.coerceAtLeast(6f)),
                                            size = Size(barW, h.coerceAtLeast(6f)),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    chartData.forEach { (lbl, count, color) ->
                                        Text("$lbl ($count)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("Log Riwayat Poin (+10 / -5)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(myLogs, key = { it.id }) { log ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.description, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${TimeUtils.formatShortDate(log.dateIso)} • ${log.timeHm} WIB", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                StatusPill(
                                    text = if (log.pointsDelta >= 0) "+${log.pointsDelta} pt" else "${log.pointsDelta} pt",
                                    containerColor = if (log.pointsDelta >= 0) EmeraldContainer else StatusDangerContainer,
                                    contentColor = if (log.pointsDelta >= 0) EmeraldPrimary else StatusDanger
                                )
                            }
                        }
                    }
                }
            } else {
                // Principal Monitor Semua Guru
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(teachers, key = { it.id }) { t ->
                        val tAtt = attendances.filter { it.teacherId == t.id }
                        val tPts = pointLogs.filter { it.teacherId == t.id }.sumOf { it.pointsDelta }
                        val tLate = tAtt.count { it.status == "TERLAMBAT" }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${t.subject} • Hadir: ${tAtt.size} | Telat: $tLate", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                StatusPill(
                                    text = "$tPts pt",
                                    containerColor = if (tPts >= 0) EmeraldContainer else GoldContainer,
                                    contentColor = if (tPts >= 0) EmeraldPrimary else GoldOnContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
