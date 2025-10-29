# TEIL 3: LIFECYCLE & STATE MANAGEMENT
## Reactive UI mit StateFlow und Recomposition
### Dauer: 40-65 Minuten | Folien 29-48

---

## Folie 29: Lifecycle & State - Übersicht
### Die Grundlagen reaktiver UIs

```
┌────────────────────────────────────────────────────────────┐
│         LIFECYCLE & STATE MANAGEMENT                       │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  🔄 STATE                                                  │
│  • Was ist State?                                          │
│  • remember vs. ViewModel                                  │
│  • Mutable vs. Immutable State                             │
│  • State Hoisting Pattern                                  │
│                                                            │
│  ♻️ RECOMPOSITION                                          │
│  • Wie funktioniert Recomposition?                         │
│  • Smart Recomposition                                     │
│  • Welche Composables werden neu gerendert?               │
│  • Performance-Optimierung                                 │
│                                                            │
│  📊 STATEFLOW                                              │
│  • StateFlow vs. LiveData                                  │
│  • collectAsState() für UI                                 │
│  • Unidirectional Data Flow                                │
│  • Thread-Safety                                           │
│                                                            │
│  ⚡ SIDE EFFECTS                                           │
│  • LaunchedEffect                                          │
│  • DisposableEffect                                        │
│  • SideEffect                                              │
│  • Wann welchen Effect verwenden?                          │
│                                                            │
└────────────────────────────────────────────────────────────┘
```

#### 🎯 Zentrale Fragen

1. **Was ist State?**
   - Daten, die sich über die Zeit ändern können
   - Beeinflussen die UI-Darstellung

2. **Wann wird die UI neu gerendert?**
   - Bei State-Änderungen
   - Automatisch durch Recomposition

3. **Wie überleben Daten Configuration Changes?**
   - ViewModel überlebt Rotation
   - remember nur für Recomposition

4. **Wie funktioniert Recomposition?**
   - Compose überwacht State
   - Nur betroffene Composables werden neu gerendert

#### 📂 Relevante Dateien
- `PokemonListViewModel.kt` - StateFlow & State Management
- `PokemonListScreen.kt` - collectAsState() & UI State
- `PokemonDetailViewModel.kt` - Einfaches State-Beispiel

---

## Folie 30: Was ist State?
### Die Grundlage reaktiver UIs

#### 📖 Definition

> **State** = Jeder Wert, der sich über die Zeit ändern kann und die UI beeinflusst.

#### 🎯 Beispiele aus dem Alltag

```kotlin
// 1. Loading State
var isLoading = true  // Später: false

// 2. Liste von Daten
var pokemonList = emptyList<Pokemon>()  // Später: 150 Pokemon

// 3. Textfeld-Eingabe
var searchQuery = ""  // Später: "pikachu"

// 4. Toggle-Zustand
var isDarkMode = false  // Später: true

// 5. Zähler
var clickCount = 0  // Später: 1, 2, 3, ...
```

#### 🔄 State im Projekt

```kotlin
// PokemonListViewModel.kt:24-25
private val _uiState = MutableStateFlow<PokemonListUiState>(
    PokemonListUiState.Loading  // ← Initial State
)

// State ändert sich über die Zeit:
_uiState.value = PokemonListUiState.Loading       // Schritt 1: Laden beginnt
_uiState.value = PokemonListUiState.Success(list) // Schritt 2: Daten geladen
_uiState.value = PokemonListUiState.Error(msg)    // Oder: Fehler aufgetreten
```

#### 🎨 State beeinflusst UI

```kotlin
// PokemonListScreen.kt:51-70
when (val state = uiState) {
    is PokemonListUiState.Loading -> {
        // State = Loading → Zeige Spinner
        CircularProgressIndicator()
    }
    is PokemonListUiState.Success -> {
        // State = Success → Zeige Liste
        PokemonList(pokemonList = state.pokemonList)
    }
    is PokemonListUiState.Error -> {
        // State = Error → Zeige Fehlermeldung
        ErrorMessage(message = state.message)
    }
}
```

#### 🔍 State vs. Konstante

```kotlin
// ❌ KEIN State: Ändert sich nie
val appName = "Pokedex"
val maxPokemon = 150

// ✅ State: Kann sich ändern
var isLoading by remember { mutableStateOf(true) }
var pokemonList by remember { mutableStateOf(emptyList<Pokemon>()) }
```

#### 🌊 State Flow im Projekt

```
User öffnet App
    ↓
ViewModel initialisiert
    ↓
State = Loading
    ↓ (UI zeigt Spinner)
    ↓
API-Call startet
    ↓
Antwort erhalten
    ↓
State = Success(150 Pokemon)
    ↓ (UI zeigt Liste)
    ↓
User klickt auf Pokemon
    ↓
Navigation zur Detail-Seite
    ↓
State bleibt erhalten (ViewModel lebt!)
    ↓
User rotiert Gerät
    ↓
State bleibt erhalten (ViewModel überlebt!)
```

#### 💡 Warum ist State wichtig?

**Ohne State Management:**
```kotlin
// Imperatives UI Update (alt, schlecht)
textView.text = "Pikachu"
imageView.visibility = View.VISIBLE
button.setOnClickListener { loadMore() }

// Problem: UI und Daten können out-of-sync sein!
```

**Mit State Management:**
```kotlin
// Deklaratives UI (modern, gut)
@Composable
fun PokemonScreen(uiState: UiState) {
    when (uiState) {
        is Loading -> Spinner()
        is Success -> PokemonList(uiState.data)
    }
}

// UI ist IMMER konsistent mit State!
```

---

## Folie 31: remember - Lokaler State
### State für Recomposition

#### 🎯 Was macht remember?

> `remember` speichert einen Wert über Recompositions hinweg.

#### 📝 Grundlagen

```kotlin
@Composable
fun Counter() {
    // ❌ FALSCH: State geht bei Recomposition verloren
    var count = 0

    Button(onClick = { count++ }) {
        Text("Count: $count")  // Zeigt immer 0!
    }
}

@Composable
fun Counter() {
    // ✅ RICHTIG: State überlebt Recomposition
    var count by remember { mutableStateOf(0) }

    Button(onClick = { count++ }) {
        Text("Count: $count")  // Zeigt 0, 1, 2, 3...
    }
}
```

#### 🔄 Wie funktioniert remember?

```
Erste Composition:
┌──────────────────────────────────────┐
│ Counter() wird aufgerufen            │
│ remember { mutableStateOf(0) }       │
│   → Compose erstellt State           │
│   → State wird gespeichert           │
│   → Wert: 0                          │
└──────────────────────────────────────┘

User klickt Button:
┌──────────────────────────────────────┐
│ count++ wird ausgeführt              │
│   → State ändert sich: 0 → 1         │
│   → Recomposition wird getriggert    │
└──────────────────────────────────────┘

Recomposition:
┌──────────────────────────────────────┐
│ Counter() wird ERNEUT aufgerufen     │
│ remember { mutableStateOf(0) }       │
│   → Compose findet existierenden State│
│   → State wird NICHT neu erstellt    │
│   → Wert: 1 (gespeicherter Wert!)   │
└──────────────────────────────────────┘
```

#### 🎨 remember mit Key

```kotlin
@Composable
fun PokemonDetail(pokemonId: Int) {
    // remember mit Key: Wird neu erstellt wenn pokemonId sich ändert
    val pokemon = remember(pokemonId) {
        loadPokemon(pokemonId)  // Nur neu laden wenn ID sich ändert
    }

    Text("Pokemon: ${pokemon.name}")
}

// Ohne Key:
val pokemon = remember { loadPokemon(pokemonId) }
// → Wird nur EINMAL beim ersten Render geladen!

// Mit Key:
val pokemon = remember(pokemonId) { loadPokemon(pokemonId) }
// → Wird neu geladen wenn pokemonId sich ändert!
```

#### 📊 remember Varianten

```kotlin
// 1. remember mit mutableStateOf (häufigster Fall)
var text by remember { mutableStateOf("") }

// 2. remember für teure Berechnungen
val sortedList = remember(pokemonList) {
    pokemonList.sortedBy { it.name }  // Nur neu sortieren wenn Liste sich ändert
}

// 3. remember für Objekt-Instanzen
val scrollState = rememberScrollState()
val coroutineScope = rememberCoroutineScope()

// 4. rememberSaveable (überlebt auch Configuration Changes!)
var count by rememberSaveable { mutableStateOf(0) }
// → Überlebt Rotation, Process Death, etc.
```

#### ⚠️ Wichtig: remember überlebt NICHT Configuration Changes

```kotlin
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }
    // Problem: Bei Rotation geht count verloren!
}

// Lösung 1: rememberSaveable
var count by rememberSaveable { mutableStateOf(0) }
// → Überlebt Rotation

// Lösung 2: ViewModel (später in Teil 4)
val viewModel: CounterViewModel = viewModel()
val count by viewModel.count.collectAsState()
// → Überlebt Rotation UND ist besser für Business Logic
```

#### 🎯 Wann remember verwenden?

✅ **Verwende remember für:**
- UI-spezifischer State (Scroll-Position, Textfeld-Focus)
- Animationen
- Temporary State während User-Interaktion
- State der NICHT Configuration Changes überleben muss

❌ **NICHT remember verwenden für:**
- Daten von API/Datenbank
- Business Logic State
- State der Configuration Changes überleben soll
- → Dafür: ViewModel mit StateFlow!

---

## Folie 32: Recomposition verstehen
### Wie Compose die UI aktualisiert

#### 🔄 Was ist Recomposition?

> **Recomposition** = Der Prozess, bei dem Compose Composable Functions erneut aufruft, wenn sich State ändert, um die UI zu aktualisieren.

#### 📊 Recomposition Flow

```
┌────────────────────────────────────────────────────────┐
│  1. State ändert sich                                  │
│     count = 0 → count = 1                              │
└──────────────────┬─────────────────────────────────────┘
                   │
                   ↓
┌────────────────────────────────────────────────────────┐
│  2. Compose erkennt State-Änderung                     │
│     "count hat sich geändert!"                         │
└──────────────────┬─────────────────────────────────────┘
                   │
                   ↓
┌────────────────────────────────────────────────────────┐
│  3. Compose markiert betroffene Composables            │
│     Counter() verwendet count → markieren!             │
└──────────────────┬─────────────────────────────────────┘
                   │
                   ↓
┌────────────────────────────────────────────────────────┐
│  4. Recomposition der markierten Composables           │
│     Counter() wird ERNEUT aufgerufen                   │
└──────────────────┬─────────────────────────────────────┘
                   │
                   ↓
┌────────────────────────────────────────────────────────┐
│  5. UI wird aktualisiert                               │
│     Text zeigt jetzt "Count: 1"                        │
└────────────────────────────────────────────────────────┘
```

#### 🎯 Smart Recomposition

