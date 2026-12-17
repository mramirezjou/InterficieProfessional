package com.example.caixabankui.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// PALETA DE COLORS
// Els colors de marca són APROXIMATS (presos a ull de captures de l'app,
// no del manual de marca oficial). Si vols més fidelitat, agafa'ls amb un
// comptagotes sobre una captura i substitueix els valors hexadecimals.
// Format: 0xAARRGGBB  (AA = opacitat, FF = opac)
// ---------------------------------------------------------------------------

// Colors de marca
val CaixaBlue = Color(0xFF007EAE)      // blau principal
val CaixaBlueDark = Color(0xFF005A7D)  // blau fosc (contenidors en mode fosc)
val CaixaNavy = Color(0xFF0B2A4A)      // blau marí (textos i degradats)
val CaixaSky = Color(0xFFD6EEF8)       // blau cel (fons suaus)
val CaixaYellow = Color(0xFFFFC72C)    // groc de l'estrella (accent)
val CaixaRed = Color(0xFFE4002B)       // vermell de l'estrella (errors)

// Verd per als imports positius (ingressos)
val PositiveGreen = Color(0xFF2E7D32)
val PositiveGreenDark = Color(0xFF81C784)

// Neutres mode clar
val LightBackground = Color(0xFFF4F7FA)
val LightOnBackground = Color(0xFF1A1C1E)

// Neutres mode fosc
val DarkBlue = Color(0xFF6CC4EC)       // blau més clar: en fons fosc necessita més lluminositat
val DarkBackground = Color(0xFF0E1620)
val DarkSurface = Color(0xFF16212D)
val DarkOnBackground = Color(0xFFE2E6EA)
