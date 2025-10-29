# Vorlesungsstruktur: Android Compose Grundlagen (90 Minuten)
## Basierend auf dem Pokedex-Projekt

---

## Zeitplan Übersicht

| Zeit | Thema | Folien |
|------|-------|--------|
| 0-15 Min | Einführung & Projektübersicht | 1-8 |
| 15-40 Min | Layout-Grundlagen: Text, Listen, Bilder | 9-28 |
| 40-65 Min | Lifecycle & State Management | 29-48 |
| 65-85 Min | ViewModel-Konzept (ohne Libs) | 49-66 |
| 85-90 Min | Zusammenfassung & Ausblick | 67-70 |

---

## TEIL 1: EINFÜHRUNG (0-15 Min) - 8 Folien

### Folie 1: Titel
- **Titel:** Android Jetpack Compose - Moderne UI-Entwicklung
- **Untertitel:** Layout-Grundlagen, State Management & ViewModel
- **Praktisches Beispiel:** Pokedex App

### Folie 2: Agenda
- Layout-Grundlagen (Text, Listen, Bilder)
- Lifecycle & State Management
- ViewModel-Konzept
- Live-Demo: Pokedex App

### Folie 3: Lernziele
Nach dieser Vorlesung können Sie:
- Composable Functions für UI-Layouts erstellen
- State Management in Compose verstehen
- ViewModel für Business Logic implementieren
- Liste von API-Daten anzeigen

### Folie 4: Das Pokedex-Projekt
- **Screenshot:** App-Übersicht (Liste + Detail)
- **Features:**
  - 150 Pokemon aus PokeAPI laden
  - Liste mit Bildern anzeigen
  - Detailansicht mit Informationen
- **Technologien:** Kotlin, Jetpack Compose, Retrofit, Material 3

### Folie 5: Projektstruktur
```
app/src/main/java/.../pokedexcompose/
├── MainActivity.kt
├── model/
│   └── Pokemon.kt
├── ui/screen/
│   ├── PokemonListScreen.kt
│   └── PokemonDetailScreen.kt
└── viewmodel/
    ├── PokemonListViewModel.kt
    └── PokemonDetailViewModel.kt
```

### Folie 6: MVVM-Architektur im Überblick
```
┌─────────────┐
│    View     │  Composable Functions
│  (Compose)  │  PokemonListScreen, PokemonDetailScreen
└──────┬──────┘
       │ observiert State
       ↓
┌─────────────┐
│  ViewModel  │  Business Logic & State
│             │  PokemonListViewModel
└──────┬──────┘
       │ verwendet
       ↓
┌─────────────┐
│    Model    │  Datenklassen
│             │  Pokemon, Sprites, Type
└─────────────┘
```

### Folie 7: XML vs. Compose - Der Paradigmenwechsel
| Traditional XML | Modern Compose |
|-----------------|----------------|
| Deklarativ (XML-Dateien) | Deklarativ (Kotlin-Code) |
| findViewById() | Direkte Referenzen |
| RecyclerView + Adapter | LazyColumn + items {} |
| Imperative Updates | Reactive Recomposition |
| 2 Sprachen (XML + Kotlin) | 1 Sprache (Kotlin) |

### Folie 8: Was ist eine Composable Function?
```kotlin
@Composable
fun Greeting(name: String) {
    Text(text = "Hello, $name!")
}
```
- Annotiert mit `@Composable`
- Beschreibt UI deklarativ
- Automatische Recomposition bei State-Änderungen
- Kein `return` - rendert direkt

---

## TEIL 2: LAYOUT-GRUNDLAGEN (15-40 Min) - 20 Folien

### Folie 9: Layout-Grundlagen - Übersicht
Drei Kern-Elemente:
1. **Text** - Textdarstellung & Typography
2. **Listen** - LazyColumn für große Datensätze
3. **Bilder** - AsyncImage für Netzwerk-Bilder

### Folie 10: Text in Compose - Grundlagen
```kotlin
@Composable
fun PokemonName(name: String) {
    Text(
        text = name,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary
    )
}
```
**Projekt-Beispiel:** `PokemonListScreen.kt:82`

### Folie 11: Text - Material 3 Typography
```kotlin
// Im Projekt verwendet:
Text(text = "Pokedex", style = MaterialTheme.typography.titleLarge)
Text(text = pokemon.name, style = MaterialTheme.typography.bodyLarge)
Text(text = "Height: ${pokemon.height}", style = MaterialTheme.typography.bodyMedium)
```
- `titleLarge`, `bodyLarge`, `bodyMedium` - vordefinierte Stile
- Automatische Anpassung an Theme (Dark Mode)

