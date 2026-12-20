package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SchoolConfigEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.StatusPill
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDanger
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted

@Composable
fun ProfilScreen(
    user: TeacherEntity,
    schoolConfig: SchoolConfigEntity,
    biometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onRequestChangePassword: () -> Unit,
    onOpenPrayerSettings: () -> Unit,
    onSaveSchoolConfig: (SchoolConfigEntity) -> Unit,
    onLogout: () -> Unit
) {
    val isPrincipal = user.role == UserRole.KEPALA_SEKOLAH

    Scaffold(
        topBar = {
            Muh1TopBar(title = "Profil Guru & Sekolah", subtitle = "Pengaturan Akun & Identitas Resmi")
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: Profil Guru
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(16.dp), modifier = Modifier.size(58.dp), color = EmeraldContainer) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_app_icon_fg_1797734489070),
                                    contentDescription = "Foto Profil",
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(user.subject, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Spacer(Modifier.height(4.dp))
                                StatusPill(user.role.replace("_", " "), EmeraldContainer, EmeraldPrimary)
                            }
                        }
                        HorizontalDivider(color = OutlineSubtle)
                        InfoLine("NBM / NIP", user.nipOrNbm)
                        InfoLine("Email", user.email)
                        InfoLine("No. Telepon", user.phone)
                    }
                }
            }

            // Account Security & Preferences
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Keamanan & Pengaturan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Fingerprint, null, tint = EmeraldPrimary)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Biometrik / Kunci Layar HP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text("Sidik jari otomatis fallback ke PIN/Pola HP", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                            Switch(checked = biometricEnabled, onCheckedChange = onToggleBiometric)
                        }
                        OutlinedButton(onClick = onRequestChangePassword, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Lock, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ubah Password", color = EmeraldPrimary)
                        }
                        OutlinedButton(onClick = onOpenPrayerSettings, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.AccessTime, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pengaturan Alarm Waktu Sholat", color = EmeraldPrimary)
                        }
                    }
                }
            }

            // Principal-only School Config
            if (isPrincipal) {
                item {
                    var lat by remember(schoolConfig) { mutableStateOf(schoolConfig.latitude.toString()) }
                    var lon by remember(schoolConfig) { mutableStateOf(schoolConfig.longitude.toString()) }
                    var radius by remember(schoolConfig) { mutableStateOf(schoolConfig.radiusMeters.toInt().toString()) }
                    var hijriOff by remember(schoolConfig) { mutableStateOf(schoolConfig.hijriOffsetDays.toString()) }
                    var sholatOff by remember(schoolConfig) { mutableStateOf(schoolConfig.subuhOffsetMin.toString()) }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldContainer.copy(alpha = 0.35f)),
                        border = BorderStroke(1.dp, GoldOnContainer.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Settings, null, tint = GoldOnContainer)
                                Spacer(Modifier.width(8.dp))
                                Text("Pengaturan Khusus Kepala Sekolah", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GoldOnContainer)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Latitude") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = lon, onValueChange = { lon = it }, label = { Text("Longitude") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = radius, onValueChange = { radius = it }, label = { Text("Radius (m)") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = hijriOff, onValueChange = { hijriOff = it }, label = { Text("Offset Hijriah") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = sholatOff, onValueChange = { sholatOff = it }, label = { Text("Ihtiyat (mnt)") }, modifier = Modifier.weight(1f))
                            }
                            Button(
                                onClick = {
                                    val o = sholatOff.toIntOrNull() ?: 2
                                    onSaveSchoolConfig(
                                        schoolConfig.copy(
                                            latitude = lat.toDoubleOrNull() ?: schoolConfig.latitude,
                                            longitude = lon.toDoubleOrNull() ?: schoolConfig.longitude,
                                            radiusMeters = radius.toDoubleOrNull() ?: 100.0,
                                            hijriOffsetDays = (hijriOff.toIntOrNull() ?: 0).coerceIn(-2, 2),
                                            subuhOffsetMin = o,
                                            dzuhurOffsetMin = o,
                                            asharOffsetMin = o,
                                            maghribOffsetMin = o,
                                            isyaOffsetMin = o
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Simpan Konfigurasi Sekolah")
                            }
                        }
                    }
                }
            }

            // Section 2: Profil Sekolah
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_muh1_banner_1797734488510),
                            contentDescription = "Banner Sekolah",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        )
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, null, tint = EmeraldPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text("Profil Sekolah", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            }
                            InfoLine("Nama Sekolah", "SMP Muhammadiyah 1 Kota Cirebon")
                            InfoLine("Kepala Sekolah", "Ikhwan Maulana, S.Pd")
                            InfoLine("Akreditasi", "B (Terakreditasi B)")
                            InfoLine("Website", "muhammadiyah.ciko.or.id")
                            InfoLine("Instagram / TikTok", "@smpmkotacirebon")
                            InfoLine("Jumlah SDM", "12 Guru & Tendik • 52 Siswa (Kls 7–9)")
                            HorizontalDivider(color = OutlineSubtle)
                            Text("Visi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            Text(
                                "Terwujudnya peserta didik yang beriman, bertakwa, berakhlak mulia, unggul dalam prestasi, serta berwawasan Islam Berkemajuan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            Text("Misi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            Text(
                                "1. Menanamkan nilai Al-Qur'an, As-Sunnah, dan HPT Muhammadiyah.\n2. Menyelenggarakan pembelajaran aktif, disiplin, dan ramah anak.\n3. Mengembangkan potensi literasi, tahfidz, dan teknologi siswa.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, StatusDanger),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = StatusDanger)
                    Spacer(Modifier.width(8.dp))
                    Text("Keluar Akun (Logout)", color = StatusDanger, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.weight(0.42f))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.58f))
    }
}
