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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentEntity
import id.or.ciko.muhammadiyah.muh1bahagia.helper.MonthlyStudentStat
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1DropdownField
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.ParentSummonScheduleDialog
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
fun StudentAttendanceScreen(
    students: List<StudentEntity>,
    attendances: List<StudentAttendanceEntity>,
    onSaveSingle: (StudentEntity, String, String) -> Unit,
    onSaveBulk: (String, List<Pair<StudentEntity, String>>) -> Unit,
    computeMonthly: (String) -> Triple<List<MonthlyStudentStat>, Double, Map<Int, Double>>,
    onExportWeeklyPdf: () -> Unit,
    onExportMonthlyPdf: (String) -> Unit,
    onExportSummonPdf: (StudentEntity, String, MonthlyStudentStat, String, String) -> Unit,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Input Harian, 1=Rekap Bulanan & <80%
    var selectedGrade by remember { mutableIntStateOf(7) }
    var bulkMode by remember { mutableStateOf(true) }
    val todayIso = TimeUtils.todayIso()
    val currentMonth = TimeUtils.currentYearMonth()

    val gradeStudents = remember(students, selectedGrade) { students.filter { it.grade == selectedGrade } }
    var selectedStudent by remember(gradeStudents) { mutableStateOf(gradeStudents.firstOrNull()) }
    var singleStatus by remember { mutableStateOf("HADIR") }

    val bulkMap = remember(gradeStudents, attendances) {
        val m = mutableStateMapOf<Long, String>()
        val todayMap = attendances.filter { it.dateIso == todayIso }.associateBy { it.studentId }
        gradeStudents.forEach { s -> m[s.id] = todayMap[s.id]?.status ?: "HADIR" }
        m
    }

    var summonTarget by remember { mutableStateOf<MonthlyStudentStat?>(null) }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Absensi Siswa (Kelas 7–9)",
                subtitle = "52 Siswa • H/I/S/A & Surat Pemanggilan",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            PrimaryTabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Input Harian") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Rekap Bulanan") })
            }

            if (tab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(TimeUtils.formatFullDate(todayIso), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    OutlinedButton(onClick = onExportWeeklyPdf) {
                                        Icon(Icons.Default.PictureAsPdf, null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PDF Pekan", color = EmeraldPrimary)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(7, 8, 9).forEach { g ->
                                        FilterChip(selected = selectedGrade == g, onClick = { selectedGrade = g }, label = { Text("Kls $g") })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = bulkMode, onClick = { bulkMode = true }, label = { Text("Mode Massal") })
                                    FilterChip(selected = !bulkMode, onClick = { bulkMode = false }, label = { Text("Mode Satuan") })
                                }
                            }
                        }
                    }

                    if (!bulkMode) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, OutlineSubtle)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Muh1DropdownField(
                                        label = "Pilih Siswa Kelas $selectedGrade",
                                        selectedText = selectedStudent?.name ?: "-",
                                        options = gradeStudents,
                                        optionLabel = { it.name },
                                        onSelected = { selectedStudent = it }
                                    )
                                    Muh1DropdownField(
                                        label = "Status Kehadiran",
                                        selectedText = singleStatus,
                                        options = listOf("HADIR", "IZIN", "SAKIT", "ALPA"),
                                        optionLabel = { it },
                                        onSelected = { singleStatus = it }
                                    )
                                    Button(
                                        onClick = {
                                            selectedStudent?.let { onSaveSingle(it, todayIso, singleStatus) }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text("Simpan Absensi Satuan") }
                                }
                            }
                        }
                    } else {
                        items(gradeStudents, key = { it.id }) { s ->
                            val st = bulkMap[s.id] ?: "HADIR"
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, OutlineSubtle)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(s.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("HADIR" to "H", "IZIN" to "I", "SAKIT" to "S", "ALPA" to "A").forEach { (code, lbl) ->
                                            FilterChip(
                                                selected = st == code,
                                                onClick = { bulkMap[s.id] = code },
                                                label = { Text(lbl) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = {
                                    onSaveBulk(todayIso, gradeStudents.map { it to (bulkMap[it.id] ?: "HADIR") })
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Simpan Absensi Massal Kelas $selectedGrade (${gradeStudents.size} Siswa)")
                            }
                        }
                    }
                }
            } else {
                val (stats, overall, classAvg) = remember(students, attendances, currentMonth) {
                    computeMonthly(currentMonth)
                }
                val filteredStats = remember(stats, selectedGrade) { stats.filter { it.student.grade == selectedGrade } }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Bulan: ${TimeUtils.formatMonthYear(currentMonth)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Rata-rata 52 Siswa: %.1f%%".format(overall), style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(onClick = { onExportMonthlyPdf(currentMonth) }) {
                                        Icon(Icons.Default.PictureAsPdf, null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PDF", color = EmeraldPrimary)
                                    }
                                }

                                // Compose Canvas Bar Chart per Kelas + Total
                                val bars = listOf(
                                    "Kls 7" to (classAvg[7] ?: 0.0),
                                    "Kls 8" to (classAvg[8] ?: 0.0),
                                    "Kls 9" to (classAvg[9] ?: 0.0),
                                    "Total" to overall
                                )
                                Canvas(modifier = Modifier.fillMaxWidth().height(110.dp).padding(top = 8.dp)) {
                                    val count = bars.size
                                    val barW = (size.width / (count * 2f))
                                    bars.forEachIndexed { idx, (_, pct) ->
                                        val x = (idx * 2f + 0.5f) * barW
                                        val h = ((pct / 100.0) * (size.height - 16f)).toFloat().coerceAtLeast(6f)
                                        drawRoundRect(
                                            color = if (pct < 80.0) StatusDanger else if (idx == 3) GoldAccent else EmeraldPrimary,
                                            topLeft = Offset(x, size.height - h),
                                            size = Size(barW, h),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    bars.forEach { (lbl, pct) ->
                                        Text("$lbl %.0f%%".format(pct), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(7, 8, 9).forEach { g ->
                                FilterChip(selected = selectedGrade == g, onClick = { selectedGrade = g }, label = { Text("Kelas $g") })
                            }
                        }
                    }

                    items(filteredStats, key = { it.student.id }) { st ->
                        val low = st.percentage < 80.0
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (low) StatusDangerContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, if (low) StatusDanger else OutlineSubtle)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(st.student.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    StatusPill(
                                        text = "%.1f%%".format(st.percentage),
                                        containerColor = if (low) StatusDangerContainer else EmeraldContainer,
                                        contentColor = if (low) StatusDanger else EmeraldPrimary
                                    )
                                }
                                Text(
                                    "H:${st.hadir}  I:${st.izin}  S:${st.sakit}  A:${st.alpa}  (Efektif ${st.effectiveDays} hari)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                                if (low) {
                                    Surface(color = StatusDangerContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Warning, null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Kehadiran di bawah 80% — wajib pembinaan orang tua.", style = MaterialTheme.typography.labelSmall, color = StatusDanger)
                                        }
                                    }
                                    Button(
                                        onClick = { summonTarget = st },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Cetak Surat Pemanggilan Orang Tua (PDF)")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    summonTarget?.let { target ->
        ParentSummonScheduleDialog(
            title = "Surat Pemanggilan (Absensi < 80%)",
            studentName = "${target.student.name} (Kelas ${target.student.grade})",
            reasonText = "Persentase kehadiran bulan ${TimeUtils.formatMonthYear(currentMonth)}: %.1f%%.".format(target.percentage),
            onDismiss = { summonTarget = null },
            onConfirm = { date, time ->
                onExportSummonPdf(target.student, currentMonth, target, date, time)
                summonTarget = null
            }
        )
    }
}