### Folie 12: Text - String-Formatierung im Projekt
```kotlin
// Kapitalisierung (PokemonListScreen.kt)
pokemon.name.replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(Locale.getDefault())
    else it.toString()
}

// Format mit Einheiten (PokemonDetailScreen.kt)
"Height: ${pokemon.height / 10.0} m"
"Weight: ${pokemon.weight / 10.0} kg"
```

### Folie 13: Text - Praktisches Beispiel
```kotlin
@Composable
fun PokemonTypeText(types: List<TypeSlot>) {
    Text(
        text = types.joinToString(", ") {
            it.type.name.replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase() else char.toString()
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
```
**Quelle:** `PokemonDetailScreen.kt:58-65`

### Folie 14: Modifiers - Das Styling-System
```kotlin
Text(
    text = "Pokedex",
    modifier = Modifier
        .fillMaxWidth()           // Breite: 100%
        .padding(16.dp)           // Innenabstand
        .background(Color.Red)    // Hintergrundfarbe
        .clickable { /* ... */ }  // Klick-Handler
)
```
- Fluent API (Verkettung)
- Reihenfolge ist wichtig!
- `dp` = Density-independent Pixels

### Folie 15: Bilder - AsyncImage mit Coil
```kotlin
@Composable
fun PokemonImage(imageUrl: String?, name: String) {
    AsyncImage(
        model = imageUrl,
        contentDescription = name,
        modifier = Modifier.size(80.dp),
        contentScale = ContentScale.Fit
    )
}
```
**Projekt-Beispiel:** `PokemonListScreen.kt:68-73`

### Folie 16: Bilder - Wie funktioniert AsyncImage?
1. **Lazy Loading:** Bild wird asynchron geladen
2. **Caching:** Automatisches Caching (Memory + Disk)
3. **Placeholder:** Optional während des Ladens
4. **Error Handling:** Fallback bei Fehler

**Library:** Coil (io.coil-kt:coil-compose:2.5.0)

### Folie 17: Bilder - Erweiterte Optionen
```kotlin
AsyncImage(
    model = ImageRequest.Builder(LocalContext.current)
        .data(pokemon.sprites.front_default)
        .crossfade(true)                    // Fade-In Animation
        .placeholder(R.drawable.loading)    // Während Laden
        .error(R.drawable.error)            // Bei Fehler
        .build(),
    contentDescription = pokemon.name,
    modifier = Modifier.size(200.dp),
    contentScale = ContentScale.Crop        // Zuschneiden
)
```

### Folie 18: Listen - RecyclerView vs. LazyColumn
**RecyclerView (Traditional):**
```kotlin
// XML Layout definieren
// Adapter erstellen (100+ Zeilen Code)
// ViewHolder implementieren
// RecyclerView konfigurieren
```

**LazyColumn (Compose):**
```kotlin
LazyColumn {
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon)
    }
}
```
✅ **90% weniger Code!**

### Folie 19: Listen - LazyColumn Grundlagen
```kotlin
@Composable
fun PokemonList(pokemonList: List<Pokemon>, onPokemonClick: (Pokemon) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp)
    ) {
        items(pokemonList) { pokemon ->
            PokemonListItem(
                pokemon = pokemon,
                onClick = { onPokemonClick(pokemon) }
            )
        }
    }
}
```
**Quelle:** `PokemonListScreen.kt:47-55`

### Folie 20: Listen - Wie funktioniert Lazy Loading?
```
┌─────────────────┐
│ ┌─────────────┐ │ ← Item 1 (gerendert)
│ │  Pokemon 1  │ │
│ └─────────────┘ │
│ ┌─────────────┐ │ ← Item 2 (gerendert)
│ │  Pokemon 2  │ │
│ └─────────────┘ │
│ ┌─────────────┐ │ ← Item 3 (gerendert)
│ │  Pokemon 3  │ │
│ └─────────────┘ │
└─────────────────┘
  (Pokemon 4-150: NICHT gerendert)
```
**Vorteil:** Nur sichtbare Items + Buffer werden erstellt

### Folie 21: Listen - Item-Composable
```kotlin
@Composable
fun PokemonListItem(pokemon: Pokemon, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            AsyncImage(model = pokemon.sprites.front_default, ...)
            Column { Text(text = pokemon.name) }
        }
    }
}
```
**Quelle:** `PokemonListScreen.kt:57-88`

