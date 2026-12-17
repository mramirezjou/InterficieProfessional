package com.example.caixabankui.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixabankui.R
import com.example.caixabankui.data.Account
import com.example.caixabankui.data.MockData
import com.example.caixabankui.data.Movement
import com.example.caixabankui.data.UserProfile
import com.example.caixabankui.data.toEuro
import com.example.caixabankui.ui.components.AccountCard
import com.example.caixabankui.ui.components.MovementItem
import com.example.caixabankui.ui.components.QuickActionButton
import com.example.caixabankui.ui.components.SectionTitle
import com.example.caixabankui.ui.navigation.Screen
import com.example.caixabankui.ui.theme.CaixaBankTheme
import com.example.caixabankui.ui.theme.ThemeMode

/**
 * PANTALLA 2 · INICI (posició global)
 * Salutació, saldo total, accions ràpides, comptes i últims moviments.
 *
 * ADAPTATIVA:
 *  - Mòbil (isWide = false): tot en una sola columna amb scroll.
 *  - Pantalla gran (isWide = true): dues columnes (comptes a l'esquerra, moviments a la dreta).
 */
@Composable
fun HomeScreen(
    profile: UserProfile,
    isWide: Boolean,
    onAccountClick: (Account) -> Unit,
    onNavigate: (Screen) -> Unit,
) {
    val accounts = MockData.accountsFor(profile)
    val movements = MockData.recentMovements(profile)

    if (isWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Columna esquerra (weight 1f = la meitat de l'amplada)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Greeting(profile) }
                item { TotalBalanceCard(accounts) }
                item { QuickActions(profile, onNavigate) }
                item { SectionTitle(stringResource(R.string.home_accounts)) }
                items(accounts, key = { "acc-${it.id}" }) { account ->
                    AccountCard(account, onClick = { onAccountClick(account) })
                }
            }
            // Columna dreta (l'altra meitat)
            RecentMovementsCard(
                movements = movements,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    } else {
        // LazyColumn: llista que només dibuixa els elements visibles (eficient amb llistes llargues)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Greeting(profile) }
            item { TotalBalanceCard(accounts) }
            item { QuickActions(profile, onNavigate) }
            item { SectionTitle(stringResource(R.string.home_accounts)) }
            // La "key" ha de ser única dins de tota la llista
            items(accounts, key = { "acc-${it.id}" }) { account ->
                AccountCard(account, onClick = { onAccountClick(account) })
            }
            item { RecentMovementsCard(movements) }
        }
    }
}

@Composable
private fun Greeting(profile: UserProfile) {
    Column {
        Text(
            stringResource(R.string.home_greeting, MockData.userName(profile)),
            style = MaterialTheme.typography.headlineSmall,
        )
        // Etiqueta del perfil (Particular / Empresa)
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.padding(top = 4.dp),
        ) {
            Text(
                stringResource(profile.typeLabel),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

/** Targeta gran amb degradat i el saldo total. */
@Composable
private fun TotalBalanceCard(accounts: List<Account>) {
    val total = accounts.sumOf { it.balance }
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(listOf(colors.primary, colors.secondary)),
                shape = MaterialTheme.shapes.large,
            )
            .padding(20.dp),
    ) {
        Column {
            Text(
                stringResource(R.string.home_total_balance),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary.copy(alpha = 0.85f),
            )
            Text(total.toEuro(), style = MaterialTheme.typography.headlineMedium, color = colors.onPrimary)
            Text(
                stringResource(R.string.home_accounts_count, accounts.size),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onPrimary.copy(alpha = 0.85f),
            )
        }
    }
}

private data class QuickAction(val icon: ImageVector, @StringRes val label: Int, val target: Screen?)

/** Fila de botons d'acció ràpida. Canvien segons el perfil d'usuari. */
@Composable
private fun QuickActions(profile: UserProfile, onNavigate: (Screen) -> Unit) {
    val actions = when (profile) {
        UserProfile.PARTICULAR -> listOf(
            QuickAction(Icons.Filled.SwapHoriz, R.string.action_transfer, Screen.TRANSFER),
            QuickAction(Icons.Filled.PhoneAndroid, R.string.action_bizum, Screen.TRANSFER),
            QuickAction(Icons.Filled.CreditCard, R.string.action_cards, Screen.CARDS),
            QuickAction(Icons.Filled.Receipt, R.string.action_bills, null),
        )
        UserProfile.EMPRESA -> listOf(
            QuickAction(Icons.Filled.SwapHoriz, R.string.action_transfer, Screen.TRANSFER),
            QuickAction(Icons.Filled.Payments, R.string.action_remittances, null),
            QuickAction(Icons.Filled.CreditCard, R.string.action_cards, Screen.CARDS),
            QuickAction(Icons.Filled.AccountBalance, R.string.action_taxes, null),
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,   // reparteix l'espai entre els botons
    ) {
        actions.forEach { action ->
            QuickActionButton(
                icon = action.icon,
                label = stringResource(action.label),
                onClick = { action.target?.let(onNavigate) },
            )
        }
    }
}

@Composable
private fun RecentMovementsCard(movements: List<Movement>, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            SectionTitle(stringResource(R.string.home_recent))
            movements.forEachIndexed { index, movement ->
                MovementItem(movement)
                if (index < movements.lastIndex) HorizontalDivider()
            }
        }
    }
}

// ---------- PREVISUALITZACIONS: variants de mida i de tema ----------

@Preview(name = "Inici · mòbil · clar", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun HomePhoneLightPreview() {
    CaixaBankTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreen(UserProfile.PARTICULAR, isWide = false, onAccountClick = {}, onNavigate = {})
        }
    }
}

@Preview(name = "Inici · mòbil · fosc", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun HomePhoneDarkPreview() {
    CaixaBankTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreen(UserProfile.PARTICULAR, isWide = false, onAccountClick = {}, onNavigate = {})
        }
    }
}

@Preview(name = "Inici · tauleta horitzontal · empresa", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun HomeTabletPreview() {
    CaixaBankTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreen(UserProfile.EMPRESA, isWide = true, onAccountClick = {}, onNavigate = {})
        }
    }
}
