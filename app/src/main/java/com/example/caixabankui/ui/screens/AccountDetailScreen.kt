package com.example.caixabankui.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixabankui.R
import com.example.caixabankui.data.Account
import com.example.caixabankui.data.MockData
import com.example.caixabankui.data.Movement
import com.example.caixabankui.data.UserProfile
import com.example.caixabankui.data.toEuro
import com.example.caixabankui.ui.components.MovementItem
import com.example.caixabankui.ui.theme.CaixaBankTheme
import com.example.caixabankui.ui.theme.ThemeMode

/** Filtres de la llista de moviments. */
enum class MovementFilter(@StringRes val label: Int) {
    ALL(R.string.filter_all),
    INCOME(R.string.filter_income),
    EXPENSES(R.string.filter_expenses),
}

/**
 * PANTALLA 3 · DETALL DEL COMPTE
 * Saldo, IBAN, accions i moviments amb filtres (Tots / Ingressos / Despeses).
 *
 * ADAPTATIVA:
 *  - Mòbil: capçalera a dalt i llista a sota.
 *  - Pantalla gran: capçalera i filtres a l'esquerra (40%), llista a la dreta (60%).
 */
@Composable
fun AccountDetailScreen(account: Account, isWide: Boolean) {
    var filter by rememberSaveable { mutableStateOf(MovementFilter.ALL) }

    // Apliquem el filtre triat a la llista de moviments del compte
    val movements = MockData.movementsFor(account.id).filter {
        when (filter) {
            MovementFilter.ALL -> true
            MovementFilter.INCOME -> it.amount > 0
            MovementFilter.EXPENSES -> it.amount < 0
        }
    }

    if (isWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = Modifier.weight(0.4f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AccountHeader(account)
                AccountActions()
                FilterRow(filter, onFilterChange = { filter = it })
            }
            MovementList(
                movements,
                Modifier
                    .weight(0.6f)
                    .fillMaxHeight(),
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AccountHeader(account)
            AccountActions()
            FilterRow(filter, onFilterChange = { filter = it })
            // weight(1f): la llista ocupa tota l'alçada que queda i fa scroll per dins
            MovementList(movements, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AccountHeader(account: Account) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(colors.primary, colors.secondary)), MaterialTheme.shapes.large)
            .padding(20.dp),
    ) {
        Text(account.name, style = MaterialTheme.typography.titleMedium, color = colors.onPrimary)
        Text(account.iban, style = MaterialTheme.typography.bodySmall, color = colors.onPrimary.copy(alpha = 0.85f))
        Spacer(Modifier.size(12.dp))
        Text(stringResource(R.string.detail_balance), style = MaterialTheme.typography.bodySmall, color = colors.onPrimary.copy(alpha = 0.85f))
        Text(account.balance.toEuro(), style = MaterialTheme.typography.headlineMedium, color = colors.onPrimary)
    }
}

@Composable
private fun AccountActions() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledTonalButton(onClick = { }, modifier = Modifier.weight(1f)) {
            Icon(Icons.Filled.SwapHoriz, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_transfer))
        }
        OutlinedButton(onClick = { }, modifier = Modifier.weight(1f)) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.detail_share_iban))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterRow(selected: MovementFilter, onFilterChange: (MovementFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MovementFilter.entries.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onFilterChange(option) },
                label = { Text(stringResource(option.label)) },
                leadingIcon = if (selected == option) {
                    { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun MovementList(movements: List<Movement>, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        LazyColumn(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            item {
                Text(
                    stringResource(R.string.detail_movements),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            if (movements.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.detail_no_movements),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            items(movements, key = { it.id }) { movement ->
                MovementItem(movement)
                HorizontalDivider()
            }
        }
    }
}

// ---------- PREVISUALITZACIONS ----------

private val previewAccount = MockData.accountsFor(UserProfile.PARTICULAR).first()

@Preview(name = "Detall · mòbil", widthDp = 360, heightDp = 800)
@Composable
private fun DetailPhonePreview() {
    CaixaBankTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background) {
            AccountDetailScreen(previewAccount, isWide = false)
        }
    }
}

@Preview(name = "Detall · tauleta horitzontal · fosc", widthDp = 1280, heightDp = 800)
@Composable
private fun DetailTabletDarkPreview() {
    CaixaBankTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background) {
            AccountDetailScreen(previewAccount, isWide = true)
        }
    }
}