### Folie 22: Layout-Container - Column, Row, Box
```kotlin
// Vertikal
Column { Text("1"); Text("2") }

// Horizontal
Row { Text("1"); Text("2") }

// Übereinander (Stacking)
Box {
    Image(...)
    Text(modifier = Modifier.align(Alignment.BottomCenter), ...)
}
```

### Folie 23: Layout im Projekt - PokemonListItem
```kotlin
Row(modifier = Modifier.padding(8.dp)) {
    // Bild (links)
    AsyncImage(
        model = pokemon.sprites.front_default,
        modifier = Modifier.size(80.dp)
    )
    Spacer(modifier = Modifier.width(8.dp))
    // Text (rechts)
    Column {
        Text(text = pokemon.name)
        Text(text = "#${pokemon.id}")
    }
}
```

### Folie 24: Material 3 Components - Card
```kotlin
Card(
    modifier = Modifier.fillMaxWidth(),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
) {
    // Content hier
}
```
**Verwendung:** `PokemonListScreen.kt`, `PokemonDetailScreen.kt`

### Folie 25: Material 3 Components - Scaffold
```kotlin
Scaffold(
    topBar = {
        TopAppBar(
            title = { Text("Pokedex") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        )
    }
) { paddingValues ->
    // Content mit padding
    LazyColumn(modifier = Modifier.padding(paddingValues)) { ... }
}
```

### Folie 26: Spacing & Padding
```kotlin
// Padding (Innenabstand)
modifier = Modifier.padding(16.dp)
modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)

// Spacer (Abstand zwischen Elementen)
Spacer(modifier = Modifier.height(8.dp))
Spacer(modifier = Modifier.width(16.dp))

// Arrangement in Row/Column
Row(horizontalArrangement = Arrangement.SpaceEvenly) { ... }
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { ... }
```

### Folie 27: PokemonDetailScreen - Komplexes Layout
```kotlin
Column(modifier = Modifier.verticalScroll(...)) {
    // Großes Bild
    AsyncImage(modifier = Modifier.size(200.dp), ...)

    // Name
    Text(text = pokemon.name, style = MaterialTheme.typography.headlineMedium)

    // Typen
    Card { Text(text = pokemon.types.joinToString(...)) }

    // Stats (Height & Weight)
    Card {
        Row(horizontalArrangement = Arrangement.SpaceEvenly) {
            Column { Text("Height"); Text("${pokemon.height / 10.0} m") }
            Column { Text("Weight"); Text("${pokemon.weight / 10.0} kg") }
        }
    }
}
```
**Quelle:** `PokemonDetailScreen.kt`

### Folie 28: Live-Demo - Layout-Grundlagen
**Zeigen im Code:**
1. `PokemonListScreen.kt` - LazyColumn mit AsyncImage
2. `PokemonDetailScreen.kt` - Verschachtelte Layouts
3. Live-Änderung: Text-Style ändern → Hot Reload

---

## TEIL 3: LIFECYCLE & STATE MANAGEMENT (40-65 Min) - 20 Folien

### Folie 29: Lifecycle & State - Übersicht
**Zentrale Fragen:**
1. Was ist State?
2. Wann wird die UI neu gerendert?
3. Wie überleben Daten Configuration Changes?
4. Wie funktioniert Recomposition?

### Folie 30: Was ist State?
**Definition:** State = Daten, die sich über die Zeit ändern können und die UI beeinflussen

**Beispiele:**
- Ladeliste von Pokemon (leer → 150 Items)
- Loading-Status (true → false)
- Textfeld-Eingabe
- Toggle-Button (an/aus)

### Folie 31: State in Compose - remember
```kotlin
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }

    Button(onClick = { count++ }) {
        Text("Clicks: $count")
    }
}
```
- `remember` = State überlebt Recomposition
- `mutableStateOf` = Observable State
- `by` = Property Delegate (Kotlin)

### Folie 32: Problem: Configuration Changes
```kotlin
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }  // ❌ Verloren bei Rotation!
    Button(onClick = { count++ }) { Text("Clicks: $count") }
}
```
**Problem:** Bei Bildschirm-Rotation geht `count` verloren!

**Lösung:** ViewModel (später)

### Folie 33: Recomposition - Wie funktioniert es?
```
1. State ändert sich
   ↓
2. Compose markiert betroffene Composables
   ↓
3. Nur geänderte Teile werden neu gerendert
   ↓
4. UI ist aktuell
```

**Smart Recomposition:** Nicht die ganze UI, nur betroffene Composables!

