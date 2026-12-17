package com.example.caixabankui.ui.theme

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.caixabankui.R

/** Opcions de tema que l'usuari pot triar a la pantalla Perfil. */
enum class ThemeMode(@StringRes val label: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark),
}

// Esquema de colors del MODE CLAR.
// Cada "rol" (primary, surface...) és el que fan servir els components de Material 3.
// Per exemple: Button usa primary, NavigationBar usa surfaceContainer, ElevatedCard usa surfaceContainerLow.
private val LightColors = lightColorScheme(
    primary = CaixaBlue,
    onPrimary = Color.White,
    primaryContainer = CaixaSky,
    onPrimaryContainer = CaixaNavy,
    secondary = CaixaNavy,
    onSecondary = Color.White,
    secondaryContainer = CaixaSky,          // indicador de la barra de navegació i xips seleccionats
    onSecondaryContainer = CaixaNavy,
    tertiary = PositiveGreen,               // l'usem per als imports positius
    onTertiary = Color.White,
    error = CaixaRed,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = Color.White,
    onSurface = LightOnBackground,
    surfaceVariant = Color(0xFFE7ECF2),
    onSurfaceVariant = Color(0xFF5A6570),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,      // fons de les ElevatedCard
    surfaceContainer = Color.White,         // fons de la NavigationBar
    surfaceContainerHigh = Color(0xFFF1F4F8),
    surfaceContainerHighest = Color(0xFFE7ECF2),
    outline = Color(0xFF8A96A3),
    outlineVariant = Color(0xFFD5DCE3),
)

// Esquema de colors del MODE FOSC.
private val DarkColors = darkColorScheme(
    primary = DarkBlue,
    onPrimary = Color(0xFF00344A),
    primaryContainer = CaixaBlueDark,
    onPrimaryContainer = CaixaSky,
    secondary = Color(0xFFB8C8DA),
    onSecondary = CaixaNavy,
    secondaryContainer = Color(0xFF2A3A4C),
    onSecondaryContainer = Color(0xFFD6E3F0),
    tertiary = PositiveGreenDark,
    onTertiary = Color(0xFF003910),
    error = Color(0xFFFF8A80),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = Color(0xFF243140),
    onSurfaceVariant = Color(0xFFB0BCC8),
    surfaceContainerLowest = Color(0xFF0B121A),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF1A2633),
    surfaceContainerHigh = Color(0xFF223040),
    surfaceContainerHighest = Color(0xFF2A394A),
    outline = Color(0xFF8A96A3),
    outlineVariant = Color(0xFF33414F),
)

// Formes (cantonades arrodonides) que fan servir els components
val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
)

/**
 * Tema de l'aplicació. Embolcalla tot el contingut i decideix quins colors fer servir.
 *
 * @param themeMode    sistema / clar / fosc (ho tria l'usuari a Perfil)
 * @param dynamicColor si és true i el mòbil és Android 12+, agafa els colors del fons de pantalla
 */
@Composable
fun CaixaBankTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when {
        // Color dinàmic (Material You): només existeix a partir d'Android 12 (API 31 = S)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
