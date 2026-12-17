package com.example.caixabankui.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.caixabankui.R
import com.example.caixabankui.data.Account
import com.example.caixabankui.data.Contact
import com.example.caixabankui.data.MockData
import com.example.caixabankui.data.UserProfile
import com.example.caixabankui.data.toEuro

/**
 * PANTALLA 4 · OPERAR (Transferència i Bizum)
 * És la pantalla on més s'interactua amb el servei: formularis, selecció, diàleg de confirmació.
 * El perfil EMPRESA no té Bizum, només la pestanya de Transferència.
 */
@Composable
fun TransferScreen(profile: UserProfile) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }

    val tabs = when (profile) {
        UserProfile.PARTICULAR -> listOf(R.string.transfer_tab_transfer, R.string.transfer_tab_bizum)
        UserProfile.EMPRESA -> listOf(R.string.transfer_tab_transfer)
    }

    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        selectedTab = index
                        done = false
                    },
                    text = { Text(stringResource(title)) },
                )
            }
        }

        when {
            done -> SuccessContent(onNewOperation = { done = false })
            selectedTab == 0 -> TransferForm(MockData.accountsFor(profile), onConfirmed = { done = true })
            else -> BizumForm(onConfirmed = { done = true })
        }
    }
}

/** Contenidor comú dels formularis: scroll + amplada màxima centrada (bo per a tauletes). */
@Composable
private fun FormContainer(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun TransferForm(accounts: List<Account>, onConfirmed: () -> Unit) {
    var fromId by rememberSaveable { mutableIntStateOf(accounts.first().id) }
    var iban by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var concept by rememberSaveable { mutableStateOf("") }
    var instant by rememberSaveable { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    FormContainer {
        Text(stringResource(R.string.transfer_from), style = MaterialTheme.typography.titleSmall)

        // Llista de comptes amb RadioButton. selectableGroup + selectable = accessible per a TalkBack
        Column(Modifier.selectableGroup()) {
            accounts.forEach { account ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .selectable(
                            selected = fromId == account.id,
                            onClick = { fromId = account.id },
                            role = Role.RadioButton,
                        )
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = fromId == account.id, onClick = null)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(account.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            account.iban,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(account.balance.toEuro(), style = MaterialTheme.typography.titleSmall)
                }
            }
        }

        OutlinedTextField(
            value = iban,
            onValueChange = { iban = it.uppercase() },
            label = { Text(stringResource(R.string.transfer_iban)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.transfer_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        AmountField(amount, onChange = { amount = it })
        OutlinedTextField(
            value = concept,
            onValueChange = { concept = it },
            label = { Text(stringResource(R.string.transfer_concept)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.transfer_instant), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.transfer_instant_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = instant, onCheckedChange = { instant = it })
        }

        Button(
            onClick = { showDialog = true },
            enabled = name.isNotBlank() && amount.isNotBlank(),   // botó desactivat fins que hi ha dades
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(stringResource(R.string.transfer_continue))
        }
    }

    if (showDialog) {
        ConfirmDialog(
            text = stringResource(R.string.transfer_confirm_text, "$amount €", name),
            onConfirm = {
                showDialog = false
                onConfirmed()
            },
            onDismiss = { showDialog = false },
        )
    }
}

@Composable
private fun BizumForm(onConfirmed: () -> Unit) {
    var selectedContact by rememberSaveable { mutableStateOf<String?>(null) }
    var amount by rememberSaveable { mutableStateOf("") }
    var concept by rememberSaveable { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    FormContainer {
        Text(stringResource(R.string.bizum_contacts), style = MaterialTheme.typography.titleSmall)

        // LazyRow: llista horitzontal amb scroll
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(MockData.contacts) { contact ->
                ContactAvatar(
                    contact = contact,
                    selected = contact.name == selectedContact,
                    onClick = { selectedContact = contact.name },
                )
            }
        }

        Text(
            text = selectedContact?.let { stringResource(R.string.bizum_send_to, it) }
                ?: stringResource(R.string.bizum_select_contact),
            style = MaterialTheme.typography.titleMedium,
        )

        AmountField(amount, onChange = { amount = it })
        OutlinedTextField(
            value = concept,
            onValueChange = { concept = it },
            label = { Text(stringResource(R.string.transfer_concept)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { showDialog = true },
            enabled = selectedContact != null && amount.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(stringResource(R.string.bizum_send))
        }
    }

    if (showDialog) {
        ConfirmDialog(
            text = stringResource(R.string.transfer_confirm_text, "$amount €", selectedContact.orEmpty()),
            onConfirm = {
                showDialog = false
                onConfirmed()
            },
            onDismiss = { showDialog = false },
        )
    }
}

/** Cercle amb les inicials del contacte. Si està seleccionat, canvia de color. */
@Composable
private fun ContactAvatar(contact: Contact, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (selected) colors.primary else colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                contact.initials,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) colors.onPrimary else colors.onPrimaryContainer,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(contact.name.substringBefore(" "), style = MaterialTheme.typography.labelMedium)
    }
}

/** Camp d'import: només deixa escriure números i coma/punt, i mostra el teclat numèric. */
@Composable
private fun AmountField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { text -> onChange(text.filter { it.isDigit() || it == ',' || it == '.' }) },
        label = { Text(stringResource(R.string.transfer_amount)) },
        suffix = { Text("€") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ConfirmDialog(text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.transfer_confirm_title)) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** Pantalla d'èxit després de confirmar l'operació. */
@Composable
private fun SuccessContent(onNewOperation: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(96.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.transfer_done), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.transfer_done_desc),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onNewOperation) { Text(stringResource(R.string.transfer_new)) }
    }
}