### Folie 34: Recomposition - Beispiel
```kotlin
@Composable
fun PokemonList(pokemonList: List<Pokemon>) {  // ← pokemonList ändert sich
    LazyColumn {
        items(pokemonList) { pokemon ->  // ← Nur neue Items werden gerendert
            PokemonListItem(pokemon)
        }
    }
}
```

### Folie 35: State Hoisting - Konzept
**Problem:** State in Child-Composable ist nicht von außen steuerbar

**Lösung:** State nach oben verschieben (Hoisting)

```kotlin
// ❌ Schlecht: State im Child
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }
    Button(onClick = { count++ }) { Text("$count") }
}

// ✅ Gut: State im Parent
@Composable
fun Counter(count: Int, onIncrement: () -> Unit) {
    Button(onClick = onIncrement) { Text("$count") }
}
```

### Folie 36: State Hoisting - Projekt-Beispiel
```kotlin
// Parent: PokemonListScreen
@Composable
fun PokemonListScreen(onPokemonClick: (Pokemon) -> Unit) {  // ← Callback
    PokemonList(
        pokemonList = state.pokemonList,
        onPokemonClick = onPokemonClick  // ← Weitergeben
    )
}

// Child: PokemonList
@Composable
fun PokemonList(pokemonList: List<Pokemon>, onPokemonClick: (Pokemon) -> Unit) {
    LazyColumn {
        items(pokemonList) { pokemon ->
            PokemonListItem(
                pokemon = pokemon,
                onClick = { onPokemonClick(pokemon) }  // ← Aufrufen
            )
        }
    }
}
```

### Folie 37: StateFlow - Reactive Streams
```kotlin
// ViewModel
private val _uiState = MutableStateFlow<PokemonListUiState>(Loading)
val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

// Composable
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()  // ← Automatische Recomposition!

    when (uiState) {
        is Loading -> CircularProgressIndicator()
        is Success -> PokemonList(uiState.pokemonList)
        is Error -> ErrorMessage(uiState.message)
    }
}
```

### Folie 38: StateFlow vs. LiveData
| LiveData | StateFlow |
|----------|-----------|
| Android-spezifisch | Kotlin Coroutines |
| Lifecycle-aware | Manual lifecycle handling |
| `observe()` | `collectAsState()` |
| Nullable Werte | Non-nullable by default |
| ❌ Nicht ideal für Compose | ✅ Perfekt für Compose |

### Folie 39: Sealed Classes für UI State
```kotlin
sealed class PokemonListUiState {
    object Loading : PokemonListUiState()
    data class Success(val pokemonList: List<Pokemon>) : PokemonListUiState()
    data class Error(val message: String) : PokemonListUiState()
}
```

**Vorteile:**
- Type-safe
- Exhaustive `when` (Compiler erzwingt alle Fälle)
- Klare State-Repräsentation

### Folie 40: UI State - when Expression
```kotlin
when (val state = uiState) {
    is PokemonListUiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
    is PokemonListUiState.Success -> {
        PokemonList(pokemonList = state.pokemonList, ...)
    }
    is PokemonListUiState.Error -> {
        ErrorMessage(message = state.message, ...)
    }
}
```
**Quelle:** `PokemonListScreen.kt:28-43`

### Folie 41: Lifecycle-aware State - collectAsState()
```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    // collectAsState() beachtet Lifecycle automatisch
    // → Stoppt bei onPause()
    // → Startet bei onResume()
}
```

### Folie 42: Side Effects - LaunchedEffect
```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    LaunchedEffect(Unit) {
        viewModel.loadPokemon()  // Einmalig beim ersten Render
    }

    val uiState by viewModel.uiState.collectAsState()
    // ...
}
```
**Wann verwenden:**
- Einmalige Aktionen (z.B. Daten laden)
- API-Calls
- Navigation

### Folie 43: Side Effects - DisposableEffect
```kotlin
@Composable
fun PokemonDetailScreen(pokemon: Pokemon) {
    DisposableEffect(pokemon.id) {
        // Setup (z.B. Listener registrieren)
        val listener = registerListener(pokemon.id)

        onDispose {
            // Cleanup (z.B. Listener entfernen)
            unregisterListener(listener)
        }
    }
}
```

### Folie 44: Composable Lifecycle
```
┌─────────────────┐
│   Enter Tree    │  1. Initial Composition
└────────┬────────┘
         │
         ↓
┌─────────────────┐
│  Recomposition  │  2. State ändert sich (0..n mal)
└────────┬────────┘
         │
         ↓
┌─────────────────┐
│   Leave Tree    │  3. Wird aus Composition entfernt
└─────────────────┘
```

