package dev.marinweis.splashtempo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object PoolColors {
    val Background = Color(0xFFF8FAFC)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF1F5F9)
    val Border = Color(0xFFE2E8F0)
    val Ink = Color(0xFF0F172A)
    val InkMuted = Color(0xFF64748B)
    val PoolBlue = Color(0xFF0284C7)
    val PoolBlueSoft = Color(0xFFE0F2FE)
    val SwimGreen = Color(0xFF16A34A)
    val SwimGreenSoft = Color(0xFFDCFCE7)
    val RestOrange = Color(0xFFEA580C)
    val RestOrangeSoft = Color(0xFFFFEDD5)
}

private val LightPalette = lightColorScheme(
    primary = PoolColors.PoolBlue,
    onPrimary = Color.White,
    primaryContainer = PoolColors.PoolBlueSoft,
    onPrimaryContainer = PoolColors.Ink,
    background = PoolColors.Background,
    onBackground = PoolColors.Ink,
    surface = PoolColors.Surface,
    onSurface = PoolColors.Ink,
    surfaceVariant = PoolColors.SurfaceMuted,
    onSurfaceVariant = PoolColors.InkMuted,
    outline = PoolColors.Border,
)

@Composable
fun SplashTempoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPalette,
        content = content,
    )
}
