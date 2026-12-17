package com.example.caixabankui.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixabankui.R
import com.example.caixabankui.data.UserProfile
import com.example.caixabankui.ui.components.BrandLogo
import com.example.caixabankui.ui.theme.CaixaBankTheme
import com.example.caixabankui.ui.theme.CaixaBlue
import com.example.caixabankui.ui.theme.CaixaNavy
import com.example.caixabankui.ui.theme.ThemeMode

/**
 * PANTALLA 1 · LOGIN
 * Capçalera blava amb el logo + formulari. Permet triar el perfil (Particulars / Empreses).
 * No hi ha validació real: qualsevol dada deixa entrar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLogin: (UserProfile) -> Unit) {
    // ESTAT de la pantalla: el que escriu l'usuari
    var user by rememberSaveable { mutableStateOf("") }
    var pin by rememberSaveable { mutableStateOf("") }
    var pinVisible by rememberSaveable { mutableStateOf(false) }
    var profile by rememberSaveable { mutableStateOf(UserProfile.PARTICULAR) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),   // permet fer scroll si el teclat tapa
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ---------- Capçalera amb degradat ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(CaixaNavy, CaixaBlue)))
                .statusBarsPadding()          // deixa lloc per a la barra d'estat
                .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BrandLogo()
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.brand_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Text(
                    stringResource(R.string.login_welcome),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }

        // ---------- Formulari ----------
        // widthIn(max = 480.dp) ABANS de fillMaxWidth: en una tauleta el formulari no s'estira de cantó a cantó
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Selector de perfil (diferents perfils d'usuari)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UserProfile.entries.forEach { option ->
                    FilterChip(
                        selected = profile == option,
                        onClick = { profile = option },
                        label = { Text(stringResource(option.loginLabel)) },
                    )
                }
            }

            OutlinedTextField(
                value = user,
                onValueChange = { user = it },
                label = { Text(stringResource(R.string.login_user)) },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 8) pin = it.filter(Char::isDigit) },
                label = { Text(stringResource(R.string.login_pin)) },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { pinVisible = !pinVisible }) {
                        Icon(
                            if (pinVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            // Accessibilitat: el lector de pantalla diu què fa el botó
                            contentDescription = stringResource(if (pinVisible) R.string.login_hide_pin else R.string.login_show_pin),
                        )
                    }
                },
                visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { onLogin(profile) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(stringResource(R.string.login_button))
            }

            OutlinedButton(
                onClick = { onLogin(profile) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Fingerprint, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.login_biometric))
            }

            TextButton(
                onClick = { /* només visual */ },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(stringResource(R.string.login_forgot))
            }
        }
    }
}

// ---------- PREVISUALITZACIONS (panell "Split/Design" d'Android Studio) ----------

@Preview(name = "Login · clar", widthDp = 360, heightDp = 800)
@Composable
private fun LoginLightPreview() {
    CaixaBankTheme(themeMode = ThemeMode.LIGHT) { LoginScreen(onLogin = {}) }
}

@Preview(name = "Login · fosc", widthDp = 360, heightDp = 800)
@Composable
private fun LoginDarkPreview() {
    CaixaBankTheme(themeMode = ThemeMode.DARK) { LoginScreen(onLogin = {}) }
}