### Folie 45: State Management im Projekt - Überblick
```
PokemonListViewModel
    ↓
_uiState (MutableStateFlow)
    ↓ Wert ändern
uiState (StateFlow - read-only)
    ↓ collectAsState()
PokemonListScreen (Composable)
    ↓ Recomposition
LazyColumn mit Pokemon-Liste
```

### Folie 46: Projekt-Beispiel - Loading State
```kotlin
// ViewModel
private val _uiState = MutableStateFlow<PokemonListUiState>(
    PokemonListUiState.Loading  // Initial State
)

init {
    loadPokemon()  // Starte Laden
}

private fun loadPokemon() {
    apiService.getPokemonList(limit = 150, offset = 0).enqueue(
        object : Callback<PokemonListResponse> {
            override fun onResponse(...) {
                // _uiState.value = Success(...)  ← State ändern
            }
            override fun onFailure(...) {
                // _uiState.value = Error(...)  ← State ändern
            }
        }
    )
}
```

### Folie 47: Thread Safety - synchronized
```kotlin
private fun loadPokemon() {
    // 150 parallele API-Calls!
    pokemonNames.forEach { name ->
        apiService.getPokemon(name).enqueue(object : Callback<Pokemon> {
            override fun onResponse(call: Call<Pokemon>, response: Response<Pokemon>) {
                synchronized(this@PokemonListViewModel) {  // ← Thread-safe!
                    pokemonList.add(response.body()!!)
                    loadedCount++
                    if (loadedCount == totalCount) {
                        _uiState.value = Success(pokemonList.sortedBy { it.id })
                    }
                }
            }
        })
    }
}
```
**Quelle:** `PokemonListViewModel.kt:40-68`

### Folie 48: Live-Demo - State Management
**Zeigen im Code:**
1. `PokemonListViewModel.kt` - StateFlow Definition
2. `PokemonListScreen.kt` - collectAsState()
3. Breakpoint setzen → State-Änderung beobachten

---

## TEIL 4: VIEWMODEL-KONZEPT (65-85 Min) - 18 Folien

### Folie 49: ViewModel - Warum?
**Probleme ohne ViewModel:**
- State geht bei Configuration Changes verloren
- Business Logic in Composables (schwer testbar)
- Keine Trennung von UI und Daten

**Lösung: ViewModel**
- Überlebt Configuration Changes (Rotation, etc.)
- Hält UI State
- Business Logic (API-Calls, Datenverarbeitung)

### Folie 50: ViewModel Lifecycle
```
Activity/Fragment Lifecycle:
onCreate → onStart → onResume → onPause → onStop → onDestroy
  ↓                                                      ↓
  ↓ (Rotation)                                          ↓
  ↓                                                      ↓
onCreate → onStart → onResume                     onCleared()
                                                        ↑
                                                        │
                                                  ViewModel stirbt
```

**ViewModel überlebt Rotation!**

### Folie 51: ViewModel - Grundstruktur
```kotlin
class PokemonListViewModel : ViewModel() {
    // 1. Private mutable state (nur ViewModel kann ändern)
    private val _uiState = MutableStateFlow<PokemonListUiState>(Loading)

    // 2. Public immutable state (UI kann nur lesen)
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    // 3. Init-Block für initiale Aktionen
    init {
        loadPokemon()
    }

    // 4. Business Logic
    private fun loadPokemon() { /* API-Calls */ }

    // 5. Public Actions
    fun retry() { loadPokemon() }
}
```

### Folie 52: ViewModel im Projekt - PokemonListViewModel
```kotlin
class PokemonListViewModel : ViewModel() {
    private val apiService = PokeApiService.create()

    private val _uiState = MutableStateFlow<PokemonListUiState>(
        PokemonListUiState.Loading
    )
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    private fun loadPokemon() {
        // 1. Lade Liste von Pokemon-Namen
        // 2. Lade Details für jeden Pokemon
        // 3. Update UI State
    }

    fun retry() {
        _uiState.value = PokemonListUiState.Loading
        loadPokemon()
    }
}
```
**Quelle:** `PokemonListViewModel.kt`

### Folie 53: ViewModel ohne Libraries - Pure Kotlin
**Wichtig:** Dieses Projekt verwendet `androidx.lifecycle:lifecycle-viewmodel-ktx`

**Aber:** Konzeptuell kann man ViewModel auch ohne Library implementieren:

