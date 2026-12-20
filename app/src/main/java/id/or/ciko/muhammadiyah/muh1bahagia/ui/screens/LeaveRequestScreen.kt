package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.LeaveRequestEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.helper.ImageStorageHelper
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
import java.io.File

@Composable
fun LeaveRequestScreen(
    user: TeacherEntity,
    requests: List<LeaveRequestEntity>,
    onSubmit: (String, String, String, String?, String?, String, String) -> Unit,
    onReview: (LeaveRequestEntity, Boolean) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isPrincipal = user.role == UserRole.KEPALA_SEKOLAH

    var leaveType by remember { mutableStateOf("JAM") }
    var startDate by remember { mutableStateOf(TimeUtils.todayIso()) }
    var endDate by remember { mutableStateOf(TimeUtils.todayIso()) }
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("11:00") }
    var reason by remember { mutableStateOf("") }
    var savedPhotoPath by remember { mutableStateOf("") }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = tempCameraUri
        if (ok && uri != null) {
            val saved = ImageStorageHelper.compressAndSaveEvidence(context, uri, "izin")
            if (saved != null) savedPhotoPath = saved else onNotify("Gagal menyimpan foto bukti.")
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val (uri, _) = ImageStorageHelper.createTempCameraUri(context)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onNotify("Izin kamera ditolak.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val saved = ImageStorageHelper.compressAndSaveEvidence(context, uri, "izin")
            if (saved != null) savedPhotoPath = saved else onNotify("Gagal memproses gambar.")
        }
    }

    val visibleRequests = remember(requests, user) {
        if (isPrincipal) requests else requests.filter { it.teacherId == user.id }
    }

    Scaffold(
        topBar = {
            Muh1TopBar(title = "Izin Kerja Guru", subtitle = "Izin Jam / Harian + Foto Bukti", onBack = onBack)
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
                        Text("Ajukan Izin Kerja", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = leaveType == "JAM", onClick = { leaveType = "JAM" }, label = { Text("Izin Jam") })
                            FilterChip(selected = leaveType == "HARIAN", onClick = { leaveType = "HARIAN" }, label = { Text("Izin Harian") })
                        }
                        if (leaveType == "JAM") {
                            OutlinedTextField(value = startDate, onValueChange = { startDate = it; endDate = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Jam Mulai") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("Jam Selesai") }, modifier = Modifier.weight(1f))
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Dari Tanggal") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("Sampai Tanggal") }, modifier = Modifier.weight(1f))
                            }
                        }
                        OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Alasan Izin (Wajib)") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                        Text("Foto Bukti Izin (Wajib)", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                        val (uri, _) = ImageStorageHelper.createTempCameraUri(context)
                                        tempCameraUri = uri
                                        cameraLauncher.launch(uri)
                                    } else {
                                        cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kamera")
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Galeri")
                            }
                        }
                        if (savedPhotoPath.isNotBlank()) {
                            AsyncImage(
                                model = File(savedPhotoPath),
                                contentDescription = "Pratinjau bukti izin",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(12.dp))
                            )
                        }
                        Button(
                            onClick = {
                                onSubmit(
                                    leaveType,
                                    startDate,
                                    if (leaveType == "JAM") startDate else endDate,
                                    if (leaveType == "JAM") startTime else null,
                                    if (leaveType == "JAM") endTime else null,
                                    reason,
                                    savedPhotoPath
                                )
                                if (reason.isNotBlank() && savedPhotoPath.isNotBlank()) {
                                    reason = ""
                                    savedPhotoPath = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Kirim Pengajuan Izin")
                        }
                    }
                }
            }

            item {
                Text(
                    if (isPrincipal) "Semua Pengajuan Izin Guru (${visibleRequests.size})" else "Riwayat Izin Saya (${visibleRequests.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (visibleRequests.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Default.EventNote,
                        title = "Belum Ada Pengajuan",
                        message = "Riwayat izin kerja akan tampil di sini."
                    )
                }
            } else {
                items(visibleRequests, key = { it.id }) { req ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(req.teacherName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                StatusPill(
                                    text = req.status,
                                    containerColor = when (req.status) {
                                        "DISETUJUI" -> EmeraldContainer
                                        "DITOLAK" -> StatusDangerContainer
                                        else -> GoldContainer
                                    },
                                    contentColor = when (req.status) {
                                        "DISETUJUI" -> EmeraldPrimary
                                        "DITOLAK" -> StatusDanger
                                        else -> GoldOnContainer
                                    }
                                )
                            }
                            Text(
                                if (req.leaveType == "JAM") "Izin Jam • ${req.startDateIso} (${req.startTimeHm}–${req.endTimeHm} WIB)"
                                else "Izin Harian • ${req.startDateIso} s.d ${req.endDateIso}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldPrimary
                            )
                            Text(req.reason, style = MaterialTheme.typography.bodyMedium)
                            if (req.evidencePath.isNotBlank() && File(req.evidencePath).exists()) {
                                AsyncImage(
                                    model = File(req.evidencePath),
                                    contentDescription = "Foto bukti izin",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp))
                                )
                            }
                            if (isPrincipal && req.status == "MENUNGGU") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onReview(req, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Setujui")
                                    }
                                    OutlinedButton(
                                        onClick = { onReview(req, false) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Close, null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tolak", color = StatusDanger)
                                    }
                                }
                            }
                            if (!req.reviewedBy.isNullOrBlank()) {
                                Text("Ditinjau oleh: ${req.reviewedBy}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
