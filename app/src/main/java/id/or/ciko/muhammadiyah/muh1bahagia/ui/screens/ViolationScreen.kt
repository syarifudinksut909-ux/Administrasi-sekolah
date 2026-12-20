package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentViolationEntity
import id.or.ciko.muhammadiyah.muh1bahagia.helper.ImageStorageHelper
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.EmptyStateBox
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1DropdownField
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.ParentSummonScheduleDialog
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.StatusPill
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDanger
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDangerContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted
import java.io.File

@Composable
fun ViolationScreen(
    students: List<StudentEntity>,
    violations: List<StudentViolationEntity>,
    onSaveViolation: (StudentEntity, String, String, String?) -> Unit,
    onExportSummonPdf: (StudentEntity, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val today = TimeUtils.todayWib()
    val dayAuto = TimeUtils.dayNameId(today)
    val monthAuto = TimeUtils.monthNameId(today.monthValue)

    var selectedGrade by remember { mutableIntStateOf(7) }
    val filteredStudents = remember(students, selectedGrade) { students.filter { it.grade == selectedGrade } }
    var selectedStudent by remember(filteredStudents) { mutableStateOf(filteredStudents.firstOrNull()) }

    val types = listOf(
        "Terlambat", "Atribut/Seragam", "Mengganggu Kelas",
        "Tidak Mengerjakan Tugas", "Etika/Bahasa", "Lainnya"
    )
    var violationType by remember { mutableStateOf(types.first()) }
    var chronology by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var summonTarget by remember { mutableStateOf<Pair<StudentEntity, Int>?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            photoPath = ImageStorageHelper.compressAndSaveEvidence(context, uri, "pelanggaran")
        }
    }

    val countsByStudent = remember(violations) { violations.groupingBy { it.studentId }.eachCount() }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Pelanggaran Siswa",
                subtitle = "Tanggal Otomatis WIB • Batas 5 Kali",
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
                        Text("Catat Pelanggaran Baru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = dayAuto, onValueChange = {}, readOnly = true, enabled = false, label = { Text("Hari (Otomatis)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = today.toString(), onValueChange = {}, readOnly = true, enabled = false, label = { Text("Tanggal (WIB)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = monthAuto, onValueChange = {}, readOnly = true, enabled = false, label = { Text("Bulan") }, modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(7, 8, 9).forEach { g ->
                                FilterChip(selected = selectedGrade == g, onClick = { selectedGrade = g }, label = { Text("Kelas $g") })
                            }
                        }
                        Muh1DropdownField(
                            label = "Pilih Siswa Kelas $selectedGrade",
                            selectedText = selectedStudent?.name ?: "-",
                            options = filteredStudents,
                            optionLabel = { "${it.name} (${countsByStudent[it.id] ?: 0}/5)" },
                            onSelected = { selectedStudent = it }
                        )
                        Muh1DropdownField(
                            label = "Jenis Pelanggaran",
                            selectedText = violationType,
                            options = types,
                            optionLabel = { it },
                            onSelected = { violationType = it }
                        )
                        OutlinedTextField(
                            value = chronology,
                            onValueChange = { chronology = it },
                            label = { Text("Kronologi Kejadian") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (photoPath == null) "Lampirkan Foto (Opsional)" else "Foto Terlampir — Ganti")
                        }
                        photoPath?.let { p ->
                            if (File(p).exists()) {
                                AsyncImage(
                                    model = File(p),
                                    contentDescription = "Bukti pelanggaran",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val st = selectedStudent ?: return@Button
                                onSaveViolation(st, violationType, chronology.ifBlank { violationType }, photoPath)
                                chronology = ""
                                photoPath = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Simpan Catatan Pelanggaran")
                        }
                    }
                }
            }

            // Highlight students reaching 5/5
            val criticalStudents = students.filter { (countsByStudent[it.id] ?: 0) >= 5 }
            if (criticalStudents.isNotEmpty()) {
                items(criticalStudents, key = { "crit_${it.id}" }) { st ->
                    val count = countsByStudent[st.id] ?: 0
                    Surface(
                        color = StatusDangerContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StatusDanger),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, null, tint = StatusDanger)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${st.name} (Kls ${st.grade}) — $count/5 Pelanggaran!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusDanger
                                )
                            }
                            Button(
                                onClick = { summonTarget = st to count },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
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

            if (violations.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Default.ReportProblem,
                        title = "Belum Ada Catatan Pelanggaran",
                        message = "Semua siswa tertib. Riwayat pelanggaran akan muncul di sini."
                    )
                }
            } else {
                items(violations, key = { it.id }) { v ->
                    val cnt = countsByStudent[v.studentId] ?: 1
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
                                Text("${v.studentName} (Kls ${v.grade})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                StatusPill(
                                    text = "$cnt/5",
                                    containerColor = if (cnt >= 5) StatusDangerContainer else GoldContainer,
                                    contentColor = if (cnt >= 5) StatusDanger else GoldOnContainer
                                )
                            }
                            Text("${v.violationType} • ${v.dayName}, ${v.dateIso} (${v.monthName})", style = MaterialTheme.typography.bodySmall, color = StatusDanger)
                            Text(v.chronology, style = MaterialTheme.typography.bodyMedium)
                            Text("Pelapor: ${v.reportedByName}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
        }
    }

    summonTarget?.let { (st, cnt) ->
        ParentSummonScheduleDialog(
            title = "Surat Pemanggilan ($cnt/5 Pelanggaran)",
            studentName = "${st.name} (Kelas ${st.grade})",
            reasonText = "Siswa telah mencapai batas $cnt/5 catatan pelanggaran tata tertib.",
            onDismiss = { summonTarget = null },
            onConfirm = { date, time ->
                onExportSummonPdf(st, date, time)
                summonTarget = null
            }
        )
    }
}
