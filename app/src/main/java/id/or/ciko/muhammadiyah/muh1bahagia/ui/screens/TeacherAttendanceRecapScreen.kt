package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.EmptyStateBox
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.StatusPill
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDanger
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDangerContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherAttendanceRecapScreen(
    user: TeacherEntity,
    attendances: List<AttendanceEntity>,
    onExportPdf: (startDate: String, endDate: String, teacherOnly: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val isPrincipal = user.role == UserRole.KEPALA_SEKOLAH
    val today = TimeUtils.todayWib()
    var startDate by remember { mutableStateOf(today.minusDays(30).toString()) }
    var endDate by remember { mutableStateOf(today.toString()) }
    var teacherOnly by remember { mutableStateOf(!isPrincipal) }
    var showDatePicker by remember { mutableStateOf(false) }

    val filtered = remember(attendances, startDate, endDate, teacherOnly, user.id) {
        attendances.filter {
            it.dateIso in startDate..endDate && (!teacherOnly || it.teacherId == user.id)
        }
    }
    val tepat = filtered.count { it.status == "TEPAT_WAKTU" }
    val telat = filtered.count { it.status == "TERLAMBAT" }
    val pulangCepat = filtered.count { it.status == "PULANG_CEPAT" }
    val totalPoin = filtered.sumOf { it.pointsEarned }

    Scaffold(
        topBar = {
            Muh1TopBar(title = "Rekap Kehadiran Guru", subtitle = "Filter Tanggal & Ekspor PDF", onBack = onBack)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.DateRange, null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Rentang: $startDate s.d $endDate", color = EmeraldPrimary)
                        }
                        if (isPrincipal) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = teacherOnly, onClick = { teacherOnly = true }, label = { Text("Saya Saja") })
                                FilterChip(selected = !teacherOnly, onClick = { teacherOnly = false }, label = { Text("Semua Guru") })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            StatTile("Hadir", "${filtered.size}", EmeraldContainer, EmeraldPrimary, Modifier.weight(1f))
                            StatTile("Tepat", "$tepat", EmeraldContainer, EmeraldPrimary, Modifier.weight(1f))
                            StatTile("Telat", "$telat", StatusDangerContainer, StatusDanger, Modifier.weight(1f))
                            StatTile("P.Cepat", "$pulangCepat", GoldContainer, GoldOnContainer, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Poin: $totalPoin pt", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            Button(
                                onClick = { onExportPdf(startDate, endDate, teacherOnly) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ekspor PDF")
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Default.History,
                        title = "Tidak Ada Data",
                        message = "Belum ada riwayat absen pada rentang tanggal ini."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { a ->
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
                                Text(a.teacherName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${TimeUtils.formatShortDate(a.dateIso)} • ${a.checkInTime ?: "-"} – ${a.checkOutTime ?: "-"} WIB", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                StatusPill(
                                    text = a.status.replace("_", " "),
                                    containerColor = if (a.status == "TERLAMBAT") StatusDangerContainer else EmeraldContainer,
                                    contentColor = if (a.status == "TERLAMBAT") StatusDanger else EmeraldPrimary
                                )
                                Text(
                                    "${if (a.pointsEarned >= 0) "+" else ""}${a.pointsEarned} pt",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (a.pointsEarned >= 0) EmeraldPrimary else StatusDanger
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val s = state.selectedStartDateMillis
                    val e = state.selectedEndDateMillis
                    if (s != null) startDate = Instant.ofEpochMilli(s).atZone(TimeUtils.WIB_ZONE).toLocalDate().toString()
                    if (e != null) endDate = Instant.ofEpochMilli(e).atZone(TimeUtils.WIB_ZONE).toLocalDate().toString()
                    showDatePicker = false
                }) { Text("Terapkan") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DateRangePicker(state = state, modifier = Modifier.padding(8.dp))
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = fg)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}
