package com.example.caixabankui.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixabankui.R
import com.example.caixabankui.data.MockData
import com.example.caixabankui.ui.components.BankCardView
import com.example.caixabankui.ui.theme.CaixaBankTheme
import com.example.caixabankui.ui.theme.ThemeMode

/**
 * PANTALLA 5 · TARGETES
 * Carrusel horitzontal de targetes + opcions de la targeta seleccionada (bloquejar, pagament mòbil...).
 */
@Composable
fun CardsScreen() {
    val cards = MockData.cards
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    // Llista observable: quan hi afegim/traiem un element, Compose redibuixa
    val blockedCards = remember { mutableStateListOf<String>() }

    val card = cards[selectedIndex]
    val isBlocked = card.lastDigits in blockedCards

    // remember(selectedIndex): l'estat es reinicia quan es canvia de targeta
    var mobilePay by remember(selectedIndex) { mutableStateOf(true) }
    var onlinePay by remember(selectedIndex) { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            stringResource(R.string.cards_my_cards),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(cards) { index, item ->
                BankCardView(
                    card = item,
                    selected = index == selectedIndex,
                    blocked = item.lastDigits in blockedCards,
                    onClick = { selectedIndex = index },
                    modifier = Modifier.width(300.dp),
                )
            }
        }

        if (isBlocked) {
            Text(
                stringResource(R.string.cards_blocked),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        ElevatedCard(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
        ) {
            OptionSwitch(Icons.Filled.Lock, stringResource(R.string.cards_block), checked = isBlocked) { block ->
                if (block) blockedCards.add(card.lastDigits) else blockedCards.remove(card.lastDigits)
            }
            HorizontalDivider()
            OptionSwitch(Icons.Filled.PhoneAndroid, stringResource(R.string.cards_mobile_pay), checked = mobilePay) {
                mobilePay = it
            }
            HorizontalDivider()
            OptionSwitch(Icons.Filled.Language, stringResource(R.string.cards_online), checked = onlinePay) {
                onlinePay = it
            }
            HorizontalDivider()
            OptionLink(Icons.Filled.Visibility, stringResource(R.string.cards_show_pin))
            HorizontalDivider()
            OptionLink(Icons.Filled.Speed, stringResource(R.string.cards_limits))
        }
    }
}

/** Fila d'opció amb interruptor. ListItem és un component de Material 3 amb 3 zones. */
@Composable
private fun OptionSwitch(icon: ImageVector, title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

/** Fila d'opció que navegaria a una altra pantalla (només visual). */
@Composable
private fun OptionLink(icon: ImageVector, title: String) {
    ListItem(
        headlineContent = { Text(title) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable { },
    )
}

// ---------- PREVISUALITZACIONS: variants de tema ----------

@Preview(name = "Targetes · clar", widthDp = 360, heightDp = 800)
@Composable
private fun CardsLightPreview() {
    CaixaBankTheme(themeMode = ThemeMode.LIGHT) {
        Surface(color = MaterialTheme.colorScheme.background) { CardsScreen() }
    }
}

@Preview(name = "Targetes · fosc", widthDp = 360, heightDp = 800)
@Composable
private fun CardsDarkPreview() {
    CaixaBankTheme(themeMode = ThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background) { CardsScreen() }
    }
}
