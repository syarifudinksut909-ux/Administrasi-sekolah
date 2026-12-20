package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentExitPermitEntity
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
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusInfo
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusInfoContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted

@Composable
fun StudentExitPermitScreen(
    students: List<StudentEntity>,
    permits: List<StudentExitPermitEntity>,
    onSavePermit: (StudentEntity, String, String) -> Unit,
    onMarkReturned: (StudentExitPermitEntity) -> Unit,
    onMarkWentHome: (StudentExitPermitEntity) -> Unit,
    onExportMonthlyPdf: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedGrade by remember { mutableIntStateOf(7) }
    val filteredStudents = remember(students, selectedGrade) { students.filter { it.grade == selectedGrade } }
    var selectedStudent by remember(filteredStudents) { mutableStateOf(filteredStudents.firstOrNull()) }
    var reason by remember { mutableStateOf("") }
    var guardian by remember { mutableStateOf("") }
    val currentMonth = TimeUtils.currentYearMonth()

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Izin Keluar Siswa",
                subtitle = "Tiket Izin Digital & Riwayat Bulanan",
                onBack = onBack,
                actions = {
                    OutlinedButton(
                        onClick = { onExportMonthlyPdf(currentMonth) },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", color = Color.White)
                    }
                }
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
                        Text("Buat Tiket Izin Keluar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(7, 8, 9).forEach { g ->
                                FilterChip(selected = selectedGrade == g, onClick = { selectedGrade = g }, label = { Text("Kelas $g") })
                            }
                        }
                        Muh1DropdownField(
                            label = "Pilih Siswa Kelas $selectedGrade",
                            selectedText = selectedStudent?.name ?: "-",
                            options = filteredStudents,
                            optionLabel = { it.name },
                            onSelected = { selectedStudent = it }
                        )
                        OutlinedTextField(
                            value = reason,
                            onValueChange = { reason = it },
                            label = { Text("Alasan Keluar") },
                            placeholder = { Text("Contoh: Ke UKS / Diantar berobat / Keperluan keluarga") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = guardian,
                            onValueChange = { guardian = it },
                            label = { Text("Nama Penjemput / Wali (Opsional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val st = selectedStudent ?: return@Button
                                if (reason.isNotBlank()) {
                                    onSavePermit(st, reason, guardian)
                                    reason = ""
                                    guardian = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Terbitkan Tiket Izin Keluar")
                        }
                    }
                }
            }

            if (permits.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        title = "Belum Ada Tiket Izin Keluar",
                        message = "Tiket izin keluar digital yang diterbitkan akan tampil di sini."
                    )
                }
            } else {
                items(permits, key = { it.id }) { p ->
                    val active = p.status == "SEDANG_DI_LUAR"
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (active) EmeraldPrimary else OutlineSubtle)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (active) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "TIKET IZIN #${p.id.toString().padStart(4, '0')}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else TextMuted
                                )
                                StatusPill(
                                    text = p.status.replace("_", " "),
                                    containerColor = when (p.status) {
                                        "SEDANG_DI_LUAR" -> GoldContainer
                                        "SUDAH_KEMBALI" -> EmeraldContainer
                                        else -> StatusInfoContainer
                                    },
                                    contentColor = when (p.status) {
                                        "SEDANG_DI_LUAR" -> GoldOnContainer
                                        "SUDAH_KEMBALI" -> EmeraldPrimary
                                        else -> StatusInfo
                                    }
                                )
                            }
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${p.studentName} • Kelas ${p.grade}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Alasan: ${p.reason}", style = MaterialTheme.typography.bodyMedium)
                                if (p.guardianName.isNotBlank()) {
                                    Text("Penjemput / Wali: ${p.guardianName}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                HorizontalDivider(color = OutlineSubtle)
                                Text(
                                    "Keluar: ${p.exitTimeHm} WIB  •  Kembali: ${p.returnTimeHm ?: "-"}  •  Oleh: ${p.grantedByName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                if (active) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onMarkReturned(p) },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Catat Kembali")
                                        }
                                        OutlinedButton(
                                            onClick = { onMarkWentHome(p) },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Default.Home, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Pulang")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
