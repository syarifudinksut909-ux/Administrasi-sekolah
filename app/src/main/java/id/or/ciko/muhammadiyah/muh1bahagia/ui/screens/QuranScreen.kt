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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SessionPrefs
import id.or.ciko.muhammadiyah.muh1bahagia.data.repository.SurahSummary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.EmptyStateBox
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.AmiriArabicFont
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldAccent
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted
import id.or.ciko.muhammadiyah.muh1bahagia.ui.viewmodel.QuranUiState

@Composable
fun QuranScreen(
    state: QuranUiState,
    prefs: SessionPrefs,
    onLoadList: () -> Unit,
    onOpenSurah: (SurahSummary) -> Unit,
    onCloseDetail: () -> Unit,
    onBookmark: (SurahSummary, Int) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) { onLoadList() }

    val selected = state.selectedSurah
    var query by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = selected?.nameLatin ?: "Al-Qur'an 30 Juz",
                subtitle = if (selected != null) "${selected.translationId} • ${selected.numberOfAyahs} Ayat" else "equran.id + Cache Offline",
                onBack = { if (selected != null) onCloseDetail() else onBack() }
            )
        }
    ) { innerPadding ->
        if (selected != null) {
            if (state.isLoadingDetail) {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            } else if (state.errorMessage != null && state.ayahs.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(innerPadding).padding(16.dp), contentAlignment = Alignment.Center) {
                    EmptyStateBox(title = "Gagal Memuat Surah", message = state.errorMessage)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selected.number != 1 && selected.number != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = AmiriArabicFont,
                                fontSize = 26.sp,
                                color = EmeraldPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            )
                        }
                    }
                    items(state.ayahs, key = { it.number }) { ayah ->
                        val isBookmarked = prefs.bookmarkSurahNumber == selected.number && prefs.bookmarkAyahNumber == ayah.number
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (isBookmarked) GoldAccent else OutlineSubtle)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${ayah.number}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldPrimary
                                        )
                                    }
                                    IconButton(onClick = { onBookmark(selected, ayah.number) }) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Simpan Bookmark Ayat ${ayah.number}",
                                            tint = if (isBookmarked) GoldAccent else TextMuted
                                        )
                                    }
                                }
                                Text(
                                    text = ayah.arabic,
                                    fontFamily = AmiriArabicFont,
                                    fontSize = 24.sp,
                                    lineHeight = 40.sp,
                                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (ayah.latin.isNotBlank()) {
                                    Text(
                                        text = ayah.latin,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = EmeraldPrimary
                                    )
                                }
                                HorizontalDivider(color = OutlineSubtle)
                                Text(
                                    text = ayah.translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val filtered = remember(state.surahs, query) {
                if (query.isBlank()) state.surahs
                else state.surahs.filter {
                    it.nameLatin.contains(query, true) ||
                        it.translationId.contains(query, true) ||
                        it.number.toString() == query.trim()
                }
            }
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                // Bookmark Card
                Surface(
                    color = GoldContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clickable {
                            state.surahs.firstOrNull { it.number == prefs.bookmarkSurahNumber }?.let(onOpenSurah)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Bookmark, null, tint = GoldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Terakhir Dibaca: QS. ${prefs.bookmarkSurahName} ayat ${prefs.bookmarkAyahNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldOnContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari nama surah atau nomor (1–114)...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))

                if (state.isLoadingList) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = EmeraldPrimary)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.number }) { surah ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSurah(surah) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, OutlineSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${surah.number}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldPrimary
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(surah.nameLatin, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${surah.translationId} • ${if (surah.numberOfAyahs > 0) "${surah.numberOfAyahs} ayat" else surah.revelationPlace}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                    if (surah.nameArabic.isNotBlank()) {
                                        Text(
                                            text = surah.nameArabic,
                                            fontFamily = AmiriArabicFont,
                                            fontSize = 20.sp,
                                            color = EmeraldPrimary
                                        )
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
