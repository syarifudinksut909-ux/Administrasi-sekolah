package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SchoolConfigEntity
import id.or.ciko.muhammadiyah.muh1bahagia.helper.LocationCheckResult
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.LateHadithDialog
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
import java.time.LocalTime
import kotlin.math.roundToInt

@Composable
fun AbsenGuruScreen(
    todayAttendance: AttendanceEntity?,
    schoolConfig: SchoolConfigEntity,
    locationResult: LocationCheckResult,
    isCheckingLocation: Boolean,
    testingBypassEnabled: Boolean,
    showLateHadithDialog: Boolean,
    onDismissHadithDialog: () -> Unit,
    onToggleBypass: (Boolean) -> Unit,
    onRefreshLocation: () -> Unit,
    onCheckIn: (lateReason: String?) -> Unit,
    onCheckOut: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var lateReason by remember { mutableStateOf("") }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (hasLocationPermission) onRefreshLocation()
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            onRefreshLocation()
        }
    }

    val isSchoolDay = TimeUtils.isSchoolDay()
    val withinHours = TimeUtils.isWithinOperationalHours(
        openTimeStr = schoolConfig.openTime,
        closeTimeStr = schoolConfig.closeTime
    )
    val lateAfter = runCatching { LocalTime.parse(schoolConfig.lateAfterTime) }
        .getOrDefault(LocalTime.of(7, 15))
    val isCurrentlyLate = TimeUtils.currentTimeWib().isAfter(lateAfter)

    val canCheckIn = todayAttendance?.checkInTime == null && (
        testingBypassEnabled || (isSchoolDay && withinHours && locationResult.isInsideRadius && !locationResult.isMockLocation)
        )
    val canCheckOut = todayAttendance?.checkInTime != null && todayAttendance.checkOutTime == null

    if (showLateHadithDialog) {
        LateHadithDialog(onDismiss = onDismissHadithDialog)
    }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Absensi Guru",
                subtitle = "GPS Geofencing & Sistem Poin WIB",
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
            // Mode Testing Admin Toggle
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GoldContainer.copy(alpha = 0.65f)),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mode Testing Admin (Bypass Hari/Jam/Lokasi)",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldOnContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Aktifkan untuk menguji alur absensi di luar jam/hari/radius sekolah.",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldOnContainer.copy(alpha = 0.85f)
                        )
                    }
                    Switch(
                        checked = testingBypassEnabled,
                        onCheckedChange = onToggleBypass,
                        modifier = Modifier.testTag("absen_bypass_switch")
                    )
                }
            }

            // Operational Day/Hour Banner
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSchoolDay && withinHours) EmeraldContainer else StatusDangerContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSchoolDay && withinHours) Icons.Default.Schedule else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (isSchoolDay && withinHours) EmeraldPrimary else StatusDanger
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = TimeUtils.formatFullDate(TimeUtils.todayWib()) + " • " + TimeUtils.currentTimeHm() + " WIB",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isSchoolDay && withinHours) EmeraldPrimary else StatusDanger
                        )
                        Text(
                            text = when {
                                !isSchoolDay -> "Hari Libur Operasional Sekolah (Aktif Senin–Jum'at)"
                                !withinHours -> "Di luar jam operasional absen (${schoolConfig.openTime}–${schoolConfig.closeTime} WIB)"
                                else -> "Jam operasional aktif (${schoolConfig.openTime}–${schoolConfig.closeTime} WIB) • Tepat waktu ≤ ${schoolConfig.lateAfterTime}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSchoolDay && withinHours) EmeraldPrimary else StatusDanger
                        )
                    }
                }
            }

            // GPS Verification Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            locationResult.isMockLocation -> StatusDangerContainer
                                            locationResult.isInsideRadius || testingBypassEnabled -> EmeraldContainer
                                            else -> GoldContainer
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = when {
                                        locationResult.isMockLocation -> StatusDanger
                                        locationResult.isInsideRadius || testingBypassEnabled -> EmeraldPrimary
                                        else -> GoldAccent
                                    }
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Validasi Lokasi & Anti Fake GPS", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Radius sekolah: ${schoolConfig.radiusMeters.toInt()} meter",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                if (!hasLocationPermission) {
                                    permLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                } else {
                                    onRefreshLocation()
                                }
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            if (isCheckingLocation) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Cek GPS", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    val statusText = when {
                        !hasLocationPermission -> "Izin lokasi belum diberikan. Tekan 'Cek GPS' untuk mengizinkan akses lokasi."
                        locationResult.isMockLocation -> "FAKE GPS TERDETEKSI! Nonaktifkan lokasi palsu untuk melanjutkan."
                        locationResult.isInsideRadius -> "Lokasi Anda saat ini: ${schoolConfig.schoolName}"
                        testingBypassEnabled -> "Mode Testing aktif — pengecekan radius dilewati."
                        locationResult.errorMessage != null -> locationResult.errorMessage
                        else -> "Di luar area sekolah. Jarak Anda: ${locationResult.distanceMeters.roundToInt()} meter (maks ${schoolConfig.radiusMeters.toInt()} m)."
                    }

                    Surface(
                        color = when {
                            locationResult.isMockLocation -> StatusDangerContainer
                            locationResult.isInsideRadius -> EmeraldContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (locationResult.isInsideRadius) Icons.Default.CheckCircle else Icons.Default.GpsFixed,
                                contentDescription = null,
                                tint = when {
                                    locationResult.isMockLocation -> StatusDanger
                                    locationResult.isInsideRadius -> EmeraldPrimary
                                    else -> TextMuted
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = when {
                                    locationResult.isMockLocation -> StatusDanger
                                    locationResult.isInsideRadius -> EmeraldPrimary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            // Points Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = EmeraldContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("+10 Poin", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        Text("Tepat Waktu", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                    }
                }
                Surface(
                    color = StatusDangerContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("-5 Poin", style = MaterialTheme.typography.titleMedium, color = StatusDanger, fontWeight = FontWeight.Bold)
                        Text("Terlambat (+Hadits)", style = MaterialTheme.typography.labelSmall, color = StatusDanger)
                    }
                }
            }

            // Late Reason Input if Late
            if (todayAttendance?.checkInTime == null && isCurrentlyLate) {
                OutlinedTextField(
                    value = lateReason,
                    onValueChange = { lateReason = it },
                    label = { Text("Alasan Terlambat (Wajib diisi)") },
                    placeholder = { Text("Contoh: Terjebak kemacetan / keperluan keluarga") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("absen_late_reason_input"),
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onCheckIn(lateReason.ifBlank { null }) },
                    enabled = canCheckIn,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("absen_checkin_button")
                ) {
                    Icon(Icons.Default.Login, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Absen Masuk")
                }
                Button(
                    onClick = onCheckOut,
                    enabled = canCheckOut,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("absen_checkout_button")
                ) {
                    Icon(Icons.Default.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Absen Pulang")
                }
            }

            // Today Summary Card
            if (todayAttendance != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Catatan Presensi Hari Ini", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill(
                                text = todayAttendance.status.replace("_", " "),
                                containerColor = if (todayAttendance.status == "TERLAMBAT") StatusDangerContainer else EmeraldContainer,
                                contentColor = if (todayAttendance.status == "TERLAMBAT") StatusDanger else EmeraldPrimary
                            )
                        }
                        Text("Masuk: ${todayAttendance.checkInTime ?: "-"} WIB  |  Pulang: ${todayAttendance.checkOutTime ?: "-"} WIB", style = MaterialTheme.typography.bodyMedium)
                        Text("Poin diperoleh: ${if (todayAttendance.pointsEarned >= 0) "+" else ""}${todayAttendance.pointsEarned} poin", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        if (!todayAttendance.lateReason.isNullOrBlank()) {
                            Text("Alasan terlambat: ${todayAttendance.lateReason}", style = MaterialTheme.typography.bodySmall, color = StatusDanger)
                        }
                    }
                }
            }
        }
    }
}