**Compose ist SMART: Nur betroffene Teile werden neu gerendert!**

```kotlin
@Composable
fun MyScreen() {
    var count by remember { mutableStateOf(0) }

    Column {
        // A: Verwendet count → wird recomposed
        Text("Count: $count")

        // B: Verwendet count NICHT → wird NICHT recomposed
        Text("Static Text")

        // C: Verwendet count → wird recomposed
        Button(onClick = { count++ }) {
            Text("Clicked $count times")
        }
    }
}

// Bei count-Änderung:
// ✅ Text A wird neu gerendert (verwendet count)
// ❌ Text B wird NICHT neu gerendert (verwendet count nicht)
// ✅ Button C wird neu gerendert (verwendet count)
// ❌ Column wird NICHT neu gerendert (ist nur Container)
```

#### 📊 Recomposition Scope

```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            // A: Nicht betroffen von uiState-Änderungen
            TopAppBar(title = { Text("Pokedex") })
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            // B: Wird recomposed bei uiState-Änderungen
            when (val state = uiState) {
                is Loading -> CircularProgressIndicator()
                is Success -> PokemonList(state.pokemonList)
                is Error -> ErrorMessage(state.message)
            }
        }
    }
}

// Bei uiState-Änderung (Loading → Success):
// ❌ Scaffold wird NICHT recomposed
// ❌ TopAppBar wird NICHT recomposed
// ✅ Box-Inhalt (when) wird recomposed
// ✅ CircularProgressIndicator wird entfernt
// ✅ PokemonList wird neu erstellt
```

#### 🎨 Praktisches Beispiel: Pokemon-Liste

```kotlin
// Projekt: PokemonListScreen.kt
@Composable
fun PokemonList(
    pokemonList: List<Pokemon>,  // ← State Parameter
    onPokemonClick: (Pokemon) -> Unit
) {
    LazyColumn {
        items(pokemonList) { pokemon ->  // ← Beobachtet pokemonList
            PokemonListItem(pokemon, onClick = { onPokemonClick(pokemon) })
        }
    }
}

// Szenario 1: pokemonList ändert sich (leer → 150 Pokemon)
// ✅ PokemonList wird recomposed
// ✅ LazyColumn erkennt neue Items
// ✅ Nur NEUE PokemonListItems werden erstellt

// Szenario 2: pokemonList bleibt gleich
// ❌ PokemonList wird NICHT recomposed
// ❌ Keine neuen PokemonListItems
```

#### ⚡ Performance: Recomposition vermeiden

```kotlin
// ❌ SCHLECHT: Instabile Lambdas triggern unnötige Recomposition
@Composable
fun MyButton(onClick: () -> Unit) {
    Button(onClick = onClick) { Text("Click") }
}

@Composable
fun Parent() {
    MyButton(onClick = { println("Clicked") })  // Neue Lambda bei jeder Recomposition!
}

// ✅ BESSER: Stabile Referenz
@Composable
fun Parent() {
    val onClick = remember { { println("Clicked") } }  // Lambda wird nur einmal erstellt
    MyButton(onClick = onClick)
}

// ✅ ODER: Composable mit stable Parameter
@Composable
fun Parent(onButtonClick: () -> Unit) {  // Von außen übergeben
    MyButton(onClick = onButtonClick)
}
```

#### 🔍 Recomposition debuggen

```kotlin
// Füge Logs hinzu um Recomposition zu tracken
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }

    println("Counter recomposed! count = $count")  // Debug-Log

    Button(onClick = { count++ }) {
        Text("Count: $count")
    }
}

// Output beim ersten Render:
// Counter recomposed! count = 0

// Output nach Button-Klick:
// Counter recomposed! count = 1
```

---

## Folie 33: Configuration Changes Problem
### Warum remember nicht ausreicht

#### 📱 Was sind Configuration Changes?

**Configuration Changes** = Änderungen an der Gerätekonfiguration, die zum Neustart der Activity führen.

**Beispiele:**
- 🔄 **Bildschirm-Rotation** (Portrait ↔ Landscape)
- 🌍 **Sprache ändern** (Deutsch → Englisch)
- 📐 **Display-Größe ändern** (Foldable Devices)
- 🌓 **Dark Mode Toggle** (Hell → Dunkel)
- ⌨️ **Tastatur ausfahren** (Slide-out Keyboard)

#### ❌ Problem mit remember

```kotlin
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }

    Column {
        Text("Count: $count")
        Button(onClick = { count++ }) {
            Text("Increment")
        }
    }
}

// Test-Szenario:
// 1. App starten → count = 0
// 2. Button klicken 5x → count = 5
// 3. Gerät rotieren 📱 → 🔄
// 4. count = 0 !!! 😱
// State ist verloren!
```

#### 🔄 Was passiert bei Rotation?

```
Portrait-Mode:
┌─────────────────────────┐
│ MainActivity            │
│  └─ Composables         │
│     └─ Counter()        │
│        └─ count = 5     │
└─────────────────────────┘

User rotiert Gerät →

Android:
┌─────────────────────────┐
│ MainActivity.onDestroy()│  ← Activity wird zerstört!
│   → Alle Composables    │
│      werden entfernt    │
│   → remember State      │
│      geht verloren! 💥  │
└─────────────────────────┘

Landscape-Mode:
┌─────────────────────────┐
│ MainActivity.onCreate() │  ← Activity neu erstellt!
│  └─ Composables         │
│     └─ Counter()        │
│        └─ count = 0 ⚠️  │  ← Zurück auf Initial Value!
└─────────────────────────┘
```

#### 💡 Lösung 1: rememberSaveable

```kotlin
@Composable
fun Counter() {
    // rememberSaveable überlebt Configuration Changes!
    var count by rememberSaveable { mutableStateOf(0) }

    Column {
        Text("Count: $count")
        Button(onClick = { count++ }) {
            Text("Increment")
        }
    }
}

// Test-Szenario:
// 1. App starten → count = 0
// 2. Button klicken 5x → count = 5
// 3. Gerät rotieren 📱 → 🔄
// 4. count = 5 ✅
// State bleibt erhalten!
```

#### 🔍 Wie funktioniert rememberSaveable?

```kotlin
// rememberSaveable nutzt Bundle (wie Activity.onSaveInstanceState)
var count by rememberSaveable { mutableStateOf(0) }

// Intern:
// 1. Bei Configuration Change:
//    → Compose speichert count in Bundle
//    → Bundle: { "count" -> 5 }
//
// 2. Nach Configuration Change:
//    → Compose restauriert count aus Bundle
//    → count = 5 ✅
```

#### ⚠️ Einschränkungen von rememberSaveable

```kotlin
// ✅ Funktioniert mit Primitive Types
var count by rememberSaveable { mutableStateOf(0) }          // Int
var text by rememberSaveable { mutableStateOf("") }          // String
var isChecked by rememberSaveable { mutableStateOf(false) }  // Boolean

// ❌ Funktioniert NICHT mit komplexen Objekten (ohne Parcelable)
var pokemon by rememberSaveable { mutableStateOf(Pokemon(...)) }  // Error!

// ✅ Funktioniert mit Parcelable/Serializable
@Parcelize
data class Pokemon(...) : Parcelable

var pokemon by rememberSaveable { mutableStateOf(Pokemon(...)) }  // OK!

// ❌ Funktioniert NICHT mit großen Datenmengen
var pokemonList by rememberSaveable { mutableStateOf(list150Pokemon) }  // Bundle zu groß!
```

#### 🏗️ Lösung 2: ViewModel (BEST PRACTICE)

```kotlin
// ViewModel überlebt Configuration Changes automatisch!
class PokemonListViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<PokemonListUiState>(Loading)
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()  // Wird nur EINMAL aufgerufen!
    }
}

@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    // uiState überlebt Rotation automatisch!
    when (uiState) {
        is Loading -> CircularProgressIndicator()
        is Success -> PokemonList(uiState.pokemonList)
    }
}

// Test-Szenario:
// 1. App starten → loadPokemon() lädt 150 Pokemon
// 2. State = Success(150 Pokemon)
// 3. Gerät rotieren 📱 → 🔄
// 4. State = Success(150 Pokemon) ✅
// 5. loadPokemon() wird NICHT erneut aufgerufen! ✅
```

#### 📊 Vergleich: remember vs rememberSaveable vs ViewModel

| Feature | remember | rememberSaveable | ViewModel |
|---------|----------|------------------|-----------|
| **Überlebt Recomposition** | ✅ Ja | ✅ Ja | ✅ Ja |
| **Überlebt Rotation** | ❌ Nein | ✅ Ja | ✅ Ja |
| **Überlebt Process Death** | ❌ Nein | ✅ Ja | ❌ Nein* |
| **Komplexe Objekte** | ✅ Ja | ⚠️ Nur Parcelable | ✅ Ja |
| **Große Datenmengen** | ✅ Ja | ❌ Bundle-Limit | ✅ Ja |
| **Business Logic** | ❌ Nein | ❌ Nein | ✅ Ja |
| **Testbarkeit** | ❌ Schwer | ❌ Schwer | ✅ Einfach |

*ViewModel mit SavedStateHandle kann auch Process Death überleben

#### 🎯 Entscheidungsbaum

```
Brauchst du State?
    ↓ Ja
Überlebt State Configuration Changes?
    ↓ Nein → remember
    ↓ Ja
Ist es UI-State (Scroll, Focus, etc.)?
    ↓ Ja → rememberSaveable
    ↓ Nein
Ist es Business Logic / API Daten?
    ↓ Ja → ViewModel + StateFlow ✅
```

---

## Folie 34: StateFlow - Reactive Streams
### Modern State Management

#### 📊 Was ist StateFlow?

> **StateFlow** = Ein Observable State Container der immer einen aktuellen Wert hat und Änderungen an Collector propagiert.

**Key Features:**
- 🔄 Hot Stream (immer aktiv)
- 📦 Hat immer einen Wert (nicht nullable)
- 🎯 Nur neueste Werte (conflated)
- 🧵 Thread-safe

#### 🎨 StateFlow im Projekt

```kotlin
// PokemonListViewModel.kt:24-25
class PokemonListViewModel : ViewModel() {
    // 1. Private MutableStateFlow (nur ViewModel kann ändern)
    private val _uiState = MutableStateFlow<PokemonListUiState>(
        PokemonListUiState.Loading  // Initial Value
    )

    // 2. Public immutable StateFlow (UI kann nur lesen)
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    private fun loadPokemon() {
        // State ändern
        _uiState.value = PokemonListUiState.Loading

        apiService.getPokemonList(...).enqueue { response ->
            // State ändern bei Success
            _uiState.value = PokemonListUiState.Success(pokemonList)
        }
    }
}
```

#### 🔄 StateFlow Flow Diagram

