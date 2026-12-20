package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.R
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.helper.BiometricHelper
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1DropdownField
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldAccent
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDanger
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDangerContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted

@Composable
fun LoginScreen(
    teachers: List<TeacherEntity>,
    lastTeacher: TeacherEntity?,
    biometricEnabled: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLoginPassword: (teacherId: Long, password: String) -> Unit,
    onBiometricSuccess: (teacherId: Long) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTeacher by remember(teachers, lastTeacher) {
        mutableStateOf(lastTeacher ?: teachers.firstOrNull())
    }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val canUseBiometric = remember(context) { BiometricHelper.canAuthenticate(context) }

    // Auto-trigger biometric only if previously enabled and user didn't fail
    LaunchedEffect(lastTeacher?.id, biometricEnabled) {
        if (lastTeacher != null && biometricEnabled && canUseBiometric) {
            val activity = context as? FragmentActivity
            if (activity != null) {
                BiometricHelper.authenticate(
                    activity = activity,
                    subtitle = "Masuk kembali sebagai ${lastTeacher.name}",
                    onSuccess = { onBiometricSuccess(lastTeacher.id) },
                    onError = { /* Biarkan user fallback ke password manual */ }
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Hero Emerald Banner Background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_muh1_banner_1797734488510),
                contentDescription = "Banner SMP Muhammadiyah 1 Kota Cirebon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(EmeraldPrimary.copy(alpha = 0.55f))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(72.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_app_icon_fg_1797734489070),
                        contentDescription = "Logo MUH1 BAHAGIA",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "MUH1 BAHAGIA",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SMP Muhammadiyah 1 Kota Cirebon",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        // Scrollable Login Card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 225.dp, start = 20.dp, end = 20.dp, bottom = 24.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Masuk Akun Guru & Tendik",
                        style = MaterialTheme.typography.titleLarge,
                        color = EmeraldPrimary
                    )
                    Text(
                        text = "Pilih nama Anda lalu masukkan password. Password awal seluruh akun: MUH1bahagia",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    if (errorMessage != null) {
                        Surface(
                            color = StatusDangerContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = StatusDanger,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Muh1DropdownField(
                        label = "Pilih Nama Guru / Pegawai",
                        selectedText = selectedTeacher?.name ?: "Memuat daftar guru...",
                        options = teachers,
                        optionLabel = { "${it.name} (${it.role.replace("_", " ")})" },
                        onSelected = {
                            selectedTeacher = it
                            onClearError()
                        },
                        modifier = Modifier.testTag("login_teacher_dropdown")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "Sembunyikan password" else "Lihat password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    Button(
                        onClick = {
                            val t = selectedTeacher
                            if (t == null) {
                                onNotify("Silakan pilih nama guru terlebih dahulu.")
                            } else {
                                onLoginPassword(t.id, password)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_button")
                    ) {
                        Text("Masuk Sekarang", style = MaterialTheme.typography.titleSmall)
                    }

                    if (canUseBiometric && selectedTeacher != null) {
                        OutlinedButton(
                            onClick = {
                                val t = selectedTeacher ?: return@OutlinedButton
                                val activity = context as? FragmentActivity
                                if (activity == null) {
                                    onNotify("Biometrik tidak tersedia pada konteks ini.")
                                    return@OutlinedButton
                                }
                                BiometricHelper.authenticate(
                                    activity = activity,
                                    subtitle = "Gunakan sidik jari atau kunci layar HP untuk ${t.name}",
                                    onSuccess = { onBiometricSuccess(t.id) },
                                    onError = { msg -> onNotify(msg) }
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_biometric_button")
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Masuk dengan Sidik Jari / Kunci Layar", color = EmeraldPrimary)
                        }
                    }

                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Login pertama dengan password awal wajib mengganti password baru (min. 8 karakter).",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldOnContainer
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "muhammadiyah.ciko.or.id  •  @smpmkotacirebon\nMajelis Dikdasmen Kota Cirebon",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ChangePasswordDialog(
    mandatory: Boolean,
    teacherName: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var newPwd by remember { mutableStateOf("") }
    var confirmPwd by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!mandatory) onDismiss() },
        title = {
            Text(
                text = if (mandatory) "Wajib Ganti Password Awal" else "Ubah Password Akun",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (mandatory) {
                        "Halo $teacherName. Demi keamanan akun, silakan buat password baru minimal 8 karakter sebelum melanjutkan."
                    } else {
                        "Masukkan password baru minimal 8 karakter untuk akun $teacherName."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = newPwd,
                    onValueChange = { newPwd = it; error = null },
                    label = { Text("Password Baru (min. 8 karakter)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = confirmPwd,
                    onValueChange = { confirmPwd = it; error = null },
                    label = { Text("Ulangi Password Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusDanger
                    )
                }
            }
        },
        dismissButton = {
            if (!mandatory) {
                OutlinedButton(onClick = onDismiss) { Text("Batal") }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        newPwd.length < 8 -> error = "Password baru minimal 8 karakter."
                        newPwd != confirmPwd -> error = "Konfirmasi password tidak cocok."
                        newPwd == "MUH1bahagia" -> error = "Gunakan password yang berbeda dari password awal."
                        else -> onSubmit(newPwd)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("change_password_confirm")
            ) {
                Text("Simpan Password")
            }
        }
    )
}
