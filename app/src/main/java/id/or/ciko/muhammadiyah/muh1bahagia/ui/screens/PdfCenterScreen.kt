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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.ParentSummonLetterEntity
import id.or.ciko.muhammadiyah.muh1bahagia.helper.PdfShareHelper
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldAccent
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted
import java.io.File

private data class PdfTemplateAction(
    val title: String,
    val description: String,
    val onClick: () -> Unit
)

@Composable
fun PdfCenterScreen(
    summonLetters: List<ParentSummonLetterEntity>,
    onExportTahsinWeekly: () -> Unit,
    onExportStudentWeekly: () -> Unit,
    onExportMonthlyStudents: () -> Unit,
    onExportTeacherRecap: () -> Unit,
    onExportExitPermits: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val actions = listOf(
        PdfTemplateAction(
            "Rekap Mingguan Tahsin & Tahfidz",
            "Periode Senin–Jum'at pekan ini lengkap paraf guru & Kepala Sekolah",
            onExportTahsinWeekly
        ),
        PdfTemplateAction(
            "Rekap Mingguan Absensi Siswa",
            "Matriks H/I/S/A Senin–Jum'at untuk seluruh 52 siswa kelas 7–9",
            onExportStudentWeekly
        ),
        PdfTemplateAction(
            "Rekap Bulanan Absensi & Rata-rata",
            "Persentase kehadiran per siswa, rata-rata kelas 7–9 & total 52 siswa",
            onExportMonthlyStudents
        ),
        PdfTemplateAction(
            "Rekap Kehadiran Guru (30 Hari)",
            "Ringkasan hadir, tepat waktu, terlambat, pulang cepat & poin",
            onExportTeacherRecap
        ),
        PdfTemplateAction(
            "Laporan Riwayat Izin Keluar Siswa",
            "Rekap tiket izin keluar bulan ${TimeUtils.formatMonthYear(TimeUtils.currentYearMonth())}",
            onExportExitPermits
        )
    )

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Pusat Laporan PDF",
                subtitle = "Kop Surat Resmi SMP Muhammadiyah 1 Kota Cirebon",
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Seluruh laporan menggunakan mesin native PdfDocument A4 (595×842 pt) dengan Kop Surat Majelis Dikdasmen SMP Muhammadiyah 1 Kota Cirebon, pembungkusan teks otomatis, dan pindah halaman otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            items(actions) { action ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { action.onClick() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(GoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PictureAsPdf, null, tint = GoldAccent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(action.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(action.description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            }

            if (summonLetters.isNotEmpty()) {
                item {
                    Text("Arsip Surat Pemanggilan Orang Tua", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(summonLetters, key = { it.id }) { letter ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            val file = File(letter.pdfPath)
                            if (file.exists()) PdfShareHelper.openOrSharePdf(context, file)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${letter.letterNumber} • ${letter.studentName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${letter.summary} • Jadwal: ${letter.summonDate} (${letter.summonTime} WIB)", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}