```
ViewModel                          UI (Composable)
┌──────────────────────┐          ┌──────────────────────┐
│ MutableStateFlow     │          │ collectAsState()     │
│ (private)            │          │                      │
│  _uiState ───┐       │          │                      │
│              │       │          │                      │
│              ↓       │          │                      │
│  StateFlow   │       │  emit    │  collect             │
│  (public)    ├───────┼──────────┼─────→ uiState       │
│  uiState     │       │          │                      │
└──────────────────────┘          │  when (uiState) {    │
        ↑                         │    is Loading -> ... │
        │                         │    is Success -> ... │
        │ ändern                  │  }                   │
        │                         └──────────────────────┘
   loadPokemon()                          ↓
        │                           Recomposition
        │                           bei Änderung
```

#### 🎯 Verwendung in Composable

```kotlin
// PokemonListScreen.kt:33
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    // collectAsState() konvertiert StateFlow → State
    val uiState by viewModel.uiState.collectAsState()

    // UI reagiert automatisch auf Änderungen
    when (val state = uiState) {
        is PokemonListUiState.Loading -> {
            CircularProgressIndicator()
        }
        is PokemonListUiState.Success -> {
            PokemonList(pokemonList = state.pokemonList, ...)
        }
        is PokemonListUiState.Error -> {
            ErrorMessage(message = state.message, ...)
        }
    }
}
```

#### 🔍 collectAsState() im Detail

```kotlin
val uiState by viewModel.uiState.collectAsState()

// Was passiert hier?
// 1. collectAsState() startet Collection von StateFlow
// 2. Aktueller Wert wird als Compose State gespeichert
// 3. Bei jeder StateFlow-Emission:
//    → Compose State wird aktualisiert
//    → Recomposition wird getriggert
//    → UI wird neu gerendert

// Lifecycle-aware!
// - Startet bei onStart()
// - Stoppt bei onStop()
// - Automatisches Cleanup!
```

#### 📊 MutableStateFlow vs. StateFlow

```kotlin
// MutableStateFlow: Read + Write
private val _uiState = MutableStateFlow<UiState>(Loading)
_uiState.value = Success(data)  // ✅ Kann ändern

// StateFlow: Read Only
val uiState: StateFlow<UiState> = _uiState.asStateFlow()
uiState.value = Success(data)  // ❌ Compiler Error: val cannot be reassigned

// Pattern: Private Mutable, Public Immutable
class ViewModel {
    private val _state = MutableStateFlow(...)  // Nur intern änderbar
    val state: StateFlow = _state.asStateFlow()  // Für UI read-only
}
```

#### 🎯 Warum StateFlow statt LiveData?

**LiveData (alt):**
```kotlin
// LiveData
private val _pokemonList = MutableLiveData<List<Pokemon>>()
val pokemonList: LiveData<List<Pokemon>> = _pokemonList

// In Composable
val pokemonList by viewModel.pokemonList.observeAsState(initial = emptyList())

// Probleme:
// ❌ Nullable Werte (observeAsState kann null zurückgeben)
// ❌ Braucht initial value
// ❌ Android-spezifisch (nicht Multiplatform)
// ❌ Nicht für Coroutines optimiert
```

**StateFlow (modern):**
```kotlin
// StateFlow
private val _pokemonList = MutableStateFlow<List<Pokemon>>(emptyList())
val pokemonList: StateFlow<List<Pokemon>> = _pokemonList.asStateFlow()

// In Composable
val pokemonList by viewModel.pokemonList.collectAsState()

// Vorteile:
// ✅ Non-nullable (immer ein Wert)
// ✅ Initial value in Constructor
// ✅ Kotlin Multiplatform
// ✅ Coroutines-basiert
// ✅ Besser für Compose
```

#### 🔄 Hot vs Cold Flows

```kotlin
// StateFlow = HOT Flow
val stateFlow = MutableStateFlow(0)
// → Ist IMMER aktiv
// → Hat immer einen aktuellen Wert
// → Mehrere Collector teilen sich die Emissions

// Flow = COLD Flow
val flow = flow {
    emit(1)
    emit(2)
}
// → Startet erst bei Collection
// → Jeder Collector bekommt eigene Emissions
// → Für einmalige Operationen (z.B. API-Calls)
```

#### ⚡ Conflated - Nur letzte Emission

```kotlin
val stateFlow = MutableStateFlow(0)

// Thread 1: Schnelle Änderungen
stateFlow.value = 1  // Emission 1
stateFlow.value = 2  // Emission 2
stateFlow.value = 3  // Emission 3

// UI Collector:
// → Bekommt nur: 3 (neuester Wert!)
// → 1 und 2 werden "übersprungen" (conflated)

// Vorteil: UI muss nicht jede Zwischenstufe rendern
// → Performance-Optimierung!
```

---

## Folie 35: Sealed Classes für UI State
### Type-Safe State Representation

#### 🎯 Warum Sealed Classes?

**Problem ohne Sealed Classes:**
```kotlin
// ❌ SCHLECHT: Mehrere Booleans
var isLoading = false
var hasError = false
var errorMessage = ""
var pokemonList = emptyList<Pokemon>()

// Probleme:
// - Inkonsistente States möglich: isLoading=true UND hasError=true
// - Vergessene Fälle: if (isLoading) ... else if (hasError) ... // Was wenn beide false?
// - Nicht typsicher
```

**Lösung mit Sealed Class:**
```kotlin
// ✅ GUT: Sealed Class
sealed class PokemonListUiState {
    object Loading : PokemonListUiState()
    data class Success(val pokemonList: List<Pokemon>) : PokemonListUiState()
    data class Error(val message: String) : PokemonListUiState()
}

// Vorteile:
// ✅ Nur EIN State zur Zeit möglich
// ✅ Type-safe
// ✅ Exhaustive when (Compiler prüft alle Fälle)
```

#### 📦 Sealed Class im Projekt

```kotlin
// PokemonListViewModel.kt:137-141
sealed class PokemonListUiState {
    object Loading : PokemonListUiState()
    data class Success(val pokemonList: List<Pokemon>) : PokemonListUiState()
    data class Error(val message: String) : PokemonListUiState()
}

// Verwendung im ViewModel:
_uiState.value = PokemonListUiState.Loading
_uiState.value = PokemonListUiState.Success(pokemonList)
_uiState.value = PokemonListUiState.Error("Network error")
```

#### 🎨 Exhaustive when Expression

```kotlin
// PokemonListScreen.kt:51-70
when (val state = uiState) {
    is PokemonListUiState.Loading -> {
        CircularProgressIndicator(
            modifier = Modifier.align(Alignment.Center)
        )
    }
    is PokemonListUiState.Success -> {
        PokemonList(
            pokemonList = state.pokemonList,  // Smart Cast!
            onPokemonClick = onPokemonClick
        )
    }
    is PokemonListUiState.Error -> {
        ErrorMessage(
            message = state.message,  // Smart Cast!
            onRetry = { viewModel.retry() },
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
// Compiler prüft: Alle Fälle behandelt? ✅
```

#### 🔍 Smart Cast

```kotlin
when (val state = uiState) {
    is Success -> {
        // Compiler weiß: state ist Success
        val list = state.pokemonList  // ✅ Zugriff auf pokemonList
        // val msg = state.message  // ❌ Compiler Error: message existiert nicht in Success
    }
    is Error -> {
        // Compiler weiß: state ist Error
        val msg = state.message  // ✅ Zugriff auf message
        // val list = state.pokemonList  // ❌ Compiler Error
    }
}
```

#### 📊 Sealed Class Varianten

```kotlin
// 1. Object für State ohne Daten
object Loading : UiState()
object Empty : UiState()

// 2. Data Class für State mit Daten
data class Success(val data: List<Pokemon>) : UiState()
data class Error(val message: String, val throwable: Throwable?) : UiState()

// 3. Class mit Methoden (selten)
class Refreshing(val currentData: List<Pokemon>) : UiState() {
    fun updateData(newData: List<Pokemon>) = Refreshing(newData)
}
```

#### 🎯 Erweiterte State Patterns

```kotlin
// Pattern 1: Loading mit Progress
sealed class UiState {
    object Idle : UiState()
    data class Loading(val progress: Float) : UiState()  // 0.0 - 1.0
    data class Success(val data: List<Pokemon>) : UiState()
    data class Error(val message: String) : UiState()
}

// Pattern 2: Success mit Cache-Info
sealed class UiState {
    object Loading : UiState()
    data class Success(
        val data: List<Pokemon>,
        val isFromCache: Boolean,
        val lastUpdated: Long
    ) : UiState()
    data class Error(val message: String) : UiState()
}

// Pattern 3: Partial States (Loading + Daten)
sealed class UiState {
    object Loading : UiState()
    data class Success(val data: List<Pokemon>) : UiState()
    data class Refreshing(val currentData: List<Pokemon>) : UiState()  // Zeige Daten + Spinner
    data class Error(val message: String, val cachedData: List<Pokemon>?) : UiState()  // Fehler + alte Daten
}
```

#### 💡 Nested Sealed Classes

```kotlin
sealed class UiState {
    sealed class Loading : UiState() {
        object Initial : Loading()
        data class WithProgress(val progress: Float) : Loading()
    }

    sealed class Success : UiState() {
        data class WithData(val data: List<Pokemon>) : Success()
        object Empty : Success()
    }

    sealed class Error : UiState() {
        data class Network(val message: String) : Error()
        data class Server(val code: Int, val message: String) : Error()
        object Unknown : Error()
    }
}

// Verwendung:
when (state) {
    is UiState.Loading.Initial -> ShowFullscreenSpinner()
    is UiState.Loading.WithProgress -> ShowProgressBar(state.progress)
    is UiState.Success.WithData -> ShowList(state.data)
    is UiState.Success.Empty -> ShowEmptyState()
    is UiState.Error.Network -> ShowNetworkError(state.message)
    is UiState.Error.Server -> ShowServerError(state.code)
    is UiState.Error.Unknown -> ShowGenericError()
}
```

#### ⚖️ Sealed Class vs Enum

```kotlin
// Enum: Feste Werte, keine zusätzlichen Daten
enum class LoadingState {
    IDLE, LOADING, SUCCESS, ERROR
}

// ❌ Problem: Wie Error-Message speichern?
var state = LoadingState.ERROR
var errorMessage = ""  // Separate Variable nötig!

// Sealed Class: Unterschiedliche Daten pro State
sealed class LoadingState {
    object Idle : LoadingState()
    object Loading : LoadingState()
    data class Success(val data: Any) : LoadingState()
    data class Error(val message: String) : LoadingState()  // ✅ Message in State!
}
```

---

## Folie 36: State Hoisting Pattern
### State nach oben verschieben

#### 🎯 Was ist State Hoisting?

> **State Hoisting** = State wird vom Child nach oben in den Parent verschoben, um ihn von mehreren Componenten nutzbar zu machen.

#### 📊 Problem: State im Child

