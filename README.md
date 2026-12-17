# CaixaBank UI · Disseny d'una aplicació professional amb Jetpack Compose

> Projecte educatiu. És una interfície **inspirada** en l'app de CaixaBank; no té cap relació amb l'entitat.
> Totes les dades (noms, IBAN, imports) són inventades. No s'ha fet servir el logo oficial.

---

## A. Identificació de l'aplicació

**Aplicació de referència:** CaixaBank (app de banca mòbil, Android/iOS).

**Funció:** permet als clients del banc gestionar els seus diners des del mòbil:
consultar comptes i moviments, fer transferències i Bizum, gestionar targetes (bloquejar-les, veure'n el PIN, límits),
i, en el cas de clients empresa, operacions com remeses o pagament d'impostos.

---

## B. Disseny i UI/UX

### Logo i identitat visual
- L'app original té un logo propi (una estrella de colors). **No l'he copiat**: faig servir un cercle blanc amb una estrella genèrica de Material Icons (`BrandLogo` a `ui/components/Components.kt`) i una icona de llançador amb una estrella dibuixada en vector (`res/drawable/ic_launcher_foreground.xml`).
- Identitat: capçaleres en blau amb degradat, targetes blanques amb cantonades arrodonides sobre fons gris clar, icones dins de cercles.

### Paleta de colors
Colors **aproximats** (presos a ull de captures de l'app, no del manual de marca). Són a `ui/theme/Color.kt`.

| Nom | Hex | Ús |
|---|---|---|
| CaixaBlue | `#007EAE` | Color principal (botons, barra superior) |
| CaixaNavy | `#0B2A4A` | Degradats i textos sobre fons clar |
| CaixaSky | `#D6EEF8` | Fons suaus, indicador de navegació |
| CaixaYellow | `#FFC72C` | Accent (vora de la targeta seleccionada) |
| CaixaRed | `#E4002B` | Errors, accions perilloses |
| PositiveGreen | `#2E7D32` | Ingressos |
| LightBackground | `#F4F7FA` | Fons en mode clar |
| DarkBackground | `#0E1620` | Fons en mode fosc |

### Tipografia
- No he pogut confirmar la font corporativa de l'app, així que faig servir la sans-serif del sistema (Roboto).
- L'escala tipogràfica (mides i pesos) és a `ui/theme/Type.kt` i segueix els noms de Material 3 (`headlineMedium`, `titleMedium`, `bodyLarge`...).

### Usabilitat i accessibilitat
- Zones de toc de 48 dp o més (botons d'acció ràpida de 56 dp, botó d'entrar de 52 dp d'alçada).
- `contentDescription` als botons que només tenen icona (mostrar PIN, notificacions, tornar). Les icones decoratives porten `null` perquè TalkBack no les llegeixi.
- Els RadioButton fan servir `Modifier.selectable(role = Role.RadioButton)` i `selectableGroup()`: tota la fila és clicable i el lector de pantalla l'anuncia bé.
- Els ingressos no es distingeixen només pel color verd: també porten el signe `+`.
- Textos en recursos (`strings.xml`) → traduïbles. Català (per defecte) i castellà.
- Mode fosc amb colors revisats (el blau principal és més clar en fosc per tenir contrast).
- El botó "Continuar" de la transferència està desactivat fins que hi ha nom i import.

### Justificació de les decisions de disseny
- **Material 3** com a base: components ja accessibles i fàcils de tematitzar.
- **Barra de navegació inferior amb 4 seccions** (Inici, Operar, Targetes, Perfil), com l'app original.
- **Accions ràpides a Inici**: les operacions més habituals a un toc.
- **Diàleg de confirmació** abans d'enviar diners: evita errors en una acció que no es pot desfer.
- **Perfils diferents**: el perfil Empresa té accions pròpies (Remeses, Impostos) i no té Bizum.

---

## C. Pantalles

| # | Pantalla | Fitxer | Què s'hi fa |
|---|---|---|---|
| 1 | Login | `ui/screens/LoginScreen.kt` | Triar perfil (Particulars/Empreses), usuari, PIN amb botó mostrar/amagar |
| 2 | Inici | `ui/screens/HomeScreen.kt` | Saldo total, accions ràpides, comptes, últims moviments |
| 3 | Detall del compte | `ui/screens/AccountDetailScreen.kt` | Saldo, IBAN, filtres Tots/Ingressos/Despeses |
| 4 | Operar | `ui/screens/TransferScreen.kt` | Pestanyes Transferència i Bizum, confirmació i pantalla d'èxit |
| 5 | Targetes | `ui/screens/CardsScreen.kt` | Carrusel de targetes, bloquejar, pagament mòbil... |
| 6 | Perfil | `ui/screens/ProfileScreen.kt` | Canviar tema (sistema/clar/fosc/dinàmic), idioma, tancar sessió |

**Pantalles del servei (on l'usuari interactua):** Operar (transferència i Bizum) i Targetes (bloqueig i opcions). També el Detall del compte amb els filtres.

**Perfils d'usuari:** Particular i Empresa (es tria al Login). Canvien les dades, les accions ràpides i les pestanyes d'Operar.

**Disseny adaptatiu (2 pantalles):** Inici i Detall del compte.
- Mòbil vertical (< 600 dp): una columna i barra de navegació inferior.
- Pantalla gran / horitzontal (≥ 600 dp): dues columnes i `NavigationRail` lateral.

**Variants de tema (2 pantalles o més):** Inici i Targetes (també Login i Perfil) en clar i fosc. Color dinàmic des de Perfil (Android 12+).

**Captures:** PENDENT. Cal afegir-les abans de lliurar (vegeu "Com fer les captures" més avall).

---

## D. Dificultats i recursos

### Dificultats (exemples, adapta-les a les teves)
- **Colors de Material 3 inesperats:** les `ElevatedCard` sortien de color lila. Motiu: no havia definit els rols `surfaceContainer*` al `lightColorScheme`, i Material 3 hi posa els seus per defecte. Solució: definir-los a `Theme.kt`.
- **Claus repetides a LazyColumn:** comptes i moviments tenien el mateix `id` i la `LazyColumn` falla si dues claus coincideixen. Solució: prefix a la clau (`"acc-${it.id}"`).
- **Ordre dels Modifier:** `fillMaxWidth().widthIn(max = 480.dp)` no limitava l'amplada. L'ordre correcte és `widthIn(max = 480.dp).fillMaxWidth()`.
- **Doble marge a la NavigationRail:** posava un espai a dalt perquè sumava els insets de la barra d'estat dues vegades. Solució: `windowInsets = WindowInsets(0, 0, 0, 0)`.

### Recursos
- Icones: Material Icons (`material-icons-extended`), fonts.google.com/icons.
- Components i temes: documentació oficial de Jetpack Compose i Material 3 (developer.android.com, m3.material.io).
- Colors: aproximats a partir de captures de l'app original.
- Imatges: no se n'utilitzen; tot són vectors i icones.

### Ús d'IA
- L'estructura inicial del projecte i el codi de les pantalles s'han generat ia.


## Mapa del codi (per a l'exposició)

```
app/src/main/
├── AndroidManifest.xml                 → activitat principal i idiomes
├── java/com/example/caixabankui/
│   ├── MainActivity.kt                 → setContent{}, guarda el tema triat
│   ├── data/MockData.kt                → dades inventades + perfils + format d'euros
│   └── ui/
│       ├── theme/  Color.kt · Type.kt · Theme.kt   → paleta, tipografia, clar/fosc/dinàmic
│       ├── components/Components.kt    → peces reutilitzables (AccountCard, MovementItem, BankCardView...)
│       ├── navigation/AppNavigation.kt → Login o app, Scaffold, barra/rail, quina pantalla es veu
│       └── screens/                    → una pantalla per fitxer
└── res/
    ├── values/strings.xml              → textos en català (per defecte)
    ├── values-es/strings.xml           → textos en castellà
    └── xml/locales_config.xml          → idiomes oferts a Android 13+
```

### Com funciona la navegació
No es fa servir cap llibreria: a `AppNavigation.kt` hi ha una variable `currentScreen` (de tipus `Screen`) i un `when` que dibuixa la pantalla que toca. Clicar a la barra canvia la variable → Compose torna a dibuixar.

### Layouts que hi trobaràs
| Layout | On | Per què |
|---|---|---|
| `Column` | gairebé a tot arreu | elements un sota l'altre |
| `Row` | `AccountCard`, `MovementItem`, accions ràpides | elements un al costat de l'altre |
| `Box` | cercles d'icona, `BankCardView`, capçalera Login | superposar o centrar |
| `LazyColumn` | Inici, moviments del detall | llistes amb scroll eficient |
| `LazyRow` | carrusel de targetes, contactes Bizum | llista horitzontal |
| `Scaffold` | `MainScaffold` | estructura amb topBar i bottomBar |

### Modifiers importants
| Modifier | Exemple | Què fa |
|---|---|---|
| `padding` | gairebé a tot arreu | marge interior |
| `fillMaxWidth / fillMaxSize` | targetes, pantalles | ocupar tot l'espai |
| `weight(1f)` | `AccountCard`, dues columnes en pantalla gran | repartir l'espai que sobra |
| `widthIn(max = …)` | formularis | no estirar-se massa en tauletes |
| `clip(CircleShape)` + `background` | cercles d'icona | retallar i pintar |
| `clickable` / `selectable` | accions ràpides, RadioButton | fer clicable (i accessible) |
| `verticalScroll` | Login, Operar, Perfil | scroll a una `Column` normal |
| `aspectRatio(1.586f)` | `BankCardView` | proporció d'una targeta real |
| `alpha` | targeta bloquejada | transparència |
| `then(...)` | vora groga de la targeta | afegir un modifier només si cal |

### Tema
`CaixaBankTheme` (a `Theme.kt`) tria l'esquema de colors segons `themeMode` (sistema/clar/fosc) i `dynamicColor`. Tots els components llegeixen els colors amb `MaterialTheme.colorScheme.xxx`, per això canviar el tema canvia tota l'app.

### Adaptatiu
`isWide = LocalConfiguration.current.screenWidthDp >= 600` (a `AppNavigation.kt`). Aquest valor es passa a `HomeScreen` i `AccountDetailScreen`, que fan un `if (isWide) Row{...} else Column/LazyColumn{...}`.
Alternativa oficial més completa: `currentWindowAdaptiveInfo()` de la llibreria `material3-adaptive`.

---

## Possibles reptes del professor i on tocar

| Repte | On |
|---|---|
| Canviar el color principal | `Color.kt` → `CaixaBlue` |
| Posar una font de Google Fonts | `.ttf` a `res/font/` i canviar `BrandFont` a `Type.kt` |
| Afegir un text o traduir-lo | `values/strings.xml` **i** `values-es/strings.xml` |
| Afegir un idioma (anglès) | crear `values-en/strings.xml` i afegir `<locale android:name="en"/>` a `locales_config.xml` |
| Afegir una pantalla nova | nou valor a l'enum `Screen`, afegir-lo a `navigationScreens` i un cas al `when` de `MainScaffold` |
| Afegir un camp al formulari | `TransferForm` a `TransferScreen.kt`: nova variable `rememberSaveable` + `OutlinedTextField` |
| Afegir un compte o moviment | `MockData.kt` |
| Canviar el punt de tall adaptatiu | `WIDE_BREAKPOINT_DP` a `AppNavigation.kt` |
| Tres columnes en pantalles molt grans | a `HomeScreen`, afegir un altre cas (p. ex. `screenWidthDp >= 1200`) |
| Canviar les cantonades | `AppShapes` a `Theme.kt` |
| Nova opció a Targetes | afegir un `OptionSwitch(...)` a `CardsScreen` |

---

## Com executar-lo
1. Obrir la carpeta amb **Android Studio** (File › Open). Si demana actualitzar Gradle o el plugin d'Android, accepta-ho.
2. Executar en un emulador (mòbil) i, per a l'adaptatiu, en un emulador de tauleta o girant el mòbil.
3. Les **previsualitzacions** (`@Preview`) són al final de cada fitxer de pantalla: obre el fitxer i prem *Split* per veure mòbil/tauleta i clar/fosc sense executar.

### Captures
<img width="570" height="1266" alt="imagen" src="https://github.com/user-attachments/assets/92fa63b9-7022-41f0-b7d9-064613b05eac" />

<img width="597" height="1263" alt="imagen" src="https://github.com/user-attachments/assets/1d70b327-0000-457a-9072-a1fd44c43e5b" />

<img width="577" height="1261" alt="imagen" src="https://github.com/user-attachments/assets/720f5903-e086-4787-a305-1d25b09a62b4" />

<img width="567" height="1257" alt="imagen" src="https://github.com/user-attachments/assets/338b36a0-9b88-4493-88da-54c459a31cc0" />




