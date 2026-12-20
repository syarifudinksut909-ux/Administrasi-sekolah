package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.NewsEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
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
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDanger
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted

@Composable
fun BeritaScreen(
    user: TeacherEntity,
    newsList: List<NewsEntity>,
    onSaveNews: (id: Long, title: String, category: String, summary: String, content: String) -> Unit,
    onDeleteNews: (NewsEntity) -> Unit
) {
    val isPrincipal = user.role == UserRole.KEPALA_SEKOLAH
    val categories = listOf("Semua", "Muhammadiyah", "Hari Besar Islam", "Info Sekolah")
    var selectedCategory by remember { mutableStateOf("Semua") }
    var search by remember { mutableStateOf("") }
    var readItem by remember { mutableStateOf<NewsEntity?>(null) }
    var editItem by remember { mutableStateOf<NewsEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(newsList, selectedCategory, search) {
        newsList.filter { n ->
            (selectedCategory == "Semua" || n.category == selectedCategory) &&
                (search.isBlank() || n.title.contains(search, true) || n.summary.contains(search, true))
        }
    }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Berita & Informasi",
                subtitle = "Muhammadiyah & Hari Besar Islam"
            )
        },
        floatingActionButton = {
            if (isPrincipal) {
                FloatingActionButton(
                    onClick = { editItem = null; showCreateDialog = true },
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Berita")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari berita atau pengumuman...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    EmptyStateBox(
                        icon = Icons.Default.Newspaper,
                        title = "Belum Ada Berita",
                        message = "Tidak ada berita sesuai pencarian atau kategori ini."
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { readItem = item },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = item.category,
                                        containerColor = if (item.category == "Hari Besar Islam") GoldContainer else EmeraldContainer,
                                        contentColor = if (item.category == "Hari Besar Islam") GoldOnContainer else EmeraldPrimary
                                    )
                                    Text(TimeUtils.formatShortDate(item.dateIso), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(item.summary, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Oleh: ${item.author}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                    if (isPrincipal) {
                                        Row {
                                            IconButton(onClick = { editItem = item; showCreateDialog = true }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit Berita", tint = EmeraldPrimary)
                                            }
                                            IconButton(onClick = { onDeleteNews(item) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus Berita", tint = StatusDanger)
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

    readItem?.let { item ->
        AlertDialog(
            onDismissRequest = { readItem = null },
            title = { Text(item.title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(item.category, EmeraldContainer, EmeraldPrimary)
                    Text("${TimeUtils.formatFullDate(item.dateIso)} • ${item.author}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(item.content, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = { readItem = null }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showCreateDialog) {
        var title by remember(editItem) { mutableStateOf(editItem?.title ?: "") }
        var category by remember(editItem) { mutableStateOf(editItem?.category ?: "Muhammadiyah") }
        var summary by remember(editItem) { mutableStateOf(editItem?.summary ?: "") }
        var content by remember(editItem) { mutableStateOf(editItem?.content ?: "") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (editItem == null) "Tambah Berita Sekolah" else "Edit Berita") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Berita") }, modifier = Modifier.fillMaxWidth())
                    Muh1DropdownField(
                        label = "Kategori",
                        selectedText = category,
                        options = listOf("Muhammadiyah", "Hari Besar Islam", "Info Sekolah"),
                        optionLabel = { it },
                        onSelected = { category = it }
                    )
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Ringkasan") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Isi Lengkap Berita") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                }
            },
            dismissButton = { OutlinedButton(onClick = { showCreateDialog = false }) { Text("Batal") } },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            onSaveNews(editItem?.id ?: 0L, title, category, summary.ifBlank { content.take(90) }, content)
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) { Text("Simpan") }
            }
        )
    }
}