```kotlin
// ❌ PROBLEM: State ist im Child gefangen
@Composable
fun SearchField() {
    var query by remember { mutableStateOf("") }

    TextField(
        value = query,
        onValueChange = { query = it }
    )
}

@Composable
fun MyScreen() {
    SearchField()
    // ❌ Problem: Wie komme ich an query ran?
    // ❌ Kann nicht filtern, nicht speichern, nicht tracken
}
```

#### ✅ Lösung: State Hoisting

```kotlin
// ✅ State im Parent
@Composable
fun MyScreen() {
    var query by remember { mutableStateOf("") }  // State hier!

    Column {
        SearchField(
            query = query,                    // State runter
            onQueryChange = { query = it }    // Event hoch
        )

        // Jetzt können wir query verwenden!
        FilteredList(query = query)
    }
}

// Stateless Composable
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange
    )
}
```

#### 🎨 Projekt-Beispiel

```kotlin
// PokemonListScreen.kt
@Composable
fun PokemonListScreen(
    onPokemonClick: (Pokemon) -> Unit,  // ← Event-Handler von Parent
    viewModel: PokemonListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is Success -> {
            PokemonList(
                pokemonList = state.pokemonList,
                onPokemonClick = onPokemonClick  // ← Weitergeben
            )
        }
        // ...
    }
}

@Composable
fun PokemonList(
    pokemonList: List<Pokemon>,
    onPokemonClick: (Pokemon) -> Unit  // ← Erhält Handler
) {
    LazyColumn {
        items(pokemonList) { pokemon ->
            PokemonListItem(
                pokemon = pokemon,
                onClick = { onPokemonClick(pokemon) }  // ← Weitergeben
            )
        }
    }
}

@Composable
fun PokemonListItem(
    pokemon: Pokemon,
    onClick: () -> Unit  // ← Erhält Handler
) {
    Card(modifier = Modifier.clickable(onClick = onClick)) {
        // ...
    }
}
```

#### 🔄 Datenfluss: State Down, Events Up

```
┌─────────────────────────────────────────────────┐
│              ParentScreen                        │
│                                                  │
│  var query by remember { mutableStateOf("") }   │
│                                                  │
└──────────────┬──────────────────┬───────────────┘
               │                  │
        query  │                  │ event
      (State)  ↓                  ↑ (onQueryChange)
               │                  │
┌──────────────┴──────────────────┴───────────────┐
│              SearchField                         │
│                                                  │
│  TextField(                                      │
│      value = query,           ← State rein      │
│      onValueChange = { ... }  ← Event raus      │
│  )                                               │
└──────────────────────────────────────────────────┘
```

**Prinzip:**
- **State flows DOWN** (Parent → Child)
- **Events flow UP** (Child → Parent)

#### 🎯 Vorteile von State Hoisting

```kotlin
// Mit State Hoisting:
@Composable
fun SearchScreen() {
    var query by remember { mutableStateOf("") }

    Column {
        SearchField(query, onQueryChange = { query = it })

        // ✅ Kann State verwenden für:
        // - Filtern
        FilteredList(query)

        // - Speichern
        Button(onClick = { saveQuery(query) }) { Text("Save") }

        // - Tracking
        LaunchedEffect(query) { analytics.track("search", query) }

        // - Reset
        Button(onClick = { query = "" }) { Text("Clear") }
    }
}
```

#### 📊 Stateful vs Stateless Composables

```kotlin
// STATEFUL: Verwaltet eigenen State
@Composable
fun StatefulCounter() {
    var count by remember { mutableStateOf(0) }  // ← Eigener State

    Button(onClick = { count++ }) {
        Text("Count: $count")
    }
}

// STATELESS: Erhält State von außen
@Composable
fun StatelessCounter(
    count: Int,
    onIncrement: () -> Unit
) {
    Button(onClick = onIncrement) {
        Text("Count: $count")
    }
}

// Wann was verwenden?
// Stateful: Einfache, isolierte Components
// Stateless: Wiederverwendbare, testbare Components
```

#### 💡 Best Practice

```kotlin
// Pattern: Biete BEIDE Varianten an!

// 1. Stateful (für einfache Verwendung)
@Composable
fun SearchField() {
    var query by remember { mutableStateOf("") }
    StatelessSearchField(query = query, onQueryChange = { query = it })
}

// 2. Stateless (für volle Kontrolle)
@Composable
fun StatelessSearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange
    )
}

// User kann wählen:
SearchField()  // Einfach, wenn State egal
StatelessSearchField(myQuery, { myQuery = it })  // Kontrolle über State
```

---

## Folie 37: Side Effects - LaunchedEffect
### Effekte in Composables

#### 🎯 Was sind Side Effects?

> **Side Effects** = Operationen, die außerhalb der Composable Function wirken (API-Calls, Navigation, Logging, etc.)

**Problem:**
```kotlin
// ❌ FALSCH: Side Effect direkt im Composable Body
@Composable
fun MyScreen(viewModel: MyViewModel) {
    viewModel.loadData()  // ❌ Wird bei JEDER Recomposition aufgerufen!

    Text("Content")
}

// Bei 10 Recompositions → loadData() wird 10x aufgerufen! 😱
```

#### ✅ Lösung: LaunchedEffect

```kotlin
// ✅ RICHTIG: Side Effect in LaunchedEffect
@Composable
fun MyScreen(viewModel: MyViewModel) {
    LaunchedEffect(Unit) {  // Wird nur EINMAL aufgerufen
        viewModel.loadData()
    }

    Text("Content")
}

// Bei 10 Recompositions → loadData() wird 1x aufgerufen! ✅
```

#### 🔄 LaunchedEffect mit Key

```kotlin
@Composable
fun PokemonDetail(pokemonId: Int, viewModel: PokemonViewModel) {
    // Wird neu aufgerufen wenn pokemonId sich ändert
    LaunchedEffect(pokemonId) {
        viewModel.loadPokemon(pokemonId)
    }

    Text("Pokemon #$pokemonId")
}

// Szenario:
// 1. pokemonId = 1 → loadPokemon(1)
// 2. Recomposition → KEIN neuer Call
// 3. pokemonId = 2 → loadPokemon(2) ← NEU wegen Key-Änderung
```

#### 📊 Key-Parameter verstehen

```kotlin
// Unit Key: Nur beim ersten Render
LaunchedEffect(Unit) {
    println("Runs once")
}

// Single Key: Wenn Key sich ändert
LaunchedEffect(pokemonId) {
    println("Runs when pokemonId changes")
}

// Multiple Keys: Wenn EINER sich ändert
LaunchedEffect(pokemonId, language) {
    println("Runs when pokemonId OR language changes")
}

// Key = State: Trigger bei State-Änderung
var searchQuery by remember { mutableStateOf("") }
LaunchedEffect(searchQuery) {
    if (searchQuery.isNotEmpty()) {
        delay(500)  // Debounce
        search(searchQuery)
    }
}
```

#### 🎯 Praktische Beispiele

**1. Einmaliges Laden beim Start**
```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    // Nicht nötig im Projekt (ViewModel.init lädt schon)
    // Aber für Demo:
    LaunchedEffect(Unit) {
        println("Screen opened")
        analytics.logScreenView("PokemonList")
    }

    val uiState by viewModel.uiState.collectAsState()
    // ...
}
```

**2. Tracking bei State-Änderung**
```kotlin
@Composable
fun SearchScreen() {
    var query by remember { mutableStateOf("") }

    LaunchedEffect(query) {
        if (query.isNotEmpty()) {
            analytics.track("search", query)
        }
    }

    TextField(value = query, onValueChange = { query = it })
}
```

**3. Auto-Refresh**
```kotlin
@Composable
fun LiveScore(matchId: Int, viewModel: ScoreViewModel) {
    LaunchedEffect(matchId) {
        while (true) {
            viewModel.refreshScore(matchId)
            delay(5000)  // Alle 5 Sekunden
        }
    }
    // Automatisches Canceling beim Leave!
}
```

**4. Navigation nach Success**
```kotlin
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit
) {
    val loginState by viewModel.loginState.collectAsState()

    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            onLoginSuccess()  // Navigate to home
        }
    }
}
```

#### ⚠️ Automatisches Canceling

```kotlin
@Composable
fun MyScreen() {
    LaunchedEffect(Unit) {
        println("Started")
        try {
            delay(10000)  // 10 Sekunden warten
            println("Finished")
        } catch (e: CancellationException) {
            println("Cancelled!")  // ← Wird aufgerufen wenn Screen closed
        }
    }
}

// User öffnet Screen → "Started"
// User navigiert zurück nach 2 Sek → "Cancelled!"
// → Coroutine wird automatisch gecancelt! ✅
```

#### 🔍 LaunchedEffect Lifecycle

```
Composable enters Composition:
┌──────────────────────────────────┐
│ LaunchedEffect(key) { ... }      │
│   → Coroutine startet            │
└──────────────────────────────────┘

Key ändert sich:
┌──────────────────────────────────┐
│ Alte Coroutine wird gecancelt    │
│ Neue Coroutine startet           │
└──────────────────────────────────┘

Composable leaves Composition:
┌──────────────────────────────────┐
│ Coroutine wird gecancelt         │
│ Cleanup automatisch              │
└──────────────────────────────────┘
```

---

## Folie 38: DisposableEffect & SideEffect
### Weitere Effect-Typen

#### 🗑️ DisposableEffect - Mit Cleanup

**Wann verwenden?**
- Listener registrieren/deregistrieren
- Resources öffnen/schließen
- Subscriptions starten/stoppen

```kotlin
@Composable
fun LocationTracker() {
    DisposableEffect(Unit) {
        // Setup: Register listener
        val listener = locationManager.addListener { location ->
            println("Location: $location")
        }

        // Cleanup: Wird beim Leave aufgerufen
        onDispose {
            locationManager.removeListener(listener)
            println("Listener removed")
        }
    }
}

// User öffnet Screen → Listener registered
// User verlässt Screen → onDispose() → Listener removed ✅
```

#### 🎯 DisposableEffect vs LaunchedEffect

```kotlin
// LaunchedEffect: Für Coroutines
LaunchedEffect(Unit) {
    // Coroutine-basierte Operationen
    val data = apiService.fetchData()  // suspend function
    delay(1000)
}

// DisposableEffect: Für Callbacks & Resources
DisposableEffect(Unit) {
    val callback = registerCallback { /* ... */ }
    onDispose {
        unregisterCallback(callback)
    }
}
```

#### 📊 Praktische Beispiele

**1. Lifecycle Observer**
```kotlin
@Composable
fun LifecycleAwareScreen() {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> println("Screen visible")
                Lifecycle.Event.ON_STOP -> println("Screen hidden")
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
```

**2. Event Listener**
```kotlin
@Composable
fun EventListenerScreen() {
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                println("Event received")
            }
        }

        context.registerReceiver(receiver, IntentFilter("MY_EVENT"))

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }
}
```