```kotlin
// Einfaches ViewModel-Konzept
open class SimpleViewModel {
    private val stateFlows = mutableListOf<MutableStateFlow<*>>()

    protected fun <T> createStateFlow(initial: T): MutableStateFlow<T> {
        val flow = MutableStateFlow(initial)
        stateFlows.add(flow)
        return flow
    }

    fun clear() {
        stateFlows.forEach { /* cleanup */ }
    }
}
```

### Folie 54: ViewModel - Instanziierung in Compose
```kotlin
@Composable
fun PokemonListScreen(
    viewModel: PokemonListViewModel = viewModel()  // ← Automatische Instanziierung
) {
    val uiState by viewModel.uiState.collectAsState()
    // ...
}
```

**`viewModel()` macht:**
1. Prüft ob ViewModel existiert
2. Wenn ja: Existierendes zurückgeben
3. Wenn nein: Neues erstellen und speichern

### Folie 55: ViewModel Scope - viewModelScope
```kotlin
class PokemonListViewModel : ViewModel() {
    init {
        viewModelScope.launch {  // ← Coroutine Scope
            // API-Calls mit Coroutines
            val pokemon = apiService.getPokemonSuspend(1)
            _uiState.value = Success(pokemon)
        }
        // Wird automatisch gecancelt bei onCleared()
    }
}
```

**Vorteil:** Automatisches Cleanup (keine Memory Leaks)

### Folie 56: Projekt ohne viewModelScope - Callbacks
```kotlin
// Aktuell im Projekt: Retrofit Callbacks
apiService.getPokemon(name).enqueue(object : Callback<Pokemon> {
    override fun onResponse(call: Call<Pokemon>, response: Response<Pokemon>) {
        synchronized(this@PokemonListViewModel) {
            pokemonList.add(response.body()!!)
            // ...
        }
    }
    override fun onFailure(call: Call<Pokemon>, t: Throwable) {
        Log.e("PokemonListViewModel", "Error loading pokemon: ${t.message}")
    }
})
```

**Alternative mit Coroutines:**
```kotlin
viewModelScope.launch {
    try {
        val pokemon = apiService.getPokemonSuspend(name)
        pokemonList.add(pokemon)
    } catch (e: Exception) {
        Log.e("PokemonListViewModel", "Error: ${e.message}")
    }
}
```

### Folie 57: State Management - Unidirectional Data Flow
```
┌──────────────────────────────────────┐
│          ViewModel                    │
│  ┌─────────────────────────────┐     │
│  │    State (StateFlow)         │     │
│  │  _uiState.value = Success()  │     │
│  └────────────┬─────────────────┘     │
│               │                        │
│               ↓ (emit)                 │
│  ┌─────────────────────────────┐     │
│  │   Public State (read-only)  │     │
│  │   uiState: StateFlow        │     │
│  └────────────┬─────────────────┘     │
└───────────────┼──────────────────────┘
                │
                ↓ (collect)
┌───────────────┴──────────────────────┐
│          Composable (UI)              │
│  val state by uiState.collectAsState()│
│                                       │
│  when (state) {                       │
│    Loading -> Spinner()               │
│    Success -> List(data)              │
│  }                                    │
│                                       │
│  Button(onClick = { vm.retry() })     │
└───────────────┬──────────────────────┘
                │
                ↓ (action)
┌───────────────┴──────────────────────┐
│          ViewModel                    │
│  fun retry() { loadPokemon() }        │
└───────────────────────────────────────┘
```

### Folie 58: PokemonListViewModel - Vollständiger Flow
```kotlin
// 1. ViewModel wird erstellt
init {
    loadPokemon()  // Startet Laden
}

// 2. Erster API-Call (Liste)
private fun loadPokemon() {
    _uiState.value = Loading
    apiService.getPokemonList(150, 0).enqueue { response ->
        val names = response.results.map { it.name }
        loadPokemonDetails(names)  // → Schritt 3
    }
}

// 3. 150 parallele Detail-Calls
private fun loadPokemonDetails(names: List<String>) {
    names.forEach { name ->
        apiService.getPokemon(name).enqueue { pokemon ->
            synchronized(this) {
                pokemonList.add(pokemon)
                if (pokemonList.size == names.size) {
                    _uiState.value = Success(pokemonList.sortedBy { it.id })
                }
            }
        }
    }
}
```

