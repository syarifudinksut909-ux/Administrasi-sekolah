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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.EmptyStateBox
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.StatusPill
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted

@Composable
fun MeetingScreen(
    user: TeacherEntity,
    meetings: List<MeetingEntity>,
    meetingAttendances: List<MeetingAttendanceEntity>,
    onCreateMeeting: (String, String, String, String, String) -> Unit,
    onAttendMeeting: (Long) -> Unit,
    onExportPdf: (MeetingEntity) -> Unit,
    onBack: () -> Unit
) {
    val isPrincipal = user.role == UserRole.KEPALA_SEKOLAH
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Muh1TopBar(title = "Absen Rapat & Evaluasi", subtitle = "Daftar Hadir & Ekspor PDF Resmi", onBack = onBack)
        },
        floatingActionButton = {
            if (isPrincipal) {
                FloatingActionButton(
                    onClick = { showDialog = true },
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Buat Sesi Rapat")
                }
            }
        }
    ) { innerPadding ->
        if (meetings.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
                EmptyStateBox(
                    icon = Icons.Default.Groups,
                    title = "Belum Ada Sesi Rapat",
                    message = "Kepala Sekolah dapat membuat sesi rapat melalui tombol +."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(meetings, key = { it.id }) { m ->
                    val attendees = meetingAttendances.filter { it.meetingId == m.id }
                    val alreadyAttended = attendees.any { it.teacherId == user.id }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(m.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                StatusPill("${attendees.size} Hadir", EmeraldContainer, EmeraldPrimary)
                            }
                            Text("${TimeUtils.formatFullDate(m.dateIso)} • ${m.timeHm} WIB", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                            Text("Lokasi: ${m.location}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Text("Agenda: ${m.agenda}", style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onAttendMeeting(m.id) },
                                    enabled = !alreadyAttended,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (alreadyAttended) "Sudah Hadir" else "Isi Hadir")
                                }
                                OutlinedButton(
                                    onClick = { onExportPdf(m) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF", color = EmeraldPrimary)
                                }
                            }
                            if (attendees.isNotEmpty()) {
                                Text(
                                    "Peserta hadir: " + attendees.joinToString(", ") { it.teacherName.substringBefore(",") },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(TimeUtils.todayIso()) }
        var time by remember { mutableStateOf("13:30") }
        var location by remember { mutableStateOf("Ruang Guru SMP Muhammadiyah 1 Kota Cirebon") }
        var agenda by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Buat Sesi Rapat Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Rapat") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Tanggal") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Jam") }, modifier = Modifier.weight(0.7f))
                    }
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Lokasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = agenda, onValueChange = { agenda = it }, label = { Text("Agenda") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            dismissButton = { OutlinedButton(onClick = { showDialog = false }) { Text("Batal") } },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateMeeting(title, date, time, location, agenda.ifBlank { "-" })
                            showDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) { Text("Simpan") }
            }
        )
    }
}