#### ⚡ SideEffect - Ohne Key

**Wann verwenden?**
- State in nicht-Compose Code synchronisieren
- Wird bei JEDER erfolgreichen Recomposition aufgerufen

```kotlin
@Composable
fun AnalyticsScreen(screenName: String) {
    // ❌ FALSCH: Direct Call
    analytics.setCurrentScreen(screenName)  // Bei jeder Recomposition!

    // ✅ RICHTIG: SideEffect
    SideEffect {
        analytics.setCurrentScreen(screenName)
    }
}

// Unterschied zu LaunchedEffect:
// - LaunchedEffect: Nur bei Key-Änderung
// - SideEffect: Bei JEDER Recomposition
```

#### 🎯 Vergleich: Effect-Typen

| Effect Type | Wann | Cleanup | Coroutines | Use Case |
|-------------|------|---------|------------|----------|
| **LaunchedEffect** | Bei Key-Änderung | Auto-cancel | ✅ Ja | API-Calls, Delays |
| **DisposableEffect** | Bei Key-Änderung | onDispose | ❌ Nein | Listeners, Resources |
| **SideEffect** | Jede Recomposition | Nein | ❌ Nein | State-Sync |

#### 💡 Andere Effect-Typen

**rememberCoroutineScope:**
```kotlin
@Composable
fun MyButton() {
    val scope = rememberCoroutineScope()

    Button(onClick = {
        scope.launch {
            // Coroutine im Click-Handler
            delay(1000)
            println("Done")
        }
    }) {
        Text("Click")
    }
}
```

**rememberUpdatedState:**
```kotlin
@Composable
fun TimerScreen(onTimeout: () -> Unit) {
    // Captures aktuellste Version von onTimeout
    val currentOnTimeout by rememberUpdatedState(onTimeout)

    LaunchedEffect(Unit) {
        delay(5000)
        currentOnTimeout()  // Ruft neueste Version auf
    }
}
```

---

## Folie 39: Thread Safety im ViewModel
### Concurrent API-Calls sicher handhaben

#### 🧵 Problem: Race Conditions

```kotlin
// PokemonListViewModel.kt: 150 parallele API-Calls!
private fun fetchPokemonDetails(pokemonNames: List<String>) {
    val pokemonList = mutableListOf<Pokemon>()
    var loadedCount = 0

    pokemonNames.forEach { name ->
        apiService.getPokemon(name).enqueue { pokemon ->
            // ⚠️ PROBLEM: Mehrere Threads greifen gleichzeitig zu!
            pokemonList.add(pokemon)  // ← Race Condition!
            loadedCount++              // ← Race Condition!
        }
    }
}
```

#### ❌ Was kann schiefgehen?

```
Thread 1:                  Thread 2:
loadedCount = 5            loadedCount = 5
loadedCount++              loadedCount++
loadedCount = 6 (schreibt) loadedCount = 6 (schreibt)

Ergebnis: loadedCount = 6
Erwartet: loadedCount = 7
→ Lost Update! 😱
```

#### ✅ Lösung: synchronized Block

```kotlin
// PokemonListViewModel.kt:87-105
pokemonNames.forEach { name ->
    apiService.getPokemon(name).enqueue(object : Callback<Pokemon> {
        override fun onResponse(call: Call<Pokemon>, response: Response<Pokemon>) {
            synchronized(this@PokemonListViewModel) {  // ← Thread-safe!
                if (response.isSuccessful && response.body() != null) {
                    val pokemon = response.body()!!
                    pokemonList.add(pokemon)           // ✅ Safe
                    Log.d(TAG, "Loaded Pokemon: ${pokemon.name}")
                }

                loadedCount++                          // ✅ Safe
                Log.d(TAG, "Progress: $loadedCount/$totalCount")

                if (loadedCount == totalCount) {       // ✅ Safe
                    val sortedList = pokemonList.sortedBy { it.id }
                    _uiState.value = Success(sortedList)
                }
            }
        }
    })
}
```

#### 🔒 synchronized erklärt

```kotlin
synchronized(lock) {
    // Code hier kann nur von EINEM Thread zur Zeit ausgeführt werden
    // Andere Threads warten
}

// Im Projekt:
synchronized(this@PokemonListViewModel) {
    // "this@PokemonListViewModel" ist das Lock-Objekt
    // Garantie: Nur ein Callback zur Zeit führt diesen Code aus
}
```

#### 🎯 Wie es funktioniert

```
┌─────────────────────────────────────────────────┐
│          150 Callbacks kommen an                │
│  (von verschiedenen Threads)                    │
└──────────────────┬──────────────────────────────┘
                   │
                   ↓
┌─────────────────────────────────────────────────┐
│      synchronized(this@PokemonListViewModel)    │
│                                                 │
│   ┌──────────────────────────────────────┐    │
│   │  Thread 1 ist drin                   │    │
│   │  pokemonList.add(...)                │    │
│   │  loadedCount++                       │    │
│   └──────────────────────────────────────┘    │
│                                                 │
│   Thread 2, 3, 4, ... warten draußen 🚪       │
└─────────────────────────────────────────────────┘
                   │
                   ↓ Thread 1 fertig
┌─────────────────────────────────────────────────┐
│      synchronized(this@PokemonListViewModel)    │
│                                                 │
│   ┌──────────────────────────────────────┐    │
│   │  Thread 2 ist drin                   │    │
│   │  pokemonList.add(...)                │    │
│   │  loadedCount++                       │    │
│   └──────────────────────────────────────┘    │
│                                                 │
│   Thread 3, 4, ... warten weiter 🚪           │
└─────────────────────────────────────────────────┘
```

#### 📊 Mit vs. Ohne synchronized

**Ohne synchronized:**
```kotlin
// ❌ Race Condition möglich
pokemonList.add(pokemon)      // Thread 1
pokemonList.add(pokemon)      // Thread 2 (gleichzeitig)
// Ergebnis: Einer der Adds könnte verloren gehen!

loadedCount++                 // Thread 1: liest 5, schreibt 6
loadedCount++                 // Thread 2: liest 5, schreibt 6
// Ergebnis: loadedCount = 6 (sollte 7 sein!)
```

**Mit synchronized:**
```kotlin
// ✅ Thread-safe
synchronized(lock) {
    pokemonList.add(pokemon)      // Thread 1 alleine
}
// Thread 1 fertig, Lock freigegeben

synchronized(lock) {
    pokemonList.add(pokemon)      // Jetzt Thread 2
}
// Ergebnis: Alle Adds erfolgreich! ✅

synchronized(lock) {
    loadedCount++                 // Thread 1: 5 → 6
}
synchronized(lock) {
    loadedCount++                 // Thread 2: 6 → 7
}
// Ergebnis: loadedCount = 7 ✅
```

#### ⚡ Alternative: Atomic Operations

```kotlin
// Alternative zu synchronized: AtomicInteger
import java.util.concurrent.atomic.AtomicInteger

private fun fetchPokemonDetails(pokemonNames: List<String>) {
    val pokemonList = mutableListOf<Pokemon>()
    val loadedCount = AtomicInteger(0)  // ← Thread-safe Counter

    pokemonNames.forEach { name ->
        apiService.getPokemon(name).enqueue { pokemon ->
            synchronized(this@PokemonListViewModel) {
                pokemonList.add(pokemon)
            }

            val count = loadedCount.incrementAndGet()  // ← Atomic increment

            if (count == totalCount) {
                _uiState.value = Success(pokemonList.sortedBy { it.id })
            }
        }
    }
}
```

#### 🎯 Best Practice: Coroutines statt Callbacks

```kotlin
// Noch besser: Coroutines mit async
private fun fetchPokemonDetails(pokemonNames: List<String>) {
    viewModelScope.launch {
        val pokemonList = pokemonNames.map { name ->
            async {
                apiService.getPokemonSuspend(name)  // suspend function
            }
        }.awaitAll()  // Wartet auf alle parallel

        _uiState.value = Success(pokemonList.sortedBy { it.id })
    }
    // ✅ Keine Race Conditions
    // ✅ Kein synchronized nötig
    // ✅ Strukturierter Code
}
```

---

## Folie 40: Unidirectional Data Flow
### Die Datenfluss-Architektur

#### 🔄 UDF Principle

> **Unidirectional Data Flow** = Daten fließen nur in EINE Richtung: Von ViewModel zur UI. Events fließen zurück von UI zu ViewModel.

#### 📊 UDF im Projekt

```
┌─────────────────────────────────────────────────┐
│              ViewModel                          │
│                                                 │
│  private val _uiState = MutableStateFlow(...)   │
│  val uiState: StateFlow = _uiState              │
│                                                 │
│  fun loadPokemon() {                            │
│      _uiState.value = Loading                   │
│      apiService.getPokemonList().enqueue {      │
│          _uiState.value = Success(data)         │
│      }                                          │
│  }                                              │
│                                                 │
│  fun retry() { loadPokemon() }                  │
│                                                 │
└──────────────────┬─────────────┬────────────────┘
                   │             │
            State  │             │ Actions
            (Down) ↓             ↑ (Up)
                   │             │
┌──────────────────┴─────────────┴────────────────┐
│              Composable (UI)                     │
│                                                 │
│  val uiState by viewModel.uiState.collectAsState()│
│                                                 │
│  when (uiState) {                               │
│      is Loading -> Spinner()                    │
│      is Success -> List(data)                   │
│      is Error -> ErrorMessage(                  │
│          onRetry = { viewModel.retry() }  ← Event│
│      )                                          │
│  }                                              │
└─────────────────────────────────────────────────┘
```

#### 🎯 Die zwei Flows

**1. State Flow (Down): ViewModel → UI**
```kotlin
// ViewModel ändert State
_uiState.value = Success(pokemonList)
        ↓
// StateFlow emittiert
uiState.emit(Success(pokemonList))
        ↓
// UI collected State
val uiState by collectAsState()
        ↓
// Recomposition
when (uiState) { is Success -> ShowList() }
```

**2. Event Flow (Up): UI → ViewModel**
```kotlin
// User klickt Button
Button(onClick = { viewModel.retry() })
        ↓
// Event an ViewModel
viewModel.retry()
        ↓
// ViewModel verarbeitet Event
fun retry() { loadPokemon() }
        ↓
// State wird geändert
_uiState.value = Loading
        ↓
// Zurück zu State Flow...
```

#### 📊 Kompletter Zyklus

```
1. User öffnet App
   ↓
2. ViewModel.init
   ↓
3. loadPokemon()
   ↓
4. _uiState.value = Loading
   ↓ (State Down)
5. UI: CircularProgressIndicator()
   ↓
6. API-Call erfolgt
   ↓
7. _uiState.value = Success(150 Pokemon)
   ↓ (State Down)
8. UI: LazyColumn mit 150 Items
   ↓
9. User klickt Pokemon
   ↑ (Event Up)
10. onPokemonClick(pokemon)
    ↑ (Event Up)
11. Navigation.navigate(pokemonDetail)
    ↓
12. PokemonDetailScreen
```

