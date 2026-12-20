package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldAccent
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusInfo
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusInfoContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusPurple
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusPurpleContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted

private data class GeneralMenuItem(
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val route: String
)

@Composable
fun GeneralMenuScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val list = listOf(
        GeneralMenuItem("Izin Kerja Guru", "Izin jam atau harian wajib lampirkan foto bukti", Icons.Default.EventNote, StatusInfo, StatusInfoContainer, "leave_requests"),
        GeneralMenuItem("Absen Rapat / Evaluasi", "Sesi rapat bulanan, presensi otomatis & PDF daftar hadir", Icons.Default.Groups, EmeraldPrimary, EmeraldContainer, "meetings"),
        GeneralMenuItem("Penggajian & Slip PDF", "RBAC ketat: Admin Siti Yuliawati, S.Pd & slip pribadi", Icons.Default.AccountBalanceWallet, GoldAccent, GoldContainer, "payroll"),
        GeneralMenuItem("Rekap Kehadiran Guru", "Filter rentang tanggal, ringkasan poin & ekspor PDF", Icons.Default.History, StatusPurple, StatusPurpleContainer, "teacher_recap")
    )

    Scaffold(
        topBar = {
            Muh1TopBar(title = "Menu Umum", subtitle = "Administrasi Kepegawaian Guru", onBack = onBack)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(list) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(item.route) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(item.bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, null, tint = item.tint, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(item.desc, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextMuted)
                    }
                }
            }
        }
    }
}
