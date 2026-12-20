package id.or.ciko.muhammadiyah.muh1bahagia.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Muh1LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = EmeraldSecondary,
    onSecondary = SurfaceWhite,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = EmeraldOnContainer,
    tertiary = GoldAccent,
    onTertiary = SurfaceWhite,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = GoldOnContainer,
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = OutlineLight,
    outlineVariant = OutlineSubtle,
    error = StatusDanger,
    onError = SurfaceWhite,
    errorContainer = StatusDangerContainer,
    onErrorContainer = StatusDanger
)

private object ColorTokens {
    val SecondaryContainer = EmeraldContainer
}

val Muh1Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Muh1BahagiaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = Muh1LightColorScheme,
        typography = Muh1Typography,
        shapes = Muh1Shapes,
        content = content
    )
}