#### 🎨 Warum Unidirectional?

**Bidirectional (schlecht):**
```kotlin
// ❌ UI und ViewModel ändern beide den gleichen State
class ViewModel {
    var pokemonList = mutableListOf<Pokemon>()  // ← Beide können ändern
}

@Composable
fun Screen(viewModel: ViewModel) {
    // UI ändert direkt
    viewModel.pokemonList.add(newPokemon)  // ❌ BAD!

    // ViewModel ändert auch
    viewModel.loadPokemon()  // ändert pokemonList

    // Problem: Wer hat was wann geändert? 🤷
}
```

**Unidirectional (gut):**
```kotlin
// ✅ Nur ViewModel ändert State
class ViewModel {
    private val _pokemonList = MutableStateFlow<List<Pokemon>>(emptyList())
    val pokemonList: StateFlow<List<Pokemon>> = _pokemonList

    fun addPokemon(pokemon: Pokemon) {  // ← Nur über Funktion
        _pokemonList.value = _pokemonList.value + pokemon
    }
}

@Composable
fun Screen(viewModel: ViewModel) {
    val pokemonList by viewModel.pokemonList.collectAsState()

    // UI kann nur LESEN
    Text("Count: ${pokemonList.size}")

    // UI kann nur EVENTS senden
    Button(onClick = { viewModel.addPokemon(newPokemon) })

    // ✅ Klarer Datenfluss!
}
```

#### ✅ Vorteile von UDF

1. **Predictability**: State-Änderungen sind vorhersehbar
2. **Debuggability**: Einfach zu tracken wo State geändert wird
3. **Testability**: ViewModel isoliert testbar
4. **Single Source of Truth**: Ein Ort für State
5. **Time Travel Debugging**: State-Historie rekonstruierbar

---

## Folie 41: Composable Lifecycle
### Wann lebt ein Composable?

#### ⏰ Die drei Phasen

```
┌──────────────────────────────────────────────┐
│  1. ENTER COMPOSITION (Initial)              │
│     Composable wird zum ersten Mal gerendert │
└──────────────────┬───────────────────────────┘
                   │
                   ↓
┌──────────────────────────────────────────────┐
│  2. RECOMPOSITION (0..n times)               │
│     Composable wird bei State-Änderung       │
│     erneut aufgerufen                        │
└──────────────────┬───────────────────────────┘
                   │
                   ↓
┌──────────────────────────────────────────────┐
│  3. LEAVE COMPOSITION (Final)                │
│     Composable wird aus UI-Baum entfernt     │
└──────────────────────────────────────────────┘
```

#### 🎯 Praktisches Beispiel

```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    println("PokemonListScreen: Called")  // Bei jeder Recomposition

    // Enter Composition: Nur beim ersten Mal
    LaunchedEffect(Unit) {
        println("PokemonListScreen: Entered")
    }

    // Recomposition: Bei jedem Render
    val uiState by viewModel.uiState.collectAsState()
    println("PokemonListScreen: uiState = $uiState")

    // Leave Composition: Beim Verlassen
    DisposableEffect(Unit) {
        println("PokemonListScreen: Entered")
        onDispose {
            println("PokemonListScreen: Left")  // Cleanup
        }
    }

    when (uiState) {
        is Loading -> CircularProgressIndicator()
        is Success -> PokemonList(uiState.pokemonList)
    }
}

// Log Output:
// PokemonListScreen: Called
// PokemonListScreen: Entered
// PokemonListScreen: uiState = Loading
//
// [State ändert sich zu Success]
//
// PokemonListScreen: Called
// PokemonListScreen: uiState = Success(150 Pokemon)
//
// [User navigiert zurück]
//
// PokemonListScreen: Left
```

#### 🔄 Lifecycle bei Navigation

```
Screen A ist sichtbar:
┌────────────────────────────┐
│ ScreenA() in Composition   │
│  └─ remember { ... }       │
│  └─ LaunchedEffect { ... } │
└────────────────────────────┘

User navigiert zu Screen B:
┌────────────────────────────┐
│ ScreenA() leaves           │
│  → remember wird vergessen │
│  → LaunchedEffect canceled │
│  → DisposableEffect.onDispose()│
└────────────────────────────┘
┌────────────────────────────┐
│ ScreenB() enters           │
│  → Neue Composition        │
└────────────────────────────┘

User navigiert zurück zu A:
┌────────────────────────────┐
│ ScreenB() leaves           │
└────────────────────────────┘
┌────────────────────────────┐
│ ScreenA() enters WIEDER    │
│  → Neue Composition!       │
│  → remember neu erstellt   │
│  → LaunchedEffect neu      │
└────────────────────────────┘
```

#### ⚠️ ViewModel überlebt!

```kotlin
// ViewModel überlebt Navigation!
@Composable
fun ScreenA(viewModel: MyViewModel = viewModel()) {
    // viewModel bleibt erhalten
}

// Test:
// 1. Screen A öffnen → ViewModel erstellt
// 2. viewModel.count = 5
// 3. Zu Screen B navigieren → Screen A leaves
// 4. Zurück zu Screen A → Screen A enters WIEDER
// 5. viewModel.count = 5 ✅ (noch da!)
```

#### 📊 Lifecycle Scope

```kotlin
@Composable
fun ParentScreen() {
    var showChild by remember { mutableStateOf(true) }

    Column {
        Button(onClick = { showChild = !showChild }) {
            Text("Toggle Child")
        }

        if (showChild) {
            ChildScreen()  // ← Conditionally composed
        }
    }
}

@Composable
fun ChildScreen() {
    DisposableEffect(Unit) {
        println("Child entered")
        onDispose {
            println("Child left")
        }
    }
}

// Log:
// Button click → showChild = false
// → "Child left"
//
// Button click → showChild = true
// → "Child entered"
```

---

## Folie 42: remember vs ViewModel - Entscheidungsbaum
### Wann was verwenden?

#### 🌳 Entscheidungsbaum

```
Brauchst du State?
    │
    ├─ Nein → Keine State Management nötig
    │
    └─ Ja
       │
       Überlebt Configuration Changes?
       │
       ├─ Nein
       │  │
       │  └─ remember { mutableStateOf(...) }
       │     Beispiel: Scroll Position, Textfeld-Focus, Dialog Open/Close
       │
       └─ Ja
          │
          Ist es UI-State?
          │
          ├─ Ja
          │  │
          │  └─ rememberSaveable { mutableStateOf(...) }
          │     Beispiel: Formular-Eingaben, Filter-Settings
          │
          └─ Nein
             │
             Ist es Business Logic / API Daten?
             │
             └─ Ja
                │
                └─ ViewModel + StateFlow ✅
                   Beispiel: Pokemon-Liste, User-Daten, API-State
```

#### 📊 Vergleichstabelle

| Kriterium | remember | rememberSaveable | ViewModel |
|-----------|----------|------------------|-----------|
| **Überlebt Recomposition** | ✅ | ✅ | ✅ |
| **Überlebt Rotation** | ❌ | ✅ | ✅ |
| **Überlebt Process Death** | ❌ | ✅ | ❌* |
| **Komplexe Objekte** | ✅ | ⚠️ Parcelable | ✅ |
| **Große Datenmengen** | ✅ | ❌ Bundle-Limit | ✅ |
| **Business Logic** | ❌ | ❌ | ✅ |
| **Testbarkeit** | ❌ Schwer | ❌ Schwer | ✅ Einfach |
| **API-Calls** | ❌ | ❌ | ✅ |
| **Shared zwischen Screens** | ❌ | ❌ | ✅ |

*Mit SavedStateHandle kann ViewModel auch Process Death überleben

#### 🎯 Praktische Beispiele

**Use Case 1: Scroll Position**
```kotlin
// ✅ remember (muss nicht überleben)
@Composable
fun PokemonList() {
    val scrollState = rememberScrollState()  // remember intern

    Column(modifier = Modifier.verticalScroll(scrollState)) {
        // Content
    }
}
// Bei Rotation: Scroll zurück auf 0 → OK!
```

**Use Case 2: Formular-Eingabe**
```kotlin
// ✅ rememberSaveable (sollte überleben)
@Composable
fun SearchScreen() {
    var query by rememberSaveable { mutableStateOf("") }

    TextField(
        value = query,
        onValueChange = { query = it }
    )
}
// Bei Rotation: query bleibt erhalten → Gut!
```

**Use Case 3: API-Daten**
```kotlin
// ✅ ViewModel (muss überleben + Business Logic)
class PokemonListViewModel : ViewModel() {
    private val _pokemonList = MutableStateFlow<List<Pokemon>>(emptyList())
    val pokemonList = _pokemonList.asStateFlow()

    fun loadPokemon() {
        apiService.getPokemon().enqueue { ... }
    }
}
// Bei Rotation: Liste bleibt + kein erneuter API-Call → Perfekt!
```

**Use Case 4: Dialog State**
```kotlin
// ✅ remember (muss nicht überleben)
@Composable
fun MyScreen() {
    var showDialog by remember { mutableStateOf(false) }

    Button(onClick = { showDialog = true }) { Text("Show Dialog") }

    if (showDialog) {
        AlertDialog(onDismissRequest = { showDialog = false }) { }
    }
}
// Bei Rotation: Dialog schließt sich → OK!
```

---

## Folie 43: Praktisches Beispiel - Kompletter Flow
### Von API zu UI

#### 📊 Der komplette Datenfluss im Projekt

