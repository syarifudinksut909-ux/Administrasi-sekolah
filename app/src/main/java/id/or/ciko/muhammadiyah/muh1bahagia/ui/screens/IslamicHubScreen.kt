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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SelfImprovement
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

private data class IslamicMenuEntry(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val route: String
)

@Composable
fun IslamicHubScreen(
    bookmarkLabel: String,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val entries = listOf(
        IslamicMenuEntry("Al-Qur'an 30 Juz", "114 surah, Arab/latin/terjemahan • Terakhir: $bookmarkLabel", Icons.Default.MenuBook, EmeraldPrimary, EmeraldContainer, "quran"),
        IslamicMenuEntry("Dzikir & Doa (HPT)", "Dzikir setelah sholat, pagi, petang, tidur & counter tasbih", Icons.Default.SelfImprovement, GoldAccent, GoldContainer, "dzikir"),
        IslamicMenuEntry("Arah Kiblat", "Kompas sensor halus & perhitungan GPS ke Ka'bah", Icons.Default.Explore, StatusInfo, StatusInfoContainer, "qibla"),
        IslamicMenuEntry("Kalender Muhammadiyah", "Masehi & Hijriah dengan koreksi offset Tarjih", Icons.Default.CalendarMonth, StatusPurple, StatusPurpleContainer, "calendar_muh"),
        IslamicMenuEntry("Waktu Sholat & Alarm", "Hisab Kota Cirebon, hitung mundur & alarm tepat waktu", Icons.Default.AccessTime, EmeraldPrimary, EmeraldContainer, "prayer_times")
    )

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Menu Islami",
                subtitle = "Sesuai HPT & Manhaj Muhammadiyah",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(entries) { entry ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(entry.route) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(entry.bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(entry.icon, contentDescription = null, tint = entry.tint, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(entry.description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
                    }
                }
            }
        }
    }
}
