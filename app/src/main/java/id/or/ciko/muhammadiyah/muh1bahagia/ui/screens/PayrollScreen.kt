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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PayrollEntity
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
fun PayrollScreen(
    user: TeacherEntity,
    teachers: List<TeacherEntity>,
    payrolls: List<PayrollEntity>,
    onSavePayroll: (Long, TeacherEntity, String, Long, Long, Long, String, Boolean) -> Unit,
    onDeletePayroll: (PayrollEntity) -> Unit,
    onExportSlipPdf: (PayrollEntity) -> Unit,
    onBack: () -> Unit
) {
    // STRICT RBAC: HANYA Siti Yuliawati, S.Pd (ADMIN_PENGGAJIAN) boleh CRUD!
    val isPayrollAdmin = user.role == UserRole.ADMIN_PENGGAJIAN
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<PayrollEntity?>(null) }

    val visiblePayrolls = remember(payrolls, user) {
        if (isPayrollAdmin) payrolls else payrolls.filter { it.teacherId == user.id }
    }

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Penggajian & Slip Gaji",
                subtitle = if (isPayrollAdmin) "Mode Admin Penggajian (Siti Yuliawati, S.Pd)" else "Mode Baca Pribadi (Read-Only)",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (isPayrollAdmin) {
                FloatingActionButton(
                    onClick = { editingItem = null; showDialog = true },
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("payroll_add_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Input Gaji Guru")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = if (isPayrollAdmin) EmeraldContainer else GoldContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isPayrollAdmin) Icons.Default.AccountBalanceWallet else Icons.Default.Lock,
                            null,
                            tint = if (isPayrollAdmin) EmeraldPrimary else GoldOnContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isPayrollAdmin) {
                                "Anda memiliki akses penuh menginput, mengedit, dan menerbitkan slip gaji 12 guru."
                            } else {
                                "Akses terbatas (RBAC). Anda hanya dapat melihat dan mencetak slip gaji milik sendiri. Input gaji khusus akun Siti Yuliawati, S.Pd."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPayrollAdmin) EmeraldPrimary else GoldOnContainer
                        )
                    }
                }
            }

            if (visiblePayrolls.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "Belum Ada Slip Gaji",
                        message = if (isPayrollAdmin) "Tekan tombol + untuk menginput gaji guru."
                        else "Slip gaji Anda belum diterbitkan oleh Admin Penggajian."
                    )
                }
            } else {
                items(visiblePayrolls, key = { it.id }) { p ->
                    Card(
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.teacherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(TimeUtils.formatMonthYear(p.periodMonth), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                StatusPill(
                                    text = if (p.published) "Diterbitkan" else "Draf",
                                    containerColor = if (p.published) EmeraldContainer else GoldContainer,
                                    contentColor = if (p.published) EmeraldPrimary else GoldOnContainer
                                )
                            }
                            HorizontalDivider(color = OutlineSubtle)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Gaji Pokok", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(TimeUtils.formatCurrencyIdr(p.baseSalary), style = MaterialTheme.typography.bodySmall)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tunjangan", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(TimeUtils.formatCurrencyIdr(p.allowance), style = MaterialTheme.typography.bodySmall)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Potongan", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text("- ${TimeUtils.formatCurrencyIdr(p.deduction)}", style = MaterialTheme.typography.bodySmall, color = StatusDanger)
                            }
                            HorizontalDivider(color = OutlineSubtle)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Bersih", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(TimeUtils.formatCurrencyIdr(p.netSalary), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            }
                            if (p.note.isNotBlank()) {
                                Text("Catatan: ${p.note}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(onClick = { onExportSlipPdf(p) }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Default.PictureAsPdf, null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cetak Slip PDF", color = EmeraldPrimary)
                                }
                                if (isPayrollAdmin) {
                                    Row {
                                        IconButton(onClick = { editingItem = p; showDialog = true }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Gaji", tint = EmeraldPrimary)
                                        }
                                        IconButton(onClick = { onDeletePayroll(p) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus Gaji", tint = StatusDanger)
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

    if (showDialog && isPayrollAdmin) {
        var selectedTeacher by remember(editingItem, teachers) {
            mutableStateOf(teachers.firstOrNull { it.id == editingItem?.teacherId } ?: teachers.firstOrNull())
        }
        var period by remember(editingItem) { mutableStateOf(editingItem?.periodMonth ?: TimeUtils.currentYearMonth()) }
        var base by remember(editingItem) { mutableStateOf((editingItem?.baseSalary ?: 2800000L).toString()) }
        var allow by remember(editingItem) { mutableStateOf((editingItem?.allowance ?: 500000L).toString()) }
        var deduct by remember(editingItem) { mutableStateOf((editingItem?.deduction ?: 0L).toString()) }
        var note by remember(editingItem) { mutableStateOf(editingItem?.note ?: "") }

        val previewNet = (base.toLongOrNull() ?: 0L) + (allow.toLongOrNull() ?: 0L) - (deduct.toLongOrNull() ?: 0L)

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingItem == null) "Input Gaji Guru" else "Edit Gaji Guru") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Muh1DropdownField(
                        label = "Pilih Guru",
                        selectedText = selectedTeacher?.name ?: "-",
                        options = teachers,
                        optionLabel = { it.name },
                        onSelected = { selectedTeacher = it }
                    )
                    OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text("Periode (YYYY-MM)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = base, onValueChange = { base = it.filter(Char::isDigit) }, label = { Text("Gaji Pokok (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = allow, onValueChange = { allow = it.filter(Char::isDigit) }, label = { Text("Tunjangan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = deduct, onValueChange = { deduct = it.filter(Char::isDigit) }, label = { Text("Potongan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Text("Total Bersih: ${TimeUtils.formatCurrencyIdr(previewNet)}", style = MaterialTheme.typography.titleSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                }
            },
            dismissButton = { OutlinedButton(onClick = { showDialog = false }) { Text("Batal") } },
            confirmButton = {
                Button(
                    onClick = {
                        val t = selectedTeacher ?: return@Button
                        onSavePayroll(
                            editingItem?.id ?: 0L,
                            t,
                            period,
                            base.toLongOrNull() ?: 0L,
                            allow.toLongOrNull() ?: 0L,
                            deduct.toLongOrNull() ?: 0L,
                            note,
                            true
                        )
                        showDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) { Text("Simpan & Terbitkan") }
            }
        )
    }
}