```kotlin
// SCHRITT 1: ViewModel Initialisierung
class PokemonListViewModel : ViewModel() {
    private val apiService = PokeApiService.create()

    private val _uiState = MutableStateFlow<PokemonListUiState>(
        PokemonListUiState.Loading  // ← Initial State
    )
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()  // ← Startet automatisch
    }

    // SCHRITT 2: API-Call
    private fun loadPokemon() {
        _uiState.value = PokemonListUiState.Loading  // ← State: Loading

        apiService.getPokemonList(limit = 150, offset = 0)
            .enqueue(object : Callback<PokemonListResponse> {
                override fun onResponse(call: Call<...>, response: Response<...>) {
                    if (response.isSuccessful) {
                        val pokemonNames = response.body()!!.results.map { it.name }
                        fetchPokemonDetails(pokemonNames)  // ← 150 Detail-Calls
                    } else {
                        _uiState.value = Error("HTTP ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<...>, t: Throwable) {
                    _uiState.value = Error("Network error")  // ← State: Error
                }
            })
    }

    // SCHRITT 3: Detail-Calls (parallel)
    private fun fetchPokemonDetails(pokemonNames: List<String>) {
        val pokemonList = mutableListOf<Pokemon>()
        var loadedCount = 0

        pokemonNames.forEach { name ->
            apiService.getPokemon(name).enqueue { response ->
                synchronized(this@PokemonListViewModel) {  // Thread-safe!
                    if (response.isSuccessful) {
                        pokemonList.add(response.body()!!)
                    }

                    loadedCount++

                    if (loadedCount == pokemonNames.size) {
                        // SCHRITT 4: Alle geladen → Update State
                        _uiState.value = Success(  // ← State: Success
                            pokemonList.sortedBy { it.id }
                        )
                    }
                }
            }
        }
    }
}

// SCHRITT 5: UI observiert State
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()  // ← Reactive!

    Scaffold(topBar = { TopAppBar(title = { Text("Pokedex") }) }) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            // SCHRITT 6: UI reagiert auf State
            when (val state = uiState) {
                is Loading -> {
                    CircularProgressIndicator(  // ← Zeige Spinner
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is Success -> {
                    PokemonList(  // ← Zeige Liste
                        pokemonList = state.pokemonList,
                        onPokemonClick = { /* Navigate */ }
                    )
                }

                is Error -> {
                    ErrorMessage(  // ← Zeige Fehler
                        message = state.message,
                        onRetry = { viewModel.retry() }  // ← Event up!
                    )
                }
            }
        }
    }
}

// SCHRITT 7: Liste wird gerendert
@Composable
fun PokemonList(pokemonList: List<Pokemon>, onPokemonClick: (Pokemon) -> Unit) {
    LazyColumn {
        items(pokemonList) { pokemon ->  // ← 150 Items
            PokemonListItem(
                pokemon = pokemon,
                onClick = { onPokemonClick(pokemon) }  // ← Event up!
            )
        }
    }
}

// SCHRITT 8: Item-Click → Navigation
@Composable
fun PokedexNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController, startDestination = "pokemon_list") {
        composable("pokemon_list") {
            PokemonListScreen(
                onPokemonClick = { pokemon ->
                    val route = Screen.PokemonDetail.createRoute(pokemon)
                    navController.navigate(route)  // ← Navigate!
                }
            )
        }
    }
}
```

#### 🔄 Timeline

```
0ms: App startet
    → MainActivity.onCreate()
    → PokedexNavigation()
    → PokemonListScreen()
    → ViewModel.init { loadPokemon() }

10ms: State = Loading
    → UI: CircularProgressIndicator

50ms: API-Call 1 gestartet
    → GET /pokemon?limit=150

500ms: API-Call 1 Response
    → 150 Pokemon-Namen erhalten
    → 150 Detail-Calls starten (parallel)

550ms - 2000ms: Detail-Calls laufen
    → GET /pokemon/bulbasaur
    → GET /pokemon/ivysaur
    → ... 148 weitere

2000ms: Alle Detail-Calls fertig
    → synchronized: pokemonList = 150 Pokemon
    → State = Success(sortedList)

2010ms: UI Recomposition
    → CircularProgressIndicator weg
    → LazyColumn erscheint
    → Erste ~10 Items werden komponiert

2050ms: User scrollt
    → Neue Items werden lazy komponiert
    → Bilder werden von Coil geladen

3000ms: User klickt auf Pikachu
    → onPokemonClick(pikachu) Event
    → Navigation zu DetailScreen
    → PokemonListScreen leaves (aber ViewModel lebt!)

5000ms: User drückt Back
    → DetailScreen leaves
    → PokemonListScreen enters WIEDER
    → ViewModel noch da → Liste noch da
    → KEIN erneuter API-Call! ✅
```

---

## Folie 44: State Management Best Practices
### Dos and Don'ts

#### ✅ DO - Best Practices

**1. Private Mutable, Public Immutable**
```kotlin
// ✅ GUT
class ViewModel {
    private val _state = MutableStateFlow(...)  // Nur intern änderbar
    val state: StateFlow = _state.asStateFlow()  // Für UI read-only
}

// ❌ SCHLECHT
class ViewModel {
    val state = MutableStateFlow(...)  // UI kann direkt ändern!
}
```

**2. Sealed Classes für UI State**
```kotlin
// ✅ GUT: Type-safe, exhaustive
sealed class UiState {
    object Loading : UiState()
    data class Success(val data: List<Pokemon>) : UiState()
    data class Error(val message: String) : UiState()
}

// ❌ SCHLECHT: Mehrere Booleans
var isLoading = false
var hasError = false
var data: List<Pokemon>? = null
```

**3. State Hoisting**
```kotlin
// ✅ GUT: State im Parent
@Composable
fun Parent() {
    var text by remember { mutableStateOf("") }
    Child(text = text, onTextChange = { text = it })
}

// ❌ SCHLECHT: State im Child gefangen
@Composable
fun Child() {
    var text by remember { mutableStateOf("") }
    TextField(value = text, onValueChange = { text = it })
    // Parent kann text nicht sehen!
}
```

**4. LaunchedEffect für Side Effects**
```kotlin
// ✅ GUT: Side Effect im LaunchedEffect
@Composable
fun MyScreen(viewModel: MyViewModel) {
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }
}

// ❌ SCHLECHT: Direct call
@Composable
fun MyScreen(viewModel: MyViewModel) {
    viewModel.loadData()  // Bei jeder Recomposition!
}
```

**5. collectAsState() für StateFlow**
```kotlin
// ✅ GUT: Lifecycle-aware
val uiState by viewModel.uiState.collectAsState()

// ❌ SCHLECHT: Manual collection
LaunchedEffect(Unit) {
    viewModel.uiState.collect { state ->
        // Läuft auch wenn Screen nicht sichtbar!
    }
}
```

#### ❌ DON'T - Anti-Patterns

**1. State direkt im Composable Body ändern**
```kotlin
// ❌ SCHLECHT
@Composable
fun Counter() {
    var count = 0
    count++  // Bei jeder Recomposition!

    Text("Count: $count")
}
```

**2. remember für Daten die Configuration Changes überleben sollen**
```kotlin
// ❌ SCHLECHT: Geht bei Rotation verloren
@Composable
fun PokemonList() {
    var pokemonList by remember { mutableStateOf(emptyList<Pokemon>()) }

    LaunchedEffect(Unit) {
        pokemonList = loadPokemon()  // Bei Rotation: Neu laden!
    }
}

// ✅ GUT: ViewModel
class PokemonViewModel : ViewModel() {
    val pokemonList = MutableStateFlow<List<Pokemon>>(emptyList())
}
```

**3. StateFlow direkt exponieren**
```kotlin
// ❌ SCHLECHT
class ViewModel {
    val uiState = MutableStateFlow<UiState>(Loading)  // Public mutable!
}

// UI kann jetzt machen:
viewModel.uiState.value = Success(data)  // ❌ UI ändert State!

// ✅ GUT: asStateFlow()
private val _uiState = MutableStateFlow<UiState>(Loading)
val uiState: StateFlow<UiState> = _uiState.asStateFlow()
```

**4. Side Effects ohne Keys**
```kotlin
// ❌ SCHLECHT: Läuft bei jeder Recomposition
@Composable
fun MyScreen(pokemonId: Int) {
    LaunchedEffect(Unit) {
        loadPokemon(pokemonId)  // Lädt nicht neu bei pokemonId-Änderung!
    }
}

// ✅ GUT: Mit Key
LaunchedEffect(pokemonId) {
    loadPokemon(pokemonId)  // Lädt neu bei pokemonId-Änderung!
}
```

**5. Business Logic in Composables**
```kotlin
// ❌ SCHLECHT
@Composable
fun PokemonList() {
    var pokemonList by remember { mutableStateOf(emptyList<Pokemon>()) }

    LaunchedEffect(Unit) {
        // Business Logic in Composable!
        val response = apiService.getPokemonList()
        pokemonList = response.results
    }
}

// ✅ GUT: Business Logic in ViewModel
class PokemonListViewModel : ViewModel() {
    fun loadPokemon() {
        // Business Logic hier!
    }
}
```

---

## Folie 45: Debugging State & Recomposition
### Tools und Techniken

#### 🔍 Logging

```kotlin
// Log bei jeder Recomposition
@Composable
fun PokemonListScreen() {
    println("PokemonListScreen: Recomposed")  // Simple logging

    val uiState by viewModel.uiState.collectAsState()
    println("PokemonListScreen: uiState = $uiState")  // State tracken

    // ...
}

// Output:
// PokemonListScreen: Recomposed
// PokemonListScreen: uiState = Loading
// PokemonListScreen: Recomposed
// PokemonListScreen: uiState = Success(150 Pokemon)
```

#### 📊 Layout Inspector

**Android Studio → Tools → Layout Inspector**

```
┌─────────────────────────────────────────┐
│ Layout Inspector                        │
├─────────────────────────────────────────┤
│ Component Tree:                         │
│  └─ PokedexNavigation                   │
│     └─ PokemonListScreen                │
│        └─ Scaffold                      │
│           ├─ TopAppBar                  │
│           └─ Box                        │
│              └─ LazyColumn              │
│                 ├─ PokemonListItem #1   │
│                 ├─ PokemonListItem #2   │
│                 └─ ...                  │
│                                         │
│ Recomposition Count: 2                  │ ← Wie oft recomposed?
│ Skipped: false                          │ ← Wurde übersprungen?
└─────────────────────────────────────────┘
```

#### ⏱️ Recomposition Highlighting

**Einschalten in Build:**
```kotlin
// app/build.gradle.kts
android {
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
}

// In Code:
@Composable
fun MyScreen() {
    // Compose Compiler fügt automatisch Tracking hinzu
}
```

#### 🎯 State Change Tracking

```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    // Track State-Änderungen
    LaunchedEffect(uiState) {
        println("State changed to: $uiState")
        println("Timestamp: ${System.currentTimeMillis()}")
    }

    when (uiState) {
        // ...
    }
}

// Output:
// State changed to: Loading
// Timestamp: 1234567890
// State changed to: Success(...)
// Timestamp: 1234567891
```

#### 🐛 Breakpoints

```kotlin
// Setze Breakpoint bei State-Änderung
_uiState.value = Success(pokemonList)  // ← Breakpoint hier

// Debugger öffnet
// Inspect:
// - pokemonList.size → 150
// - pokemonList[0].name → "bulbasaur"
// - Call Stack → Zeigt wie wir hierhergekommen sind
```

---

## Folie 46: Performance-Optimierung
### State & Recomposition effizient nutzen

#### ⚡ Recomposition Scope minimieren

