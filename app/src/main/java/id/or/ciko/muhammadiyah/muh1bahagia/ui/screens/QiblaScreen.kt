package id.or.ciko.muhammadiyah.muh1bahagia.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SchoolConfigEntity
import id.or.ciko.muhammadiyah.muh1bahagia.helper.QiblaCompassHelper
import id.or.ciko.muhammadiyah.muh1bahagia.helper.QiblaReading
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.Muh1TopBar
import id.or.ciko.muhammadiyah.muh1bahagia.ui.components.StatusPill
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldAccent
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.GoldOnContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.OutlineSubtle
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.StatusDanger
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.TextMuted
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun QiblaScreen(
    schoolConfig: SchoolConfigEntity,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var reading by remember { mutableStateOf(QiblaReading()) }

    DisposableEffect(context, schoolConfig.latitude, schoolConfig.longitude) {
        val helper = QiblaCompassHelper(context) { reading = it }
        helper.updateLocation(schoolConfig.latitude, schoolConfig.longitude)
        helper.start()
        onDispose { helper.stop() }
    }

    val animatedDial by animateFloatAsState(
        targetValue = -reading.azimuthDegrees,
        animationSpec = spring(stiffness = 60f),
        label = "dial"
    )
    val animatedNeedle by animateFloatAsState(
        targetValue = reading.needleRotationDegrees,
        animationSpec = spring(stiffness = 60f),
        label = "needle"
    )

    Scaffold(
        topBar = {
            Muh1TopBar(
                title = "Arah Kiblat",
                subtitle = "Kota Cirebon → Ka'bah (21.42°N, 39.83°E)",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            StatusPill(
                text = "Akurasi Sensor: ${reading.accuracyLabel}",
                containerColor = if (reading.isSensorAvailable) EmeraldContainer else GoldContainer,
                contentColor = if (reading.isSensorAvailable) EmeraldPrimary else GoldOnContainer
            )

            Box(
                modifier = Modifier.size(290.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = min(size.width, size.height) / 2f - 12f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer rings
                    drawCircle(color = Color(0xFFECFDF5), radius = radius, center = center)
                    drawCircle(color = EmeraldPrimary, radius = radius, center = center, style = Stroke(width = 6f))
                    drawCircle(color = GoldAccent.copy(alpha = 0.45f), radius = radius - 18f, center = center, style = Stroke(width = 2f))

                    // Rotating compass dial
                    rotate(degrees = animatedDial, pivot = center) {
                        for (deg in 0 until 360 step 15) {
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val isMajor = deg % 90 == 0
                            val innerR = radius - (if (isMajor) 28f else 18f)
                            drawLine(
                                color = if (deg == 0) StatusDanger else EmeraldPrimary.copy(alpha = 0.6f),
                                start = Offset(center.x + innerR * cos(rad).toFloat(), center.y + innerR * sin(rad).toFloat()),
                                end = Offset(center.x + (radius - 6f) * cos(rad).toFloat(), center.y + (radius - 6f) * sin(rad).toFloat()),
                                strokeWidth = if (isMajor) 4f else 2f
                            )
                        }
                        val labels = listOf(0 to "U", 90 to "T", 180 to "S", 270 to "B")
                        labels.forEach { (deg, txt) ->
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val tr = radius - 48f
                            val tx = center.x + tr * cos(rad).toFloat()
                            val ty = center.y + tr * sin(rad).toFloat() + 8f
                            drawContext.canvas.nativeCanvas.drawText(
                                txt,
                                tx,
                                ty,
                                android.graphics.Paint().apply {
                                    color = if (deg == 0) android.graphics.Color.parseColor("#DC2626") else android.graphics.Color.parseColor("#065F46")
                                    textSize = 36f
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isFakeBoldText = true
                                }
                            )
                        }
                    }

                    // Qibla pointer needle
                    rotate(degrees = animatedNeedle, pivot = center) {
                        val arrowPath = Path().apply {
                            moveTo(center.x, center.y - radius + 58f)
                            lineTo(center.x - 18f, center.y + 18f)
                            lineTo(center.x, center.y - 6f)
                            lineTo(center.x + 18f, center.y + 18f)
                            close()
                        }
                        drawPath(path = arrowPath, color = GoldAccent)
                        // Small Kaaba marker at tip
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(center.x - 10f, center.y - radius + 28f),
                            size = androidx.compose.ui.geometry.Size(20f, 20f)
                        )
                    }

                    drawCircle(color = EmeraldPrimary, radius = 14f, center = center)
                    drawCircle(color = Color.White, radius = 6f, center = center)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Sudut Kiblat", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            "%.1f°".format(reading.qiblaBearingDegrees),
                            style = MaterialTheme.typography.headlineSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text("dari Utara", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Arah HP Saat Ini", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            "%.0f°".format(reading.azimuthDegrees),
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Azimuth", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldContainer.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "Letakkan perangkat mendatar jauh dari benda logam/magnet. Jika arah kurang stabil, gerakkan HP membentuk pola angka 8 untuk mengkalibrasi sensor kompas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