### Folie 59: Error Handling im ViewModel
```kotlin
private fun loadPokemon() {
    apiService.getPokemonList(150, 0).enqueue(object : Callback<PokemonListResponse> {
        override fun onResponse(call: Call<PokemonListResponse>, response: Response<PokemonListResponse>) {
            if (response.isSuccessful) {
                // Success path
            } else {
                _uiState.value = Error("HTTP ${response.code()}")
            }
        }

        override fun onFailure(call: Call<PokemonListResponse>, t: Throwable) {
            _uiState.value = Error("Network error: ${t.message}")
        }
    })
}
```

### Folie 60: UI reagiert auf Error State
```kotlin
is PokemonListUiState.Error -> {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = state.message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { viewModel.retry() }) {
            Text("Retry")
        }
    }
}
```

### Folie 61: PokemonDetailViewModel - Einfacheres Beispiel
```kotlin
class PokemonDetailViewModel : ViewModel() {
    private val _pokemon = MutableStateFlow<Pokemon?>(null)
    val pokemon: StateFlow<Pokemon?> = _pokemon.asStateFlow()

    fun setPokemon(pokemon: Pokemon) {
        _pokemon.value = pokemon
    }
}
```

**Warum so einfach?**
- Keine Netzwerk-Calls (Daten kommen von Liste)
- Nur State-Holder für Navigation
- Überlebt Configuration Changes

### Folie 62: ViewModel Best Practices
✅ **Do:**
- Private mutable state, public immutable state
- Business Logic im ViewModel
- State als sealed class
- Error Handling
- Logging

❌ **Don't:**
- Context im ViewModel speichern (Memory Leak!)
- View-Referenzen im ViewModel
- UI Logic im ViewModel (z.B. String-Formatierung)
- Direkte Abhängigkeiten zu Android Framework

### Folie 63: Testing ViewModels
```kotlin
@Test
fun `loadPokemon should update state to Success`() = runTest {
    // Arrange
    val fakeApiService = FakePokeApiService()
    val viewModel = PokemonListViewModel(fakeApiService)

    // Act
    advanceUntilIdle()  // Warte auf Coroutines

    // Assert
    val state = viewModel.uiState.value
    assertTrue(state is PokemonListUiState.Success)
    assertEquals(150, (state as Success).pokemonList.size)
}
```

**Vorteil:** ViewModel ist unabhängig von UI → einfach testbar

### Folie 64: ViewModel vs. remember
| remember | ViewModel |
|----------|-----------|
| Überlebt Recomposition | Überlebt Configuration Changes |
| Geht bei Rotation verloren | Überlebt Rotation |
| Für UI State (z.B. Scroll Position) | Für Business Logic & Daten |
| Composable-lokal | Activity/Fragment-Scope |
| `var count by remember { mutableStateOf(0) }` | `class MyViewModel : ViewModel()` |

### Folie 65: Wann was verwenden?
**`remember`:**
- Temporärer UI State (Scroll, Fokus, Animationen)
- Sehr kurzlebige Daten
- Keine Business Logic

**`ViewModel`:**
- Daten von API/Datenbank
- Business Logic
- State der Configuration Changes überleben soll
- Komplexe State Management

### Folie 66: Live-Demo - ViewModel
**Zeigen im Code:**
1. `PokemonListViewModel.kt` - Vollständige Implementierung
2. App starten → Liste lädt
3. Gerät rotieren → Daten bleiben erhalten!
4. Breakpoint bei `_uiState.value = Success(...)` setzen

---

## TEIL 5: ZUSAMMENFASSUNG & AUSBLICK (85-90 Min) - 4 Folien

### Folie 67: Zusammenfassung - Was haben wir gelernt?

**1. Layout-Grundlagen:**
- Text mit Material 3 Typography
- AsyncImage für Netzwerk-Bilder (Coil)
- LazyColumn für effiziente Listen
- Modifiers für Styling
- Material 3 Components (Card, Scaffold, TopAppBar)

**2. Lifecycle & State Management:**
- State mit `remember` und `mutableStateOf`
- StateFlow für reaktive UI
- Sealed Classes für type-safe State
- Recomposition & Smart UI Updates
- collectAsState() für Lifecycle-aware State

**3. ViewModel-Konzept:**
- Trennung von UI und Business Logic
- State Management mit StateFlow
- Überlebt Configuration Changes
- Unidirectional Data Flow
- Error Handling & Retry Logic

