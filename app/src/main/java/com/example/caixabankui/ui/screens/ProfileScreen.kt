package com.example.caixabankui.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixabankui.R
import com.example.caixabankui.data.MockData
import com.example.caixabankui.data.UserProfile
import com.example.caixabankui.ui.components.SectionTitle
import com.example.caixabankui.ui.theme.CaixaBankTheme
import com.example.caixabankui.ui.theme.ThemeMode

/**
 * PANTALLA 6 · PERFIL I AJUSTOS
 * Aquí l'usuari canvia el TEMA (sistema / clar / fosc / color dinàmic) en temps real.
 * Fixa't que aquesta pantalla NO guarda el tema: rep el valor i avisa amb un callback
 * (onThemeModeChange). Qui el guarda és MainActivity. Això s'anomena "state hoisting".
 */
@Composable
fun ProfileScreen(
    profile: UserProfile,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
) {
    val name = MockData.userName(profile)
    val transparentItem = ListItemDefaults.colors(containerColor = Color.Transparent)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Capçalera de l'usuari
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        name.take(1),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(profile.typeLabel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // ---------- Aparença ----------
            SectionTitle(stringResource(R.string.profile_appearance))
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.selectableGroup()) {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    role = Role.RadioButton,
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = themeMode == mode, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(mode.label), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                HorizontalDivider()
                val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ListItem(
                    leadingContent = { Icon(Icons.Filled.Palette, contentDescription = null) },
                    headlineContent = { Text(stringResource(R.string.theme_dynamic)) },
                    supportingContent = { Text(stringResource(R.string.theme_dynamic_desc)) },
                    trailingContent = {
                        Switch(
                            checked = dynamicColor,
                            onCheckedChange = onDynamicColorChange,
                            enabled = dynamicAvailable,   // en mòbils antics no es pot activar
                        )
                    },
                    colors = transparentItem,
                )
            }

            // ---------- Idioma ----------
            SectionTitle(stringResource(R.string.profile_language))
            ElevatedCard(Modifier.fillMaxWidth()) {
                ListItem(
                    leadingContent = { Icon(Icons.Filled.Language, contentDescription = null) },
                    headlineContent = { Text(stringResource(R.string.profile_language)) },
                    supportingContent = { Text(stringResource(R.string.profile_language_desc)) },
                    colors = transparentItem,
                )
            }

            Spacer(Modifier.size(8.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.profile_logout))
            }
        }
    }
}

@Preview(name = "Perfil · fosc", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileDarkPreview() {
    CaixaBankTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(UserProfile.PARTICULAR, ThemeMode.DARK, {}, false, {}, {})
        }
    }
}
