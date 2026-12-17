package com.example.caixabankui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.caixabankui.ui.navigation.CaixaBankApp
import com.example.caixabankui.ui.theme.CaixaBankTheme
import com.example.caixabankui.ui.theme.ThemeMode

/**
 * Punt d'entrada de l'app. Només fa dues coses:
 *  1. Guarda l'estat del tema (clar/fosc/dinàmic) perquè el pugui canviar la pantalla Perfil.
 *  2. Embolcalla tota l'app amb CaixaBankTheme.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()   // l'app dibuixa també sota la barra d'estat
        setContent {
            // rememberSaveable: el valor sobreviu a girar el mòbil
            var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
            var dynamicColor by rememberSaveable { mutableStateOf(false) }

            CaixaBankTheme(themeMode = themeMode, dynamicColor = dynamicColor) {
                CaixaBankApp(
                    themeMode = themeMode,
                    onThemeModeChange = { themeMode = it },
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = { dynamicColor = it },
                )
            }
        }
    }
}
