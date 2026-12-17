package com.example.caixabankui.data

import androidx.annotation.StringRes
import com.example.caixabankui.R
import java.util.Locale

// ---------------------------------------------------------------------------
// DADES DE PROVA (inventades). L'exercici no demana lògica real: aquestes
// llistes només serveixen per omplir les pantalles. Noms, IBAN i imports són
// ficticis (IBAN amb "ES00 0000" perquè es vegi que no és real).
// ---------------------------------------------------------------------------

/** Perfils d'usuari de l'app: cadascun veu dades i accions diferents. */
enum class UserProfile(@StringRes val loginLabel: Int, @StringRes val typeLabel: Int) {
    PARTICULAR(R.string.login_profile_particular, R.string.profile_type_particular),
    EMPRESA(R.string.login_profile_business, R.string.profile_type_business),
}

data class Account(
    val id: Int,
    val name: String,
    val iban: String,
    val balance: Double,
)

enum class MovementCategory { SALARY, SHOPPING, FOOD, BIZUM, BILLS, TRANSFER }

data class Movement(
    val id: Int,
    val accountId: Int,
    val concept: String,
    val date: String,
    val amount: Double,          // positiu = ingrés, negatiu = despesa
    val category: MovementCategory,
)

data class BankCard(
    val name: String,
    val lastDigits: String,
    val type: String,
    val available: Double,
    val colorStart: Long,        // colors del degradat de la targeta
    val colorEnd: Long,
)

data class Contact(val name: String, val phone: String) {
    /** "Marc Vidal" -> "MV" */
    val initials: String get() = name.split(" ").take(2).joinToString("") { it.first().toString() }
}

object MockData {

    private val particularAccounts = listOf(
        Account(1, "Compte Nòmina", "ES00 0000 •••• 4521", 2_345.67),
        Account(2, "Compte Estalvi", "ES00 0000 •••• 8890", 8_120.00),
    )

    private val businessAccounts = listOf(
        Account(3, "Compte Negoci", "ES00 0000 •••• 1177", 24_580.30),
        Account(4, "Compte Impostos", "ES00 0000 •••• 6402", 6_300.00),
        Account(5, "Pòlissa de crèdit", "ES00 0000 •••• 3015", -1_250.00),
    )

    private val movements = listOf(
        Movement(1, 1, "Nòmina desembre", "15/12/2026", 1_850.00, MovementCategory.SALARY),
        Movement(2, 1, "Supermercat", "14/12/2026", -64.30, MovementCategory.SHOPPING),
        Movement(3, 1, "Bizum de Marc", "13/12/2026", 15.00, MovementCategory.BIZUM),
        Movement(4, 1, "Restaurant", "12/12/2026", -42.50, MovementCategory.FOOD),
        Movement(5, 1, "Rebut electricitat", "10/12/2026", -58.90, MovementCategory.BILLS),
        Movement(6, 1, "Traspàs a Estalvi", "05/12/2026", -200.00, MovementCategory.TRANSFER),
        Movement(7, 1, "Botiga de roba", "03/12/2026", -79.95, MovementCategory.SHOPPING),
        Movement(8, 2, "Traspàs des de Nòmina", "05/12/2026", 200.00, MovementCategory.TRANSFER),
        Movement(9, 2, "Interessos", "01/12/2026", 3.12, MovementCategory.SALARY),
        Movement(10, 3, "Cobrament factura 118", "16/12/2026", 3_400.00, MovementCategory.TRANSFER),
        Movement(11, 3, "Pagament proveïdor", "15/12/2026", -1_280.00, MovementCategory.TRANSFER),
        Movement(12, 3, "Lloguer local", "01/12/2026", -950.00, MovementCategory.BILLS),
        Movement(13, 4, "Liquidació impostos", "11/12/2026", -2_100.00, MovementCategory.BILLS),
        Movement(14, 4, "Traspàs des de Negoci", "02/12/2026", 3_000.00, MovementCategory.TRANSFER),
        Movement(15, 5, "Disposició crèdit", "09/12/2026", -1_250.00, MovementCategory.TRANSFER),
    )

    val cards = listOf(
        BankCard("Targeta Dèbit", "4821", "Dèbit", 2_345.67, 0xFF007EAE, 0xFF0B2A4A),
        BankCard("Targeta Crèdit", "7305", "Crèdit", 3_000.00, 0xFF2B2B2B, 0xFF5A5A5A),
        BankCard("Targeta Online", "1190", "Prepagament", 150.00, 0xFFE4002B, 0xFF8C001A),
    )

    val contacts = listOf(
        Contact("Marc Vidal", "6•• ••• 123"),
        Contact("Júlia Ferrer", "6•• ••• 456"),
        Contact("Pau Serra", "6•• ••• 789"),
        Contact("Anna Soler", "6•• ••• 012"),
        Contact("Jordi Mas", "6•• ••• 345"),
    )

    fun userName(profile: UserProfile): String = when (profile) {
        UserProfile.PARTICULAR -> "Laia Puig"
        UserProfile.EMPRESA -> "Tallers Sol, SL"
    }

    fun accountsFor(profile: UserProfile): List<Account> = when (profile) {
        UserProfile.PARTICULAR -> particularAccounts
        UserProfile.EMPRESA -> businessAccounts
    }

    fun movementsFor(accountId: Int): List<Movement> = movements.filter { it.accountId == accountId }

    /** Els últims moviments de tots els comptes del perfil. */
    fun recentMovements(profile: UserProfile, limit: Int = 6): List<Movement> {
        val ids = accountsFor(profile).map { it.id }
        return movements.filter { it.accountId in ids }.take(limit)
    }
}

/** 2345.67 -> "2.345,67 €" (format espanyol). */
fun Double.toEuro(): String = String.format(Locale.forLanguageTag("es-ES"), "%,.2f €", this)