```kotlin
// ❌ SCHLECHT: Große Recomposition Scope
@Composable
fun MyScreen() {
    var count by remember { mutableStateOf(0) }

    Column {
        Text("Static Header")  // Wird auch recomposed!
        Text("Count: $count")  // Braucht Recomposition
        Button(onClick = { count++ }) { Text("Increment") }
    }
}

// ✅ BESSER: Scope aufteilen
@Composable
fun MyScreen() {
    Column {
        Text("Static Header")  // Wird NICHT recomposed
        CounterSection()       // Nur dieser Teil wird recomposed
    }
}

@Composable
fun CounterSection() {
    var count by remember { mutableStateOf(0) }
    Text("Count: $count")
    Button(onClick = { count++ }) { Text("Increment") }
}
```

#### 🎯 remember für teure Berechnungen

```kotlin
// ❌ SCHLECHT: Bei jeder Recomposition neu berechnen
@Composable
fun PokemonList(pokemonList: List<Pokemon>) {
    val sortedList = pokemonList.sortedBy { it.name }  // Bei jeder Recomposition!

    LazyColumn {
        items(sortedList) { pokemon ->
            PokemonListItem(pokemon)
        }
    }
}

// ✅ GUT: Mit remember cachen
@Composable
fun PokemonList(pokemonList: List<Pokemon>) {
    val sortedList = remember(pokemonList) {
        pokemonList.sortedBy { it.name }  // Nur wenn pokemonList sich ändert
    }

    LazyColumn {
        items(sortedList) { pokemon ->
            PokemonListItem(pokemon)
        }
    }
}
```

#### 🔑 Keys für LazyColumn

```kotlin
// ❌ OHNE Keys: Compose weiß nicht welches Item welches ist
LazyColumn {
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon)
    }
}

// ✅ MIT Keys: Effizientere Updates
LazyColumn {
    items(
        items = pokemonList,
        key = { pokemon -> pokemon.id }  // Eindeutiger Key
    ) { pokemon ->
        PokemonListItem(pokemon)
    }
}

// Vorteil bei Sortierung/Filterung:
// - Compose kann Items wiederverwenden
// - Animationen funktionieren besser
```

#### 💡 Derived State

```kotlin
// ❌ SCHLECHT: Zwei States für abhängige Daten
@Composable
fun SearchScreen() {
    var pokemonList by remember { mutableStateOf(allPokemon) }
    var filteredList by remember { mutableStateOf(allPokemon) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(searchQuery) {
        filteredList = pokemonList.filter { it.name.contains(searchQuery) }
    }
}

// ✅ GUT: Derived State
@Composable
fun SearchScreen() {
    var pokemonList by remember { mutableStateOf(allPokemon) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = remember(pokemonList, searchQuery) {
        pokemonList.filter { it.name.contains(searchQuery) }
    }
    // Automatisch neu berechnet wenn pokemonList ODER searchQuery sich ändert
}
```

---

## Folie 47: Teil 3 Zusammenfassung
### Was haben wir gelernt?

#### ✅ Kernkonzepte

**🔄 STATE**
- State = Daten die sich über die Zeit ändern
- remember für lokalen State (überlebt Recomposition)
- rememberSaveable für State der Configuration Changes überlebt
- ViewModel + StateFlow für Business Logic & API-Daten

**♻️ RECOMPOSITION**
- Automatische UI-Updates bei State-Änderungen
- Smart Recomposition: Nur betroffene Composables
- Scope minimieren für bessere Performance
- remember für teure Berechnungen

**📊 STATEFLOW**
- Modern State Container (besser als LiveData)
- Hot Flow mit aktuellem Wert
- collectAsState() für Compose (lifecycle-aware)
- Private mutable, public immutable Pattern

**🎯 PATTERNS**
- Sealed Classes für type-safe UI State
- State Hoisting: State up, Events down
- Unidirectional Data Flow
- LaunchedEffect für Side Effects

**🧵 THREAD SAFETY**
- synchronized für parallele Callbacks
- Race Conditions vermeiden
- 150 parallele API-Calls sicher handhaben

#### 📊 Entscheidungsbaum Recap

```
State Management wählen:
│
├─ UI-State (Scroll, Focus, Dialog)
│  └─ remember
│
├─ UI-State der überleben soll (Formular)
│  └─ rememberSaveable
│
└─ Business Logic / API Daten
   └─ ViewModel + StateFlow ✅
```

#### 🎯 Projekt-Anwendung

**Im Pokedex-Projekt:**
- ✅ ViewModel mit StateFlow für Pokemon-Liste
- ✅ Sealed Class (Loading/Success/Error)
- ✅ collectAsState() in UI
- ✅ synchronized für parallele API-Calls
- ✅ Unidirectional Data Flow
- ✅ LaunchedEffect für Analytics (könnte hinzugefügt werden)

#### 🔗 Verbindung zu Teil 4

**Als Nächstes: ViewModel-Konzept**
- Wie funktioniert ViewModel intern?
- ViewModel ohne Libraries (Konzept)
- viewModelScope & Coroutines
- Dependency Injection
- Testing ViewModels

---

## Folie 48: Live-Demo & Q&A
### State Management in Aktion

#### 🎬 Demo-Checkpoints

**1. State-Änderung beobachten**
```kotlin
// In PokemonListViewModel.kt
_uiState.value = PokemonListUiState.Loading
println("DEBUG: State = Loading")  // ← Breakpoint

// In PokemonListScreen.kt
val uiState by viewModel.uiState.collectAsState()
println("DEBUG: UI received = $uiState")  // ← Breakpoint
```

**2. Recomposition tracken**
```kotlin
@Composable
fun PokemonListScreen() {
    println("PokemonListScreen recomposed at ${System.currentTimeMillis()}")
    // Scrolle durch Liste → Wie oft wird recomposed?
}
```

**3. Configuration Change testen**
```
1. App starten
2. Warte bis Liste geladen (150 Pokemon)
3. Gerät rotieren (Ctrl+F11 / Cmd+Left/Right)
4. Liste bleibt! ✅
5. Keine neuen API-Calls! ✅
```

**4. Thread Safety demonstrieren**
```kotlin
// Entferne synchronized → Was passiert?
override fun onResponse(...) {
    // synchronized(this@PokemonListViewModel) {  // ← Kommentiert
        pokemonList.add(pokemon)
        loadedCount++
    // }
}
// Ergebnis: Count manchmal falsch, Items fehlen
```

#### ❓ Q&A Topics

**Typische Fragen:**

1. **"Warum nicht einfach remember für alles?"**
   - Geht bei Configuration Changes verloren
   - Keine Business Logic
   - Schwer testbar

2. **"Wann brauche ich synchronized?"**
   - Bei parallelen Callbacks (Retrofit, etc.)
   - Nicht bei Coroutines (structured concurrency)

3. **"StateFlow vs. LiveData?"**
   - StateFlow für Compose (besser)
   - LiveData für XML Views (legacy)

4. **"Muss ich immer Sealed Classes verwenden?"**
   - Empfohlen für UI State
   - Aber nicht zwingend

5. **"Was wenn ich mehr als 3 States brauche?"**
   - Sealed Classes unterstützen beliebig viele
   - Beispiel: Loading, Refreshing, Success, Error, Empty

---

## 🎓 Dozenten-Notizen für Teil 3

### ⏱️ Timing (25 Minuten)

- Folien 29-31: **4 Min** (Übersicht, State, remember)
- Folien 32-33: **3 Min** (Recomposition, Configuration Changes)
- Folien 34-35: **4 Min** (StateFlow, Sealed Classes)
- Folien 36-37: **3 Min** (State Hoisting, LaunchedEffect)
- Folien 38-40: **4 Min** (DisposableEffect, Thread Safety, UDF)
- Folien 41-43: **3 Min** (Lifecycle, Entscheidungsbaum, Beispiel)
- Folien 44-46: **2 Min** (Best Practices, Debugging, Performance)
- Folien 47-48: **2 Min** (Zusammenfassung, Demo)

### 💡 Präsentations-Tipps

**Folie 32-33 (Recomposition & Config Changes):**
- SEHR WICHTIG! Zeit nehmen!
- Live-Demo: App starten, rotieren, zeigen dass State bleibt
- Dann: remember vs ViewModel vergleichen

**Folie 34 (StateFlow):**
- Code in IDE zeigen: private vs public
- Betone: "Nur ViewModel kann ändern!"

**Folie 39 (Thread Safety):**
- Whiteboard: Zeichne Race Condition
- Live-Demo: synchronized entfernen → Bug zeigen

**Folie 40 (UDF):**
- Whiteboard: Zeichne Flow-Diagramm
- Betone: State down, Events up!

### 🎤 Interaktive Elemente

**Demo nach Folie 33:**
> "Schauen wir uns an was bei Rotation passiert..."
> 1. App starten
> 2. Liste lädt
> 3. Emulator rotieren (Show button)
> 4. Liste bleibt! Magic! 🎩✨

**Quiz nach Folie 42:**
> "Frage: Wann verwende ich remember?"
> A) Für API-Daten ❌
> B) Für Scroll-Position ✅
> C) Für Business Logic ❌
> D) Für Pokemon-Liste ❌

**Hands-On nach Folie 46:**
> "Aufgabe: Fügt einen Debug-Log in PokemonListScreen hinzu. Zählt wie oft es bei Scroll recomposed wird!"

### ⚠️ Häufige Fragen

**F: "Ist remember schwer zu verstehen?"**
A: Am Anfang ja, aber mit Übung wird es intuitiv. Denke: "remember = überlebe Recomposition".

**F: "Muss ich immer synchronized verwenden?"**
A: Nur bei Callbacks. Mit Coroutines (Teil 4) ist es einfacher und nicht nötig.

**F: "Kann ich ViewModel in Preview verwenden?"**
A: Nein, Preview funktioniert nur mit stateless Composables. Übergib State als Parameter.

**F: "Was ist der Unterschied zwischen LaunchedEffect und SideEffect?"**
A: LaunchedEffect: Bei Key-Änderung. SideEffect: Bei jeder Recomposition. Nutze fast immer LaunchedEffect.

### 🎬 DEMO-CHECKPOINT (nach Teil 3)

**Live-Demo (5 Minuten):**

1. **State Logging** (2 Min):
   - PokemonListViewModel.kt öffnen
   - Logs bei State-Änderungen zeigen
   - Logcat öffnen → State-Transitions sehen

2. **Rotation Test** (1 Min):
   - App starten, Liste laden
   - Rotieren → Liste bleibt
   - Logcat → KEIN erneuter API-Call!

3. **Recomposition Count** (1 Min):
   - Layout Inspector öffnen
   - PokemonListScreen selektieren
   - Recomposition Count zeigen
   - Scrollen → Count ändert sich

4. **Thread Safety** (1 Min):
   - synchronized auskommentieren
   - App neu builden & starten
   - Manchmal fehlen Pokemon → Bug!
   - synchronized wieder aktivieren → Alles OK

**Übergang zu Teil 4:**
> "Wir haben jetzt State Management verstanden. Aber WIE funktioniert ViewModel intern? Und wie testen wir das? Das lernen wir in Teil 4!"

---

**Ende Teil 3** 🎉
