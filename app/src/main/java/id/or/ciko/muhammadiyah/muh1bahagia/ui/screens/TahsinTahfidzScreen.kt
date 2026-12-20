package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TahsinTahfidzEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.model.IslamicContent
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.EmptyStateBox
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1DropdownField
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

@Composable
fun TahsinTahfidzScreen(
    students: List<StudentEntity>,
    records: List<TahsinTahfidzEntity>,
    onSave: (StudentEntity, String, String, String, String, String, String, String) -> Unit,
    onExportWeeklyPdf: () -> Unit,
    onBack: () -> Unit
) {
    var selectedGrade by remember { mutableIntStateOf(7) }
    val filteredStudents = remember(students, selectedGrade) { students.filter { it.grade == selectedGrade } }
    var selectedStudent by remember(filteredStudents) { mutableStateOf(filteredStudents.firstOrNull()) }

    var category by remember { mutableStateOf("TAHFIDZ") }
    var selectedSurah by remember { mutableStateOf("An-Naba'") }
    var selectedBook by remember { mutableStateOf("Iqro 1") }
    var detailRange by remember { mutableStateOf("Ayat 1–10") }
    var memoType by remember { mutableStateOf("Hafalan Baru") }
    var status by remember { mutableStateOf("Lancar") }
    var notes by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(TimeUtils.todayIso()) }

    val weekDays = remember { TimeUtils.getWeekMondayToFriday(TimeUtils.todayWib()) }
    val weekLabel = "${TimeUtils.formatShortDate(weekDays.first().toString())} – ${TimeUtils.formatShortDate(weekDays.last().toString())}"

    val weeklyRecords = remember(records, weekDays) {
        val start = weekDays.first().toString()
        val end = weekDays.last().toString()
        records.filter { it.dateIso in start..end }
    }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Tahsin & Tahfidz",
                subtitle = "Setoran Siswa & Rekap Mingguan Jum'at",
                onBack = onBack
            )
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Input Setoran Siswa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(7, 8, 9).forEach { g ->
                                FilterChip(
                                    selected = selectedGrade == g,
                                    onClick = { selectedGrade = g },
                                    label = { Text("Kelas $g") }
                                )
                            }
                        }
                        Muh1DropdownField(
                            label = "Pilih Siswa Kelas $selectedGrade (${filteredStudents.size} siswa)",
                            selectedText = selectedStudent?.name ?: "-",
                            options = filteredStudents,
                            optionLabel = { it.name },
                            onSelected = { selectedStudent = it }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = category == "TAHFIDZ", onClick = { category = "TAHFIDZ"; detailRange = "Ayat 1–10" }, label = { Text("Tahfidz") })
                            FilterChip(selected = category == "TAHSIN", onClick = { category = "TAHSIN"; detailRange = "Hal 1 baris 1–5" }, label = { Text("Tahsin") })
                        }

                        if (category == "TAHFIDZ") {
                            Muh1DropdownField(
                                label = "Pilih Surah (114 Surah)",
                                selectedText = selectedSurah,
                                options = IslamicContent.offlineSurahNames,
                                optionLabel = { it },
                                onSelected = { selectedSurah = it }
                            )
                            Muh1DropdownField(
                                label = "Tipe Setoran",
                                selectedText = memoType,
                                options = listOf("Hafalan Baru", "Murojaah"),
                                optionLabel = { it },
                                onSelected = { memoType = it }
                            )
                        } else {
                            Muh1DropdownField(
                                label = "Jilid / Mushaf",
                                selectedText = selectedBook,
                                options = listOf("Iqro 1", "Iqro 2", "Iqro 3", "Iqro 4", "Iqro 5", "Iqro 6", "Al-Qur'an"),
                                optionLabel = { it },
                                onSelected = { selectedBook = it }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = detailRange,
                                onValueChange = { detailRange = it },
                                label = { Text(if (category == "TAHFIDZ") "Rentang Ayat" else "Halaman / Baris") },
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = dateIso,
                                onValueChange = { dateIso = it },
                                label = { Text("Tanggal") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Muh1DropdownField(
                            label = "Status Capaian",
                            selectedText = status,
                            options = listOf("Lancar", "Kurang Lancar", "Mengulang"),
                            optionLabel = { it },
                            onSelected = { status = it }
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Catatan Makhraj / Tajwid") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val st = selectedStudent ?: return@Button
                                onSave(
                                    st,
                                    dateIso,
                                    category,
                                    if (category == "TAHFIDZ") selectedSurah else selectedBook,
                                    detailRange,
                                    if (category == "TAHFIDZ") memoType else "Tahsin",
                                    status,
                                    notes
                                )
                                notes = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Simpan Setoran")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rekap Pekan Ini (Senin–Jum'at)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            Text("$weekLabel • ${weeklyRecords.size} setoran", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                        }
                        OutlinedButton(onClick = onExportWeeklyPdf, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.PictureAsPdf, null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", color = EmeraldPrimary)
                        }
                    }
                }
            }

            if (records.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Default.MenuBook,
                        title = "Belum Ada Setoran",
                        message = "Catat setoran Tahsin atau Tahfidz siswa melalui formulir di atas."
                    )
                }
            } else {
                items(records, key = { it.id }) { r ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${r.studentName} (Kls ${r.grade})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                StatusPill(
                                    text = r.status,
                                    containerColor = when (r.status) {
                                        "Lancar" -> EmeraldContainer
                                        "Kurang Lancar" -> GoldContainer
                                        else -> StatusDangerContainer
                                    },
                                    contentColor = when (r.status) {
                                        "Lancar" -> EmeraldPrimary
                                        "Kurang Lancar" -> GoldOnContainer
                                        else -> StatusDanger
                                    }
                                )
                            }
                            Text("${r.category} • ${r.surahOrBook} (${r.detailRange}) • ${r.memorizationType}", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                            if (r.notes.isNotBlank()) Text(r.notes, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Text("${TimeUtils.formatShortDate(r.dateIso)} • Penyimak: ${r.teacherName}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}
