package com.example.caixabankui.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caixabankui.data.Account
import com.example.caixabankui.data.BankCard
import com.example.caixabankui.data.Movement
import com.example.caixabankui.data.MovementCategory
import com.example.caixabankui.data.toEuro
import com.example.caixabankui.ui.theme.CaixaBlue
import com.example.caixabankui.ui.theme.CaixaYellow

// ---------------------------------------------------------------------------
// COMPONENTS REUTILITZABLES: peces petites que es fan servir a diverses pantalles.
// ---------------------------------------------------------------------------

/** Logo SUBSTITUT: cercle blanc amb una estrella. No és el logo oficial. */
@Composable
fun BrandLogo(size: Dp = 72.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)            // retalla en forma de cercle...
            .background(Color.White),     // ...i pinta el fons blanc dins del cercle
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,    // decoratiu: el lector de pantalla no l'ha de llegir
            tint = CaixaBlue,
            modifier = Modifier.size(size * 0.6f),
        )
    }
}

/** Títol de secció ("Els meus comptes", "Últims moviments"...). */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}

/** Botó rodó d'acció ràpida de la pantalla d'Inici (Transferir, Bizum...). */
@Composable
fun QuickActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)   // tota la columna és clicable
            .width(80.dp)
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)                // 56dp > 48dp: mida mínima de toc recomanada
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Targeta amb la informació d'un compte. Clicable: porta al detall. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountCard(account: Account, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.AccountBalanceWallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(Modifier.width(12.dp))
            // weight(1f): aquesta columna ocupa tot l'espai que sobra i empeny el saldo a la dreta
            Column(Modifier.weight(1f)) {
                Text(account.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    account.iban,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                account.balance.toEuro(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Icona segons la categoria del moviment. */
fun categoryIcon(category: MovementCategory): ImageVector = when (category) {
    MovementCategory.SALARY -> Icons.Filled.Payments
    MovementCategory.SHOPPING -> Icons.Filled.ShoppingCart
    MovementCategory.FOOD -> Icons.Filled.Restaurant
    MovementCategory.BIZUM -> Icons.Filled.PhoneAndroid
    MovementCategory.BILLS -> Icons.Filled.Receipt
    MovementCategory.TRANSFER -> Icons.Filled.SwapHoriz
}

/** Una fila de moviment: icona · concepte i data · import. */
@Composable
fun MovementItem(movement: Movement, modifier: Modifier = Modifier) {
    val isIncome = movement.amount > 0
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                categoryIcon(movement.category),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                movement.concept,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                movement.date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = (if (isIncome) "+" else "") + movement.amount.toEuro(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            // Ingressos en verd (tertiary). No depenem NOMÉS del color: també hi ha el signe "+"
            color = if (isIncome) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Dibuix d'una targeta bancària amb degradat. */
@Composable
fun BankCardView(
    card: BankCard,
    selected: Boolean,
    blocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .alpha(if (blocked) 0.45f else 1f)      // targeta bloquejada = semitransparent
            .aspectRatio(1.586f)                     // proporció d'una targeta real (85,6 × 54 mm)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(card.colorStart), Color(card.colorEnd))))
            // .then(...) afegeix un modifier només si es compleix la condició
            .then(if (selected) Modifier.border(3.dp, CaixaYellow, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,   // dalt, mig i baix
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(card.name, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Icon(Icons.Filled.Contactless, contentDescription = null, tint = Color.White)
            }
            Text(
                "•••• •••• •••• ${card.lastDigits}",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                letterSpacing = 2.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(card.type, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    Text(card.available.toEuro(), color = Color.White, style = MaterialTheme.typography.titleSmall)
                }
                if (blocked) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}
