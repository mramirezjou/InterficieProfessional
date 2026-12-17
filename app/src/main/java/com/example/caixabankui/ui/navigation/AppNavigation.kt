package com.example.caixabankui.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.example.caixabankui.R
import com.example.caixabankui.data.MockData
import com.example.caixabankui.data.UserProfile
import com.example.caixabankui.ui.screens.AccountDetailScreen
import com.example.caixabankui.ui.screens.CardsScreen
import com.example.caixabankui.ui.screens.HomeScreen
import com.example.caixabankui.ui.screens.LoginScreen
import com.example.caixabankui.ui.screens.ProfileScreen
import com.example.caixabankui.ui.screens.TransferScreen
import com.example.caixabankui.ui.theme.ThemeMode

/** Totes les pantalles de l'app (excepte el Login). */
enum class Screen(@StringRes val title: Int, val icon: ImageVector) {
    HOME(R.string.nav_home, Icons.Filled.Home),
    TRANSFER(R.string.nav_transfer, Icons.Filled.SwapHoriz),
    CARDS(R.string.nav_cards, Icons.Filled.CreditCard),
    PROFILE(R.string.nav_profile, Icons.Filled.Person),
    ACCOUNT_DETAIL(R.string.title_account_detail, Icons.Filled.AccountBalanceWallet),
}

/** Pantalles que surten a la barra de navegació (el detall NO hi surt). */
private val navigationScreens = listOf(Screen.HOME, Screen.TRANSFER, Screen.CARDS, Screen.PROFILE)

/** Amplada a partir de la qual considerem "pantalla gran" (tauleta o mòbil en horitzontal). */
const val WIDE_BREAKPOINT_DP = 600

/**
 * Arrel de l'app: decideix si es mostra el Login o l'app principal.
 * La navegació és molt simple: una variable d'estat diu quina pantalla es veu.
 */
@Composable
fun CaixaBankApp(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    var loggedIn by rememberSaveable { mutableStateOf(false) }
    var profile by rememberSaveable { mutableStateOf(UserProfile.PARTICULAR) }

    if (!loggedIn) {
        LoginScreen(onLogin = { chosenProfile ->
            profile = chosenProfile
            loggedIn = true
        })
    } else {
        MainScaffold(
            profile = profile,
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            dynamicColor = dynamicColor,
            onDynamicColorChange = onDynamicColorChange,
            onLogout = { loggedIn = false },
        )
    }
}

/**
 * Estructura principal: barra superior + contingut + navegació.
 * DISSENY ADAPTATIU:
 *  - Pantalla estreta (< 600dp): NavigationBar a baix.
 *  - Pantalla ampla  (>= 600dp): NavigationRail al lateral esquerre.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    profile: UserProfile,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
) {
    var currentScreen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var selectedAccountId by rememberSaveable { mutableIntStateOf(-1) }

    // Llegim l'amplada actual de la pantalla en dp. Quan es gira el mòbil, es recalcula sola.
    val isWide = LocalConfiguration.current.screenWidthDp >= WIDE_BREAKPOINT_DP

    // Botó "enrere" del sistema: si no som a Inici, hi tornem en lloc de tancar l'app
    BackHandler(enabled = currentScreen != Screen.HOME) {
        currentScreen = Screen.HOME
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(currentScreen.title)) },
                navigationIcon = {
                    if (currentScreen == Screen.ACCOUNT_DETAIL) {
                        IconButton(onClick = { currentScreen = Screen.HOME }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { /* només visual */ }) {
                        Icon(Icons.Filled.Notifications, contentDescription = stringResource(R.string.notifications))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = {
            if (!isWide) {
                NavigationBar {
                    navigationScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(stringResource(screen.title)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        // innerPadding = espai que ocupen la topBar i la bottomBar (perquè el contingut no quedi tapat)
        Row(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (isWide) {
                NavigationRail(windowInsets = WindowInsets(0, 0, 0, 0)) {
                    navigationScreens.forEach { screen ->
                        NavigationRailItem(
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(stringResource(screen.title)) },
                        )
                    }
                }
            }

            // El contingut ocupa tot l'espai restant de la fila
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                when (currentScreen) {
                    Screen.HOME -> HomeScreen(
                        profile = profile,
                        isWide = isWide,
                        onAccountClick = { account ->
                            selectedAccountId = account.id
                            currentScreen = Screen.ACCOUNT_DETAIL
                        },
                        onNavigate = { currentScreen = it },
                    )

                    Screen.ACCOUNT_DETAIL -> {
                        val account = MockData.accountsFor(profile).firstOrNull { it.id == selectedAccountId }
                        if (account != null) AccountDetailScreen(account = account, isWide = isWide)
                    }

                    Screen.TRANSFER -> TransferScreen(profile = profile)

                    Screen.CARDS -> CardsScreen()

                    Screen.PROFILE -> ProfileScreen(
                        profile = profile,
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        dynamicColor = dynamicColor,
                        onDynamicColorChange = onDynamicColorChange,
                        onLogout = onLogout,
                    )
                }
            }
        }
    }
}