### Folie 68: Architektur-Übersicht (Wiederholung)
```
┌─────────────────────────────────────────────┐
│              MainActivity.kt                 │
│         (Single Activity Compose)            │
└──────────────────┬──────────────────────────┘
                   │
                   ↓
┌─────────────────────────────────────────────┐
│           PokemonListScreen.kt               │
│              (Composable UI)                 │
│  - LazyColumn mit Pokemon-Liste              │
│  - AsyncImage für Bilder                     │
│  - collectAsState() für reaktive UI          │
└──────────────────┬──────────────────────────┘
                   │ observiert
                   ↓
┌─────────────────────────────────────────────┐
│         PokemonListViewModel.kt              │
│           (Business Logic)                   │
│  - StateFlow<PokemonListUiState>             │
│  - loadPokemon() mit API-Calls               │
│  - Error Handling & Retry                    │
└──────────────────┬──────────────────────────┘
                   │ verwendet
                   ↓
┌─────────────────────────────────────────────┐
│          PokeApiService.kt                   │
│            (Retrofit API)                    │
│  - GET /pokemon?limit=150                    │
│  - GET /pokemon/{name}                       │
└──────────────────┬──────────────────────────┘
                   │
                   ↓
           https://pokeapi.co/api/v2/
```

### Folie 69: Ausblick - Was kommt als Nächstes?

**Erweiterte Themen:**
1. **Navigation:** NavHost, NavController, DeepLinks
2. **Dependency Injection:** Hilt/Koin für ViewModel
3. **Persistenz:** Room Database für Offline-Modus
4. **Coroutines:** Suspend Functions statt Callbacks
5. **Testing:** Unit Tests, UI Tests mit Compose
6. **Animations:** AnimatedVisibility, Transitions
7. **Performance:** Stability, Keys, Derivations

**Projekt-Erweiterungen:**
- Suche/Filter für Pokemon
- Favoriten-System (SharedPreferences)
- Offline-Caching (Room)
- Detail-View mit mehr Stats
- Grid-Layout Optionen

### Folie 70: Ressourcen & Q&A

**Offizielle Dokumentation:**
- https://developer.android.com/jetpack/compose
- https://developer.android.com/topic/libraries/architecture/viewmodel

**Projekt-Code:**
- GitHub: [Repository-Link]
- Lokaler Pfad: `/Users/patrickwire/AndroidStudioProjects/PokedexXML`

**API:**
- PokeAPI: https://pokeapi.co/

**Fragen?**
📧 [Ihre E-Mail]
💬 [Office Hours / Sprechstunde]

---

## ZUSÄTZLICHE NOTIZEN FÜR DOZENTEN

### Timing-Tipps:
- **Teil 1 (15 Min):** Schnell durchgehen, Fokus auf Live-Demo
- **Teil 2 (25 Min):** Code-Beispiele zeigen, Hot Reload demonstrieren
- **Teil 3 (25 Min):** State-Konzept gut erklären (wichtigste Teil!)
- **Teil 4 (20 Min):** ViewModel-Flow Step-by-Step durchgehen
- **Teil 5 (5 Min):** Kurz halten, Zeit für Fragen lassen

### Live-Demo Checkpoints:
1. **Nach Teil 2:** PokemonListScreen.kt zeigen
2. **Nach Teil 3:** State-Änderung im Debugger zeigen
3. **Nach Teil 4:** App rotieren → Daten bleiben!

### Interaktive Elemente:
- **Umfrage:** "Wer hat schon mit XML Android entwickelt?"
- **Quiz:** "Was überlebt Configuration Changes: remember oder ViewModel?"
- **Hands-on:** "Ändert die Farbe der TopAppBar in eurem Code"

### Häufige Fragen (FAQ):
1. **"Warum Compose statt XML?"** → Weniger Code, type-safe, moderne Kotlin Features
2. **"Muss ich ViewModel verwenden?"** → Nein, aber Best Practice für Production
3. **"Was ist der Unterschied zu React?"** → Ähnliches Konzept (declarative UI), andere Implementierung
4. **"Kann ich XML und Compose mischen?"** → Ja! AndroidView und ComposeView
5. **"Ist Compose production-ready?"** → Ja, seit 2021 stable (Google nutzt es selbst)

### Code-Snippets für Live-Coding:
```kotlin
// Schnelles Beispiel für State
@Composable
fun ClickCounter() {
    var clicks by remember { mutableStateOf(0) }
    Button(onClick = { clicks++ }) {
        Text("Clicked $clicks times")
    }
}
```

### Backup-Folien (falls Zeit übrig):
- Compose Compiler Deep Dive
- Memory Leaks vermeiden
- Compose Phases (Composition, Layout, Drawing)
- Side Effects Übersicht (alle Arten)
