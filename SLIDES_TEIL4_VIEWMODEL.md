# TEIL 4: VIEWMODEL-KONZEPT
## Business Logic & Configuration Changes
### Dauer: 65-85 Minuten | Folien 49-66

---

## Folie 49: ViewModel - Warum?
### Das Problem ohne ViewModel

#### 🎯 Drei Hauptprobleme

```
┌────────────────────────────────────────────────────────────┐
│         PROBLEME OHNE VIEWMODEL                            │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  ❌ PROBLEM 1: Configuration Changes                      │
│     State geht bei Rotation verloren                       │
│     → Daten müssen neu geladen werden                      │
│     → Schlechte User Experience                            │
│                                                            │
│  ❌ PROBLEM 2: Business Logic in UI                       │
│     API-Calls in Composables                               │
│     → Schwer testbar                                       │
│     → Keine Trennung von Concerns                          │
│                                                            │
│  ❌ PROBLEM 3: Keine zentrale State-Verwaltung            │
│     State über mehrere Composables verteilt                │
│     → Inkonsistenzen möglich                               │
│     → Schwer zu debuggen                                   │
│                                                            │
└────────────────────────────────────────────────────────────┘
```

#### 📱 Problem 1: Configuration Changes

```kotlin
// ❌ OHNE ViewModel
@Composable
fun PokemonListScreen() {
    var pokemonList by remember { mutableStateOf(emptyList<Pokemon>()) }

    LaunchedEffect(Unit) {
        // API-Call in Composable
        val response = apiService.getPokemonList(150, 0)
        pokemonList = response.results
    }

    LazyColumn {
        items(pokemonList) { pokemon -> /* ... */ }
    }
}

// Szenario:
// 1. App starten → API lädt 150 Pokemon (2 Sekunden)
// 2. Liste wird angezeigt ✅
// 3. User rotiert Gerät 🔄
// 4. remember State geht verloren! 💥
// 5. API lädt ERNEUT 150 Pokemon (2 Sekunden) 😱
// 6. Schlechte UX!
```

```kotlin
// ✅ MIT ViewModel
class PokemonListViewModel : ViewModel() {
    private val _pokemonList = MutableStateFlow(emptyList<Pokemon>())
    val pokemonList = _pokemonList.asStateFlow()

    init {
        loadPokemon()  // Nur einmal!
    }
}

@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val pokemonList by viewModel.pokemonList.collectAsState()

    LazyColumn {
        items(pokemonList) { pokemon -> /* ... */ }
    }
}

// Szenario:
// 1. App starten → API lädt 150 Pokemon (2 Sekunden)
// 2. Liste wird angezeigt ✅
// 3. User rotiert Gerät 🔄
// 4. ViewModel überlebt! ✅
// 5. Liste sofort da! ✅
// 6. Gute UX!
```

#### 🧪 Problem 2: Business Logic in UI

```kotlin
// ❌ OHNE ViewModel
@Composable
fun PokemonListScreen() {
    var pokemonList by remember { mutableStateOf(emptyList<Pokemon>()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            // Business Logic in Composable! 😱
            val response = apiService.getPokemonList(150, 0)
            if (response.isSuccessful) {
                val names = response.body()!!.results.map { it.name }
                val details = names.map { apiService.getPokemon(it) }
                pokemonList = details.sortedBy { it.id }
            } else {
                error = "Error: ${response.code()}"
            }
        } catch (e: Exception) {
            error = "Network error: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    // Wie teste ich diese Logik? 🤷
    // Wie mocke ich den API-Service? 🤷
    // Wie teile ich diese Logik mit anderen Screens? 🤷
}
```

```kotlin
// ✅ MIT ViewModel
class PokemonListViewModel(
    private val apiService: PokeApiService = PokeApiService.create()
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun loadPokemon() {
        // Business Logic hier! ✅
        // Einfach testbar! ✅
        // Wiederverwendbar! ✅
    }
}

// Test:
@Test
fun `loadPokemon should emit success state`() = runTest {
    val fakeApiService = FakePokeApiService()
    val viewModel = PokemonListViewModel(fakeApiService)

    viewModel.loadPokemon()

    assertEquals(UiState.Success(...), viewModel.uiState.value)
}
```

#### 🎯 Problem 3: Keine zentrale State-Verwaltung

```kotlin
// ❌ OHNE ViewModel: State verteilt
@Composable
fun PokemonApp() {
    var pokemonList by remember { mutableStateOf(emptyList<Pokemon>()) }
    var favorites by remember { mutableStateOf(emptySet<Int>()) }
    var selectedPokemon by remember { mutableStateOf<Pokemon?>(null) }

    // State muss durch die ganze Composable-Hierarchy weitergegeben werden
    PokemonListScreen(
        pokemonList = pokemonList,
        onPokemonClick = { selectedPokemon = it }
    )
}

// ✅ MIT ViewModel: Zentraler State
class PokemonAppViewModel : ViewModel() {
    private val _pokemonList = MutableStateFlow(emptyList<Pokemon>())
    val pokemonList = _pokemonList.asStateFlow()

    private val _favorites = MutableStateFlow(emptySet<Int>())
    val favorites = _favorites.asStateFlow()

    private val _selectedPokemon = MutableStateFlow<Pokemon?>(null)
    val selectedPokemon = _selectedPokemon.asStateFlow()

    // Zentrale Verwaltung! ✅
}
```

#### ✅ Lösung: ViewModel

> **ViewModel** = Klasse die UI-bezogenen State speichert und Business Logic kapselt, und Configuration Changes überlebt.

**Vorteile:**
- ✅ Überlebt Configuration Changes (Rotation, etc.)
- ✅ Trennung von UI und Business Logic
- ✅ Zentrale State-Verwaltung
- ✅ Einfach testbar
- ✅ Lifecycle-aware (wird automatisch aufgeräumt)

---

## Folie 50: ViewModel Lifecycle
### Wann lebt ein ViewModel?

#### ⏰ ViewModel vs Activity Lifecycle

```
Activity Lifecycle:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

onCreate()
    ↓
┌─────────────────────────────────────────────────────┐
│ ViewModel created                                   │ ← Hier!
│                                                     │
│  class PokemonListViewModel : ViewModel() {         │
│      init { loadPokemon() }  ← Nur EINMAL!         │
│  }                                                  │
└─────────────────────────────────────────────────────┘
    ↓
onStart()
    ↓
onResume()
    ↓
    │
    │ ← User interagiert mit App
    │
    ↓
onPause()
    ↓
onStop()
    ↓
onDestroy()  ← ROTATION!
    ↓
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    ↓
onCreate()  ← Activity neu erstellt
    ↓
┌─────────────────────────────────────────────────────┐
│ ViewModel SAME INSTANCE!                            │ ← Noch da!
│                                                     │
│  pokemonList: 150 Pokemon ✅                        │
│  loadPokemon() wird NICHT erneut aufgerufen! ✅     │
└─────────────────────────────────────────────────────┘
    ↓
onStart()
    ↓
onResume()
    ↓
    │
    │ ← User navigiert zurück (Back Button)
    │
    ↓
onPause()
    ↓
onStop()
    ↓
onDestroy()  ← Activity final destroyed
    ↓
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
┌─────────────────────────────────────────────────────┐
│ ViewModel.onCleared()                               │ ← Cleanup!
│                                                     │
│  override fun onCleared() {                         │
│      super.onCleared()                              │
│      // Cleanup: Cancel jobs, close resources       │
│  }                                                  │
└─────────────────────────────────────────────────────┘
```

#### 🎯 ViewModel Scope

```kotlin
// ViewModel lebt länger als Activity bei Config Changes
class PokemonListViewModel : ViewModel() {
    init {
        println("ViewModel created: ${System.currentTimeMillis()}")
    }

    override fun onCleared() {
        println("ViewModel cleared: ${System.currentTimeMillis()}")
        super.onCleared()
    }
}

// Log Output:
// App Start:
// ViewModel created: 1000

// Rotation 1:
// Activity destroyed
// Activity created
// (ViewModel NICHT neu erstellt!)

// Rotation 2:
// Activity destroyed
// Activity created
// (ViewModel IMMER NOCH die gleiche Instanz!)

// Back Button:
// Activity destroyed
// ViewModel cleared: 5000
```

#### 📊 Vergleich: Activity vs ViewModel Lifecycle

| Event | Activity | ViewModel |
|-------|----------|-----------|
| **App Start** | onCreate() | init { } |
| **Screen sichtbar** | onResume() | - |
| **Rotation** | onDestroy() → onCreate() | NICHTS (überlebt!) |
| **Back Button** | onDestroy() | onCleared() |
| **Task Killed** | onDestroy() | onCleared() |
| **Process Death** | Killed | Killed |

#### 💡 Warum überlebt ViewModel?

```kotlin
// ViewModel wird von ViewModelStore gehalten
class ComponentActivity : Activity() {
    private val viewModelStore = ViewModelStore()

    fun <T : ViewModel> viewModel(key: String, factory: () -> T): T {
        // 1. Prüfe ob ViewModel schon existiert
        var viewModel = viewModelStore.get(key)

        if (viewModel == null) {
            // 2. Erstelle neues ViewModel
            viewModel = factory()
            // 3. Speichere in Store
            viewModelStore.put(key, viewModel)
        }

        return viewModel as T
    }

    override fun onDestroy() {
        if (!isChangingConfigurations) {  // ← KEY!
            // Nur bei FINAL destroy
            viewModelStore.clear()  // → onCleared()
        }
        // Bei Config Change: ViewModelStore bleibt!
    }
}
```

#### 🔑 isChangingConfigurations

```kotlin
// Android weiß: Ist es Config Change oder finaler Destroy?
override fun onDestroy() {
    if (isChangingConfigurations) {
        // Rotation, Locale-Change, etc.
        // → ViewModelStore behalten
        // → ViewModel überlebt
    } else {
        // Back Button, finish(), etc.
        // → ViewModelStore clearen
        // → ViewModel.onCleared()
    }
}
```

---

## Folie 51: ViewModel - Grundstruktur
### Aufbau eines ViewModels

#### 🏗️ Die fünf Komponenten

```kotlin
class PokemonListViewModel : ViewModel() {

    // 1️⃣ DEPENDENCIES (Optional: mit DI)
    private val apiService = PokeApiService.create()

    // 2️⃣ PRIVATE MUTABLE STATE
    private val _uiState = MutableStateFlow<PokemonListUiState>(
        PokemonListUiState.Loading
    )

    // 3️⃣ PUBLIC IMMUTABLE STATE
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    // 4️⃣ INITIALIZATION
    init {
        loadPokemon()  // Automatisch beim Erstellen
    }

    // 5️⃣ BUSINESS LOGIC (Private Methods)
    private fun loadPokemon() {
        _uiState.value = PokemonListUiState.Loading

        apiService.getPokemonList(150, 0).enqueue { response ->
            if (response.isSuccessful) {
                _uiState.value = PokemonListUiState.Success(...)
            } else {
                _uiState.value = PokemonListUiState.Error(...)
            }
        }
    }

    // 6️⃣ PUBLIC ACTIONS (für UI)
    fun retry() {
        loadPokemon()
    }

    fun refresh() {
        loadPokemon()
    }

    // 7️⃣ CLEANUP (Optional)
    override fun onCleared() {
        super.onCleared()
        println("ViewModel cleared - cleanup here")
        // Cancel jobs, close resources, etc.
    }
}
```

#### 🎯 Pattern: Private Mutable, Public Immutable

```kotlin
// ❌ FALSCH: Public mutable
class BadViewModel : ViewModel() {
    val pokemonList = MutableStateFlow(emptyList<Pokemon>())
    //  ↑ Public! UI kann direkt ändern! 😱
}

@Composable
fun BadScreen(viewModel: BadViewModel) {
    // UI kann State direkt manipulieren
    viewModel.pokemonList.value = listOf(...)  // ❌ BAD!
}

// ✅ RICHTIG: Private mutable, public immutable
class GoodViewModel : ViewModel() {
    private val _pokemonList = MutableStateFlow(emptyList<Pokemon>())
    val pokemonList: StateFlow<List<Pokemon>> = _pokemonList.asStateFlow()
    //                ↑ Read-only für UI! ✅

    fun addPokemon(pokemon: Pokemon) {
        _pokemonList.value = _pokemonList.value + pokemon
        //           ↑ Nur über diese Methode änderbar
    }
}

@Composable
fun GoodScreen(viewModel: GoodViewModel) {
    val pokemonList by viewModel.pokemonList.collectAsState()
    // viewModel.pokemonList.value = ...  // ❌ Compiler Error!
    viewModel.addPokemon(newPokemon)      // ✅ Über public method
}
```

#### 📦 Naming Conventions

```kotlin
class PokemonListViewModel : ViewModel() {
    // State: _privateState (mit _) → publicState (ohne _)
    private val _uiState = MutableStateFlow(...)
    val uiState: StateFlow = _uiState.asStateFlow()

    private val _pokemonList = MutableStateFlow(...)
    val pokemonList: StateFlow = _pokemonList.asStateFlow()

    // Actions: Verben (load, save, delete, update, etc.)
    fun loadPokemon() { }
    fun retry() { }
    fun refresh() { }
    fun selectPokemon(id: Int) { }

    // Private methods: auch Verben, aber private
    private fun fetchFromApi() { }
    private fun processResponse(data: Any) { }
}
```

#### 🎨 ViewModel im Projekt

```kotlin
// PokemonListViewModel.kt - Vollständige Struktur
class PokemonListViewModel : ViewModel() {

    // 1. Companion (für Logging)
    companion object {
        private const val TAG = "PokemonListViewModel"
    }

    // 2. Dependencies
    private val apiService = PokeApiService.create()

    // 3. State
    private val _uiState = MutableStateFlow<PokemonListUiState>(
        PokemonListUiState.Loading
    )
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    // 4. Init
    init {
        loadPokemon()
    }

    // 5. Private Business Logic
    private fun loadPokemon() {
        _uiState.value = PokemonListUiState.Loading
        Log.d(TAG, "Starting to load Pokemon from API...")

        apiService.getPokemonList(limit = 150, offset = 0)
            .enqueue(object : Callback<PokemonListResponse> {
                override fun onResponse(...) {
                    if (response.isSuccessful && response.body() != null) {
                        val pokemonListResponse = response.body()!!
                        fetchPokemonDetails(pokemonListResponse.results.map { it.name })
                    } else {
                        _uiState.value = Error("Failed: ${response.code()}")
                    }
                }

                override fun onFailure(...) {
                    _uiState.value = Error("Network error: ${t.message}")
                }
            })
    }

    private fun fetchPokemonDetails(pokemonNames: List<String>) {
        // 150 parallel API calls mit synchronized
        // (siehe Folie 39 in Teil 3)
    }

    // 6. Public Actions
    fun retry() {
        loadPokemon()
    }
}
```

---

## Folie 52: ViewModel ohne Libraries - Konzept
### Das Prinzip verstehen

#### 🎯 Core Concept

> ViewModel ist konzeptuell nur eine Klasse die State hält und länger lebt als die Activity.

#### 💡 Minimales ViewModel (ohne androidx.lifecycle)

```kotlin
// Einfachste Form: Companion Object (Singleton)
class PokemonListScreen {
    companion object {
        // State überlebt Activity Recreation
        var pokemonList: List<Pokemon> = emptyList()
        var isLoading: Boolean = false
    }
}

// Problem: Memory Leak! Wird NIE aufgeräumt!
```

#### 🏗️ Bessere Lösung: Manual Store

```kotlin
// 1. Basis ViewModel Interface
interface SimpleViewModel {
    fun onCleared()
}

// 2. ViewModelStore (hält ViewModels)
class ViewModelStore {
    private val store = mutableMapOf<String, SimpleViewModel>()

    fun <T : SimpleViewModel> get(key: String): T? {
        return store[key] as? T
    }

    fun put(key: String, viewModel: SimpleViewModel) {
        store[key] = viewModel
    }

    fun clear() {
        store.values.forEach { it.onCleared() }
        store.clear()
    }
}

// 3. Activity mit Store
class MyActivity : ComponentActivity() {
    private val viewModelStore = ViewModelStore()

    fun <T : SimpleViewModel> getViewModel(
        key: String,
        factory: () -> T
    ): T {
        var viewModel = viewModelStore.get<T>(key)
        if (viewModel == null) {
            viewModel = factory()
            viewModelStore.put(key, viewModel)
        }
        return viewModel
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!isChangingConfigurations) {
            viewModelStore.clear()  // Cleanup nur bei final destroy
        }
    }
}

// 4. Verwendung
class PokemonViewModel : SimpleViewModel {
    var pokemonList = mutableListOf<Pokemon>()

    fun loadPokemon() {
        // Load data
    }

    override fun onCleared() {
        println("Cleanup!")
    }
}

// In Activity:
val viewModel = getViewModel("pokemon") { PokemonViewModel() }
```

#### ⚖️ Was macht androidx.lifecycle.ViewModel?

```kotlin
// androidx.lifecycle.ViewModel bietet:
abstract class ViewModel {
    // 1. onCleared() Lifecycle Callback
    protected open fun onCleared() { }

    // 2. viewModelScope für Coroutines
    val viewModelScope: CoroutineScope

    // 3. Automatisches Canceling
    // 4. Lifecycle Integration
    // 5. SavedStateHandle für Process Death
    // 6. Factory Pattern
}

// Das ist VIEL mehr als unser SimpleViewModel!
```

#### 🎯 Warum die Library verwenden?

| Feature | Ohne Library | Mit androidx.lifecycle |
|---------|--------------|----------------------|
| **Config Changes überleben** | ✅ (manuell) | ✅ (automatisch) |
| **onCleared() Callback** | ✅ (manuell) | ✅ (automatisch) |
| **Coroutine Scope** | ❌ (manuell erstellen) | ✅ (viewModelScope) |
| **Auto-Canceling** | ❌ (manuell) | ✅ (automatisch) |
| **SavedStateHandle** | ❌ | ✅ (Process Death) |
| **Testing Support** | ❌ | ✅ (TestViewModel) |
| **Compose Integration** | ❌ | ✅ (viewModel()) |
| **Fragment Support** | ❌ | ✅ (by viewModels()) |

**Fazit:** Die Library macht es VIEL einfacher! Aber das Konzept ist simpel.

---

## Folie 53: viewModelScope & Coroutines
### Structured Concurrency im ViewModel

#### 🔄 Was ist viewModelScope?

> **viewModelScope** = Ein CoroutineScope der automatisch gecancelt wird wenn ViewModel.onCleared() aufgerufen wird.

#### 🎯 Projekt: Callbacks vs Coroutines

**Aktuell im Projekt (Callbacks):**
```kotlin
// PokemonListViewModel.kt - Mit Retrofit Callbacks
private fun loadPokemon() {
    _uiState.value = PokemonListUiState.Loading

    apiService.getPokemonList(limit = 150, offset = 0)
        .enqueue(object : Callback<PokemonListResponse> {
            override fun onResponse(call: Call<...>, response: Response<...>) {
                if (response.isSuccessful) {
                    val names = response.body()!!.results.map { it.name }
                    fetchPokemonDetails(names)  // → 150 weitere Callbacks!
                }
            }

            override fun onFailure(call: Call<...>, t: Throwable) {
                _uiState.value = Error("Network error")
            }
        })
}

// Probleme:
// ❌ Callback-Hell bei 150 parallelen Calls
// ❌ Manual Thread-Safety (synchronized)
// ❌ Kein automatisches Canceling
// ❌ Komplexer Error Handling
```

**Besser mit Coroutines:**
```kotlin
// Mit suspend functions & viewModelScope
class PokemonListViewModel : ViewModel() {

    fun loadPokemon() {
        viewModelScope.launch {  // ← CoroutineScope!
            _uiState.value = PokemonListUiState.Loading

            try {
                // Suspend function (kein Callback!)
                val response = apiService.getPokemonListSuspend(150, 0)

                // 150 parallele Calls mit async
                val pokemonList = response.results.map { item ->
                    async {
                        apiService.getPokemonSuspend(item.name)
                    }
                }.awaitAll()  // Warte auf alle

                // Kein synchronized nötig! ✅
                _uiState.value = Success(pokemonList.sortedBy { it.id })

            } catch (e: Exception) {
                _uiState.value = Error("Error: ${e.message}")
            }
        }
        // Auto-canceled bei onCleared()! ✅
    }
}

// Vorteile:
// ✅ Kein Callback-Hell
// ✅ Kein synchronized nötig (structured concurrency)
// ✅ Automatisches Canceling
// ✅ Einfacher Error Handling (try-catch)
```

#### 🔍 viewModelScope im Detail

```kotlin
// Was macht viewModelScope?
abstract class ViewModel {
    // Internal: CoroutineScope mit SupervisorJob
    private val viewModelScopeInternal = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    val viewModelScope: CoroutineScope
        get() = viewModelScopeInternal

    open fun onCleared() {
        // Automatisches Canceling aller Coroutines!
        viewModelScopeInternal.cancel()
    }
}
```

#### 🎯 Strukturierte Parallelität

```kotlin
// Pattern: Parallele API-Calls mit async
fun loadPokemon() {
    viewModelScope.launch {
        _uiState.value = Loading

        // Starte 150 parallele Coroutines
        val deferreds = pokemonNames.map { name ->
            async {
                apiService.getPokemonSuspend(name)  // Suspend!
            }
        }

        // Warte auf ALLE (parallel!)
        val pokemonList = deferreds.awaitAll()

        _uiState.value = Success(pokemonList)
    }
}

// Vorteile:
// ✅ Parallele Execution (wie Callbacks)
// ✅ Strukturiert (nicht 150 separate Callbacks)
// ✅ Kein synchronized nötig
// ✅ Exception Handling einfacher
```

#### ⚡ Dispatcher wählen

```kotlin
class PokemonListViewModel : ViewModel() {

    fun loadPokemon() {
        viewModelScope.launch(Dispatchers.IO) {  // ← Background thread
            // Netzwerk-Operation
            val response = apiService.getPokemonListSuspend(150, 0)

            withContext(Dispatchers.Main) {  // ← UI thread
                // State update auf Main thread
                _uiState.value = Success(response)
            }
        }
    }

    fun saveToDatabase(pokemon: Pokemon) {
        viewModelScope.launch(Dispatchers.IO) {
            // Database-Operation
            database.insert(pokemon)
        }
    }

    fun heavyComputation() {
        viewModelScope.launch(Dispatchers.Default) {  // ← CPU-intensive
            val result = computeSomething()
            _uiState.value = Success(result)
        }
    }
}
```

#### 🔄 Retrofit Suspend Functions

```kotlin
// API Service mit suspend statt Callback
interface PokeApiService {
    // Statt: fun getPokemonList(...): Call<PokemonListResponse>
    @GET("pokemon")
    suspend fun getPokemonListSuspend(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): PokemonListResponse  // ← Direkt Response (kein Call)

    @GET("pokemon/{id}")
    suspend fun getPokemonSuspend(
        @Path("id") id: String
    ): Pokemon
}

// Verwendung im ViewModel:
viewModelScope.launch {
    val response = apiService.getPokemonListSuspend(150, 0)  // ✅ Suspend!
    // Kein .enqueue() nötig!
}
```

#### 🎯 Cancellation

```kotlin
class PokemonListViewModel : ViewModel() {

    fun loadPokemon() {
        viewModelScope.launch {
            println("Start loading")

            delay(10000)  // 10 Sekunden warten

            println("Finished loading")
            _uiState.value = Success(data)
        }
    }
}

// Szenario 1: Normal
// User öffnet Screen → "Start loading"
// Wartet 10 Sekunden
// → "Finished loading"
// → State updated

// Szenario 2: User navigiert zurück nach 2 Sekunden
// User öffnet Screen → "Start loading"
// Wartet 2 Sekunden
// User drückt Back → onCleared() → viewModelScope.cancel()
// → Job wird gecancelt
// → "Finished loading" wird NIE ausgegeben
// → State wird NIE updated
// → Kein Memory Leak! ✅
```

---

## Folie 54: ViewModel Instanziierung
### Wie bekomme ich ein ViewModel?

#### 🎯 In Compose: viewModel()

```kotlin
// Einfachste Form: Default Constructor
@Composable
fun PokemonListScreen(
    viewModel: PokemonListViewModel = viewModel()  // ← Magic!
) {
    val uiState by viewModel.uiState.collectAsState()
    // ...
}

// Was macht viewModel()?
// 1. Prüft ob ViewModel schon existiert (ViewModelStore)
// 2. Wenn nein: Erstellt neues ViewModel
// 3. Wenn ja: Gibt existierendes zurück
// 4. Key = Composable Location in Tree
```

#### 🏭 Mit Factory (Custom Constructor)

```kotlin
// ViewModel mit Parameters
class PokemonDetailViewModel(
    private val pokemonId: Int  // ← Parameter!
) : ViewModel() {
    // ...
}

// ❌ FALSCH: Geht nicht ohne Factory
@Composable
fun PokemonDetailScreen(pokemonId: Int) {
    val viewModel: PokemonDetailViewModel = viewModel()  // ❌ Error!
}

// ✅ RICHTIG: Mit Factory
@Composable
fun PokemonDetailScreen(pokemonId: Int) {
    val viewModel: PokemonDetailViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PokemonDetailViewModel(pokemonId) as T
            }
        }
    )

    // ODER kürzer mit viewModel {}:
    val viewModel: PokemonDetailViewModel = viewModel {
        PokemonDetailViewModel(pokemonId)
    }
}
```

#### 🔑 ViewModel Key

```kotlin
// Standardmäßig: Key = Composable Location
@Composable
fun MyScreen() {
    val vm1 = viewModel<MyViewModel>()  // Key = "MyScreen"
    val vm2 = viewModel<MyViewModel>()  // Gleicher Key → Gleiche Instanz!

    println(vm1 === vm2)  // true ✅
}

// Custom Key für mehrere Instanzen
@Composable
fun MyScreen() {
    val vm1 = viewModel<MyViewModel>(key = "vm1")
    val vm2 = viewModel<MyViewModel>(key = "vm2")

    println(vm1 === vm2)  // false ✅ (verschiedene Keys)
}

// Use Case: Mehrere Tabs mit eigenem ViewModel
@Composable
fun TabbedScreen() {
    var selectedTab by remember { mutableStateOf(0) }

    when (selectedTab) {
        0 -> TabContent(viewModel(key = "tab0"))
        1 -> TabContent(viewModel(key = "tab1"))
        2 -> TabContent(viewModel(key = "tab2"))
    }
}
```

#### 📦 ViewModelProvider (Traditional)

```kotlin
// In Fragment/Activity (nicht Compose):
class MyActivity : ComponentActivity() {
    // by viewModels() delegate
    private val viewModel: PokemonListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ODER manual:
        val viewModel = ViewModelProvider(this).get(PokemonListViewModel::class.java)
    }
}
```

#### 🎯 Shared ViewModel (Navigation)

```kotlin
// ViewModel zwischen Screens teilen
@Composable
fun PokedexNavigation(navController: NavHostController) {
    // ViewModel auf Navigation-Level
    val sharedViewModel: SharedViewModel = viewModel()

    NavHost(navController, startDestination = "list") {
        composable("list") {
            // Gleiche Instanz!
            PokemonListScreen(sharedViewModel)
        }
        composable("detail/{id}") {
            // Gleiche Instanz!
            PokemonDetailScreen(sharedViewModel)
        }
    }
}

// Beide Screens sehen den gleichen State!
```

#### 🏗️ Was passiert intern?

```kotlin
// Vereinfachte Implementierung von viewModel()
@Composable
inline fun <reified T : ViewModel> viewModel(
    key: String? = null,
    factory: ViewModelProvider.Factory? = null
): T {
    // 1. Hole ViewModelStoreOwner (Activity/Fragment)
    val viewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current)

    // 2. Erstelle Key (Location in Composable Tree)
    val viewModelKey = key ?: T::class.java.name

    // 3. Hole ViewModelProvider
    val provider = ViewModelProvider(
        viewModelStoreOwner.viewModelStore,
        factory ?: ViewModelProvider.NewInstanceFactory()
    )

    // 4. Get or Create ViewModel
    return provider.get(viewModelKey, T::class.java)
}
```

---

## Folie 55: State Management Pattern im ViewModel
### Der komplette Flow

#### 🔄 Unidirectional Data Flow mit ViewModel

```
┌─────────────────────────────────────────────────────────┐
│                    ViewModel                            │
│                                                         │
│  ┌─────────────────────────────────────────────────┐   │
│  │  1. PRIVATE MUTABLE STATE                       │   │
│  │                                                 │   │
│  │  private val _uiState = MutableStateFlow(       │   │
│  │      PokemonListUiState.Loading                 │   │
│  │  )                                              │   │
│  └─────────────────────────────────────────────────┘   │
│                       │                                 │
│                       ↓ expose as                       │
│  ┌─────────────────────────────────────────────────┐   │
│  │  2. PUBLIC IMMUTABLE STATE                      │   │
│  │                                                 │   │
│  │  val uiState: StateFlow<PokemonListUiState> =   │   │
│  │      _uiState.asStateFlow()                     │   │
│  └─────────────────┬───────────────────────────────┘   │
│                    │                                    │
└────────────────────┼────────────────────────────────────┘
                     │
                     ↓ emit
              StateFlow emissions
                     │
                     ↓ collect
┌────────────────────┴────────────────────────────────────┐
│                 Composable (UI)                         │
│                                                         │
│  val uiState by viewModel.uiState.collectAsState()     │
│                                                         │
│  when (val state = uiState) {                          │
│      is Loading -> CircularProgressIndicator()         │
│      is Success -> PokemonList(state.pokemonList)      │
│      is Error -> ErrorMessage(state.message)           │
│  }                                                      │
│                                                         │
│  Button(onClick = { viewModel.retry() })  ← Event      │
└────────────────────┬────────────────────────────────────┘
                     │
                     ↑ action
┌────────────────────┴────────────────────────────────────┐
│                    ViewModel                            │
│                                                         │
│  fun retry() {                                          │
│      _uiState.value = Loading  ← Ändert State          │
│      loadPokemon()                                      │
│  }                                                      │
└─────────────────────────────────────────────────────────┘
```

#### 🎯 Projekt: Kompletter State Flow

```kotlin
// SCHRITT 1: ViewModel erstellen
class PokemonListViewModel : ViewModel() {
    private val apiService = PokeApiService.create()

    // SCHRITT 2: State definieren
    private val _uiState = MutableStateFlow<PokemonListUiState>(
        PokemonListUiState.Loading
    )
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    // SCHRITT 3: Initial laden
    init {
        loadPokemon()
    }

    // SCHRITT 4: Business Logic
    private fun loadPokemon() {
        // State ändern → UI reagiert
        _uiState.value = PokemonListUiState.Loading

        apiService.getPokemonList(150, 0).enqueue { response →
            if (response.isSuccessful) {
                fetchPokemonDetails(response.body()!!.results.map { it.name })
            } else {
                // State ändern → UI reagiert
                _uiState.value = Error("HTTP ${response.code()}")
            }
        }
    }

    private fun fetchPokemonDetails(names: List<String>) {
        val pokemonList = mutableListOf<Pokemon>()
        var loadedCount = 0

        names.forEach { name →
            apiService.getPokemon(name).enqueue { response →
                synchronized(this@PokemonListViewModel) {
                    if (response.isSuccessful) {
                        pokemonList.add(response.body()!!)
                    }

                    loadedCount++

                    if (loadedCount == names.size) {
                        // Alle geladen → State ändern → UI reagiert
                        _uiState.value = Success(
                            pokemonList.sortedBy { it.id }
                        )
                    }
                }
            }
        }
    }

    // SCHRITT 5: Public Actions
    fun retry() {
        loadPokemon()  // State wird intern geändert
    }
}

// SCHRITT 6: UI observiert State
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    // State sammeln
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Pokedex") }) }) { padding →
        Box(modifier = Modifier.padding(padding)) {
            // SCHRITT 7: UI reagiert auf State
            when (val state = uiState) {
                is Loading → CircularProgressIndicator()
                is Success → PokemonList(state.pokemonList, ...)
                is Error → ErrorMessage(
                    message = state.message,
                    onRetry = { viewModel.retry() }  // ← Action zurück!
                )
            }
        }
    }
}
```

#### 📊 State Update Flow

```
User öffnet App
    ↓
Composable wird erstellt
    ↓
viewModel() wird aufgerufen
    ↓
ViewModel wird erstellt (oder existierendes zurückgegeben)
    ↓
ViewModel.init { loadPokemon() }
    ↓
_uiState.value = Loading
    ↓ (StateFlow emission)
uiState.collect in Composable
    ↓
collectAsState() erhält Loading
    ↓
Recomposition getriggert
    ↓
UI zeigt CircularProgressIndicator
    ↓
API-Call läuft...
    ↓
Response erhalten (nach 2 Sekunden)
    ↓
_uiState.value = Success(150 Pokemon)
    ↓ (StateFlow emission)
uiState.collect in Composable
    ↓
collectAsState() erhält Success
    ↓
Recomposition getriggert
    ↓
UI zeigt PokemonList
    ↓
User klickt auf Pokemon
    ↑ (Event)
onPokemonClick(pokemon)
    ↑
Navigation
```

---

## Folie 56: Error Handling im ViewModel
### Robuste Fehlerbehandlung

#### 🎯 Error State Pattern

```kotlin
// Sealed Class für verschiedene Error-Typen
sealed class PokemonListUiState {
    object Loading : PokemonListUiState()

    data class Success(
        val pokemonList: List<Pokemon>
    ) : PokemonListUiState()

    sealed class Error : PokemonListUiState() {
        abstract val message: String
        abstract val canRetry: Boolean

        data class NetworkError(
            override val message: String = "No internet connection"
        ) : Error() {
            override val canRetry = true
        }

        data class ServerError(
            val code: Int,
            override val message: String
        ) : Error() {
            override val canRetry = true
        }

        data class UnknownError(
            override val message: String,
            val throwable: Throwable? = null
        ) : Error() {
            override val canRetry = true
        }
    }
}
```

#### 🔍 Error Handling im ViewModel

```kotlin
class PokemonListViewModel : ViewModel() {

    private fun loadPokemon() {
        _uiState.value = PokemonListUiState.Loading

        apiService.getPokemonList(150, 0)
            .enqueue(object : Callback<PokemonListResponse> {
                override fun onResponse(call: Call<...>, response: Response<...>) {
                    when {
                        // Success
                        response.isSuccessful && response.body() != null -> {
                            val names = response.body()!!.results.map { it.name }
                            fetchPokemonDetails(names)
                        }

                        // HTTP Errors
                        response.code() in 500..599 -> {
                            _uiState.value = Error.ServerError(
                                code = response.code(),
                                message = "Server error (${response.code()})"
                            )
                        }

                        response.code() == 404 -> {
                            _uiState.value = Error.UnknownError(
                                message = "Pokemon not found"
                            )
                        }

                        else -> {
                            _uiState.value = Error.UnknownError(
                                message = "HTTP ${response.code()}"
                            )
                        }
                    }
                }

                override fun onFailure(call: Call<...>, t: Throwable) {
                    // Network Errors
                    val error = when (t) {
                        is IOException -> Error.NetworkError()
                        is SocketTimeoutException -> Error.NetworkError(
                            message = "Request timeout"
                        )
                        else -> Error.UnknownError(
                            message = t.message ?: "Unknown error",
                            throwable = t
                        )
                    }

                    _uiState.value = error
                    Log.e(TAG, "Error loading pokemon", t)
                }
            })
    }

    fun retry() {
        loadPokemon()
    }
}
```

#### 🎨 UI Error Handling

```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is Loading -> CircularProgressIndicator()

        is Success -> PokemonList(state.pokemonList)

        is Error.NetworkError -> {
            ErrorMessage(
                icon = Icons.Default.SignalWifiOff,
                title = "No Internet",
                message = state.message,
                onRetry = if (state.canRetry) {
                    { viewModel.retry() }
                } else null
            )
        }

        is Error.ServerError -> {
            ErrorMessage(
                icon = Icons.Default.ErrorOutline,
                title = "Server Error",
                message = "Error ${state.code}: ${state.message}",
                onRetry = { viewModel.retry() }
            )
        }

        is Error.UnknownError -> {
            ErrorMessage(
                icon = Icons.Default.Error,
                title = "Error",
                message = state.message,
                onRetry = { viewModel.retry() }
            )
        }
    }
}
```

#### 📊 Logging

```kotlin
class PokemonListViewModel : ViewModel() {
    companion object {
        private const val TAG = "PokemonListViewModel"
    }

    private fun loadPokemon() {
        Log.d(TAG, "Loading pokemon...")
        _uiState.value = Loading

        apiService.getPokemonList(150, 0).enqueue { response →
            if (response.isSuccessful) {
                Log.d(TAG, "Success: ${response.body()?.results?.size} pokemon")
            } else {
                Log.e(TAG, "Error: HTTP ${response.code()}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "ViewModel cleared")
    }
}
```

---

## Folie 57: Testing ViewModels
### Unit Tests schreiben

#### 🧪 Warum ViewModels testbar sind

```kotlin
// ViewModel ist POJO (Plain Old Java Object)
// Keine Android Dependencies nötig!

class PokemonListViewModel(
    private val apiService: PokeApiService  // ← Kann gemockt werden!
) : ViewModel() {
    // Keine Context, keine Activity, keine View!
    // → Einfach testbar! ✅
}
```

#### 🎯 Test Setup

```kotlin
// app/build.gradle.kts
dependencies {
    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("app.cash.turbine:turbine:1.0.0")  // StateFlow testing
    testImplementation("io.mockk:mockk:1.13.8")  // Mocking
}
```

#### 🧪 Einfacher Test

```kotlin
import kotlinx.coroutines.test.*
import org.junit.Test
import org.junit.Assert.*

class PokemonListViewModelTest {

    @Test
    fun `initial state should be Loading`() {
        // Arrange
        val fakeApiService = FakePokeApiService()
        val viewModel = PokemonListViewModel(fakeApiService)

        // Assert
        assertEquals(
            PokemonListUiState.Loading,
            viewModel.uiState.value
        )
    }

    @Test
    fun `loadPokemon should emit success state`() = runTest {
        // Arrange
        val fakePokemon = listOf(
            Pokemon(id = 1, name = "bulbasaur", ...),
            Pokemon(id = 2, name = "ivysaur", ...)
        )
        val fakeApiService = FakePokeApiService(pokemonList = fakePokemon)
        val viewModel = PokemonListViewModel(fakeApiService)

        // Act
        advanceUntilIdle()  // Warte auf Coroutines

        // Assert
        val state = viewModel.uiState.value
        assertTrue(state is PokemonListUiState.Success)
        assertEquals(2, (state as Success).pokemonList.size)
    }

    @Test
    fun `retry should reload pokemon`() = runTest {
        // Arrange
        val fakeApiService = FakePokeApiService()
        val viewModel = PokemonListViewModel(fakeApiService)

        advanceUntilIdle()

        // Act
        viewModel.retry()

        // Assert
        assertEquals(
            PokemonListUiState.Loading,
            viewModel.uiState.value
        )
    }
}
```

#### 🎭 Fake API Service

```kotlin
class FakePokeApiService(
    private val pokemonList: List<Pokemon> = emptyList(),
    private val shouldFail: Boolean = false
) : PokeApiService {

    override suspend fun getPokemonListSuspend(
        limit: Int,
        offset: Int
    ): PokemonListResponse {
        if (shouldFail) {
            throw IOException("Network error")
        }
        return PokemonListResponse(
            results = pokemonList.map {
                PokemonListItem(name = it.name, url = "")
            }
        )
    }

    override suspend fun getPokemonSuspend(id: String): Pokemon {
        if (shouldFail) {
            throw IOException("Network error")
        }
        return pokemonList.first { it.name == id }
    }
}
```

#### 🌊 StateFlow Testing mit Turbine

```kotlin
import app.cash.turbine.test

@Test
fun `loadPokemon should emit Loading then Success`() = runTest {
    val viewModel = PokemonListViewModel(FakePokeApiService())

    viewModel.uiState.test {
        // 1. Initial emission
        assertEquals(Loading, awaitItem())

        // Trigger load
        viewModel.loadPokemon()

        // 2. Loading emission
        assertEquals(Loading, awaitItem())

        // 3. Success emission
        val successState = awaitItem()
        assertTrue(successState is Success)

        cancelAndIgnoreRemainingEvents()
    }
}
```

#### 🎯 Error Testing

```kotlin
@Test
fun `loadPokemon with network error should emit error state`() = runTest {
    // Arrange
    val fakeApiService = FakePokeApiService(shouldFail = true)
    val viewModel = PokemonListViewModel(fakeApiService)

    // Act
    advanceUntilIdle()

    // Assert
    val state = viewModel.uiState.value
    assertTrue(state is PokemonListUiState.Error)
    assertTrue((state as Error).message.contains("Network error"))
}
```

---

## Folie 58: Dependency Injection (DI)
### Dependencies von außen übergeben

#### 🎯 Problem: Hardcoded Dependencies

```kotlin
// ❌ Problem: Hardcoded
class PokemonListViewModel : ViewModel() {
    private val apiService = PokeApiService.create()  // ← Hardcoded!

    // Probleme:
    // - Kann nicht gemockt werden für Tests
    // - Kann nicht ausgetauscht werden
    // - Schwer zu testen
}
```

#### ✅ Lösung: Constructor Injection

```kotlin
// ✅ Dependencies von außen übergeben
class PokemonListViewModel(
    private val apiService: PokeApiService  // ← Injected!
) : ViewModel() {

    fun loadPokemon() {
        apiService.getPokemonList(...)
    }
}

// Production:
val viewModel = PokemonListViewModel(
    apiService = PokeApiService.create()
)

// Testing:
val viewModel = PokemonListViewModel(
    apiService = FakePokeApiService()
)
```

#### 🏭 ViewModel Factory

```kotlin
// Factory für ViewModel mit Parameters
class PokemonListViewModelFactory(
    private val apiService: PokeApiService
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PokemonListViewModel::class.java)) {
            return PokemonListViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// Verwendung in Compose:
@Composable
fun PokemonListScreen() {
    val apiService = remember { PokeApiService.create() }
    val factory = remember { PokemonListViewModelFactory(apiService) }

    val viewModel: PokemonListViewModel = viewModel(factory = factory)

    // ...
}
```

#### 💉 Hilt (Dependency Injection Framework)

```kotlin
// 1. ViewModel mit @HiltViewModel
@HiltViewModel
class PokemonListViewModel @Inject constructor(
    private val apiService: PokeApiService  // ← Auto-injected!
) : ViewModel() {
    // ...
}

// 2. Module für Dependencies
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePokeApiService(): PokeApiService {
        return PokeApiService.create()
    }
}

// 3. Activity mit Hilt
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PokedexApp()  // ViewModels werden automatisch injected!
        }
    }
}

// 4. Verwendung in Compose (automatisch!)
@Composable
fun PokemonListScreen(
    viewModel: PokemonListViewModel = hiltViewModel()  // ← Magic!
) {
    // ViewModel und alle Dependencies werden automatisch erstellt!
}

// Vorteile:
// ✅ Kein manuelles Factory-Erstellen
// ✅ Automatisches Lifecycle Management
// ✅ Singleton Support
// ✅ Test-friendly (kann Module austauschen)
```

---

## Folie 59: SavedStateHandle
### Process Death überleben

#### 🎯 Was ist Process Death?

> **Process Death** = Android killt den App-Process im Hintergrund (z.B. bei wenig Memory), bewahrt aber UI State.

#### 💀 Problem: ViewModel überlebt NICHT Process Death

```
User öffnet App:
┌────────────────────────────────┐
│ Process erstellt               │
│ ViewModel erstellt             │
│ Data geladen: 150 Pokemon      │
└────────────────────────────────┘

User wechselt zu anderer App:
┌────────────────────────────────┐
│ App im Hintergrund             │
│ ViewModel noch da              │
│ Data noch da: 150 Pokemon ✅   │
└────────────────────────────────┘

Android braucht Memory:
┌────────────────────────────────┐
│ Process KILLED! 💀             │
│ ViewModel weg                  │
│ Data weg: 150 Pokemon verloren!│
└────────────────────────────────┘

User wechselt zurück zur App:
┌────────────────────────────────┐
│ Process NEU erstellt           │
│ ViewModel NEU erstellt         │
│ Data weg! Muss neu laden! 😱   │
└────────────────────────────────┘
```

#### ✅ Lösung: SavedStateHandle

```kotlin
class PokemonListViewModel(
    private val savedStateHandle: SavedStateHandle  // ← Injected!
) : ViewModel() {

    // State mit SavedStateHandle
    private val _pokemonList = savedStateHandle.getStateFlow(
        key = "pokemon_list",
        initialValue = emptyList<Pokemon>()
    )
    val pokemonList: StateFlow<List<Pokemon>> = _pokemonList

    fun loadPokemon() {
        apiService.getPokemonList(150, 0).enqueue { response →
            val list = response.results

            // Speichern in SavedStateHandle (überlebt Process Death!)
            savedStateHandle["pokemon_list"] = list

            _pokemonList.value = list
        }
    }
}

// Nach Process Death:
// savedStateHandle["pokemon_list"] wird restauriert ✅
```

#### 📦 SavedStateHandle API

```kotlin
class MyViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // 1. Get/Set wie Map
    fun saveData() {
        savedStateHandle["key"] = "value"
    }

    fun getData(): String? {
        return savedStateHandle.get<String>("key")
    }

    // 2. StateFlow (reactive)
    val myState: StateFlow<String> = savedStateHandle.getStateFlow(
        key = "my_state",
        initialValue = "default"
    )

    // 3. LiveData (legacy)
    val myLiveData: LiveData<String> = savedStateHandle.getLiveData(
        key = "my_livedata",
        initialValue = "default"
    )

    // 4. Keys
    val keys: Set<String> = savedStateHandle.keys()

    // 5. Remove
    savedStateHandle.remove<String>("key")
}
```

#### ⚠️ Einschränkungen

```kotlin
// ✅ Funktioniert: Primitive Types
savedStateHandle["int"] = 42
savedStateHandle["string"] = "hello"
savedStateHandle["boolean"] = true

// ✅ Funktioniert: Parcelable
@Parcelize
data class Pokemon(...) : Parcelable

savedStateHandle["pokemon"] = pokemon

// ❌ Funktioniert NICHT: Non-Parcelable
data class Pokemon(...)  // Kein Parcelable!

savedStateHandle["pokemon"] = pokemon  // Error!

// ❌ Funktioniert NICHT: Große Datenmengen
savedStateHandle["list"] = List(1000) { Pokemon(...) }  // Bundle zu groß!
```

#### 🎯 Best Practice: Nur IDs speichern

```kotlin
class PokemonDetailViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // ❌ SCHLECHT: Ganzes Pokemon-Objekt
    private val _pokemon = savedStateHandle.getStateFlow<Pokemon?>(
        key = "pokemon",
        initialValue = null
    )

    // ✅ GUT: Nur ID speichern
    private val pokemonId: Int = savedStateHandle["pokemon_id"] ?: 0

    private val _pokemon = MutableStateFlow<Pokemon?>(null)
    val pokemon: StateFlow<Pokemon?> = _pokemon

    init {
        loadPokemon(pokemonId)
    }

    private fun loadPokemon(id: Int) {
        apiService.getPokemon(id.toString()).enqueue { response →
            _pokemon.value = response.body()
        }
    }
}
```

---

## Folie 60: ViewModel Best Practices
### Dos and Don'ts

#### ✅ DO - Best Practices

**1. Private mutable, public immutable**
```kotlin
// ✅ GUT
class MyViewModel : ViewModel() {
    private val _state = MutableStateFlow(...)
    val state: StateFlow = _state.asStateFlow()
}

// ❌ SCHLECHT
class MyViewModel : ViewModel() {
    val state = MutableStateFlow(...)  // Public mutable!
}
```

**2. Keine Android Framework Dependencies**
```kotlin
// ✅ GUT: Keine Context, keine View
class MyViewModel(
    private val apiService: ApiService
) : ViewModel() {
    // Pure business logic
}

// ❌ SCHLECHT: Context gespeichert
class MyViewModel(
    private val context: Context  // Memory Leak!
) : ViewModel()
```

**3. Cleanup in onCleared()**
```kotlin
// ✅ GUT
class MyViewModel : ViewModel() {
    private val disposables = CompositeDisposable()

    override fun onCleared() {
        disposables.clear()  // Cleanup!
        super.onCleared()
    }
}
```

**4. Use viewModelScope**
```kotlin
// ✅ GUT
fun loadData() {
    viewModelScope.launch {
        // Auto-canceled!
    }
}

// ❌ SCHLECHT
fun loadData() {
    GlobalScope.launch {
        // Läuft ewig!
    }
}
```

**5. Single Responsibility**
```kotlin
// ✅ GUT: Ein ViewModel pro Screen
class PokemonListViewModel : ViewModel()
class PokemonDetailViewModel : ViewModel()

// ❌ SCHLECHT: God ViewModel
class AppViewModel : ViewModel() {
    // Alles in einem!
}
```

#### ❌ DON'T - Anti-Patterns

**1. View Referenzen**
```kotlin
// ❌ SCHLECHT: View Reference
class MyViewModel : ViewModel() {
    var textView: TextView? = null  // Memory Leak!

    fun updateText() {
        textView?.text = "Hello"
    }
}

// ✅ GUT: State stattdessen
class MyViewModel : ViewModel() {
    private val _text = MutableStateFlow("Hello")
    val text: StateFlow<String> = _text
}
```

**2. UI Logic im ViewModel**
```kotlin
// ❌ SCHLECHT
class MyViewModel : ViewModel() {
    fun getFormattedDate(): String {
        return SimpleDateFormat("dd.MM.yyyy").format(Date())
    }
}

// ✅ GUT: UI Logic in Composable
@Composable
fun MyScreen(viewModel: MyViewModel) {
    val date = remember {
        SimpleDateFormat("dd.MM.yyyy").format(Date())
    }
}
```

**3. Zu viel State**
```kotlin
// ❌ SCHLECHT: Zu viele separate States
class MyViewModel : ViewModel() {
    val isLoading = MutableStateFlow(false)
    val hasError = MutableStateFlow(false)
    val errorMessage = MutableStateFlow("")
    val data = MutableStateFlow<List<Any>>(emptyList())
}

// ✅ GUT: Sealed Class
sealed class UiState {
    object Loading : UiState()
    data class Success(val data: List<Any>) : UiState()
    data class Error(val message: String) : UiState()
}

class MyViewModel : ViewModel() {
    val uiState = MutableStateFlow<UiState>(Loading)
}
```

**4. Lange lebende Operations ohne Cancellation**
```kotlin
// ❌ SCHLECHT
fun startPolling() {
    GlobalScope.launch {
        while (true) {
            delay(1000)
            fetchData()
        }
        // Läuft ewig, auch nach onCleared()!
    }
}

// ✅ GUT
fun startPolling() {
    viewModelScope.launch {
        while (isActive) {  // Prüft Cancellation
            delay(1000)
            fetchData()
        }
        // Wird automatisch gestoppt bei onCleared()
    }
}
```

---

## Folie 61: ViewModel Patterns
### Erweiterte Patterns

#### 🎯 Pattern 1: Repository Pattern

```kotlin
// Repository: Abstrahiert Datenquellen
interface PokemonRepository {
    suspend fun getPokemonList(): List<Pokemon>
    suspend fun getPokemon(id: Int): Pokemon
}

class PokemonRepositoryImpl(
    private val apiService: PokeApiService,
    private val database: PokemonDatabase
) : PokemonRepository {

    override suspend fun getPokemonList(): List<Pokemon> {
        // Versuche aus Cache
        val cached = database.getAllPokemon()
        if (cached.isNotEmpty()) {
            return cached
        }

        // Sonst aus API
        val response = apiService.getPokemonListSuspend(150, 0)
        val pokemon = response.results.map {
            apiService.getPokemonSuspend(it.name)
        }

        // Cache in Database
        database.insertAll(pokemon)

        return pokemon
    }

    override suspend fun getPokemon(id: Int): Pokemon {
        // Cache-first
        return database.getPokemon(id) ?: apiService.getPokemonSuspend(id.toString())
    }
}

// ViewModel nutzt Repository
class PokemonListViewModel(
    private val repository: PokemonRepository  // ← Injected!
) : ViewModel() {

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = Loading

            try {
                val pokemon = repository.getPokemonList()  // ← Repository!
                _uiState.value = Success(pokemon)
            } catch (e: Exception) {
                _uiState.value = Error(e.message ?: "Error")
            }
        }
    }
}

// Vorteile:
// ✅ Trennung von Concerns (API, Database, ViewModel)
// ✅ Einfach zu mocken für Tests
// ✅ Cache-Logic zentral
```

#### 🎯 Pattern 2: Use Case / Interactor

```kotlin
// Use Case: Eine spezifische Business-Operation
class GetPokemonListUseCase(
    private val repository: PokemonRepository
) {
    suspend operator fun invoke(): Result<List<Pokemon>> {
        return try {
            val pokemon = repository.getPokemonList()
            Result.success(pokemon.sortedBy { it.id })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class SearchPokemonUseCase(
    private val repository: PokemonRepository
) {
    suspend operator fun invoke(query: String): List<Pokemon> {
        val allPokemon = repository.getPokemonList()
        return allPokemon.filter {
            it.name.contains(query, ignoreCase = true)
        }
    }
}

// ViewModel nutzt Use Cases
class PokemonListViewModel(
    private val getPokemonListUseCase: GetPokemonListUseCase,
    private val searchPokemonUseCase: SearchPokemonUseCase
) : ViewModel() {

    fun loadPokemon() {
        viewModelScope.launch {
            val result = getPokemonListUseCase()  // ← Use Case!

            _uiState.value = result.fold(
                onSuccess = { Success(it) },
                onFailure = { Error(it.message ?: "Error") }
            )
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            val results = searchPokemonUseCase(query)
            _searchResults.value = results
        }
    }
}
```

#### 🎯 Pattern 3: Shared ViewModel

```kotlin
// ViewModel auf Navigation-Level für mehrere Screens
@Composable
fun PokedexNavigation() {
    val navController = rememberNavController()

    // Shared ViewModel
    val sharedViewModel: SharedPokemonViewModel = viewModel()

    NavHost(navController, startDestination = "list") {
        composable("list") {
            PokemonListScreen(
                sharedViewModel = sharedViewModel,
                onPokemonClick = { pokemon ->
                    sharedViewModel.selectPokemon(pokemon)
                    navController.navigate("detail")
                }
            )
        }

        composable("detail") {
            PokemonDetailScreen(
                sharedViewModel = sharedViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

// Shared ViewModel
class SharedPokemonViewModel : ViewModel() {
    private val _selectedPokemon = MutableStateFlow<Pokemon?>(null)
    val selectedPokemon: StateFlow<Pokemon?> = _selectedPokemon

    fun selectPokemon(pokemon: Pokemon) {
        _selectedPokemon.value = pokemon
    }
}

// Beide Screens sehen den gleichen State!
```

---

## Folie 62: Projekt-Refactoring mit Coroutines
### Von Callbacks zu suspend functions

#### 🔄 Vorher: Callbacks (Aktuell im Projekt)

```kotlin
class PokemonListViewModel : ViewModel() {
    private fun loadPokemon() {
        _uiState.value = Loading

        // Callback 1: Liste laden
        apiService.getPokemonList(150, 0).enqueue { response ->
            if (response.isSuccessful) {
                val names = response.body()!!.results.map { it.name }

                // Callback 2..151: Details laden
                names.forEach { name ->
                    apiService.getPokemon(name).enqueue { pokemonResponse ->
                        synchronized(this@PokemonListViewModel) {
                            // Thread-safety nötig!
                            pokemonList.add(pokemonResponse.body()!!)
                            loadedCount++

                            if (loadedCount == names.size) {
                                _uiState.value = Success(pokemonList.sortedBy { it.id })
                            }
                        }
                    }
                }
            }
        }
    }
}

// Probleme:
// ❌ Callback-Hell
// ❌ synchronized nötig
// ❌ Komplexer Error Handling
// ❌ Kein automatisches Canceling
```

#### ✅ Nachher: Coroutines (Refactored)

```kotlin
// 1. API Service mit suspend functions
interface PokeApiService {
    @GET("pokemon")
    suspend fun getPokemonListSuspend(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): PokemonListResponse

    @GET("pokemon/{id}")
    suspend fun getPokemonSuspend(
        @Path("id") id: String
    ): Pokemon
}

// 2. ViewModel mit Coroutines
class PokemonListViewModel(
    private val apiService: PokeApiService = PokeApiService.create()
) : ViewModel() {

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = Loading

            try {
                // 1. Liste laden (suspend!)
                val response = apiService.getPokemonListSuspend(150, 0)
                val names = response.results.map { it.name }

                // 2. Details parallel laden mit async
                val pokemonList = names.map { name ->
                    async {
                        apiService.getPokemonSuspend(name)
                    }
                }.awaitAll()  // Warte auf alle

                // 3. State updaten
                _uiState.value = Success(pokemonList.sortedBy { it.id })

            } catch (e: Exception) {
                _uiState.value = Error(e.message ?: "Unknown error")
            }
        }
    }
}

// Vorteile:
// ✅ Kein Callback-Hell
// ✅ Kein synchronized nötig (structured concurrency)
// ✅ Einfacher Error Handling (try-catch)
// ✅ Automatisches Canceling (viewModelScope)
// ✅ Sequenzieller Code (lesbar!)
```

#### 📊 Vergleich: Lines of Code

```kotlin
// Callbacks Version: ~80 Zeilen
// - loadPokemon(): ~20 Zeilen
// - fetchPokemonDetails(): ~50 Zeilen
// - synchronized blocks
// - Callbacks in Callbacks

// Coroutines Version: ~30 Zeilen
// - loadPokemon(): ~15 Zeilen
// - async/awaitAll: ~10 Zeilen
// - try-catch: ~5 Zeilen
// Kein synchronized!

// 62% weniger Code! 🎉
```

---

## Folie 63: Debugging ViewModels
### Tools und Techniken

#### 🔍 Logging

```kotlin
class PokemonListViewModel : ViewModel() {
    companion object {
        private const val TAG = "PokemonListVM"
    }

    init {
        Log.d(TAG, "ViewModel created at ${System.currentTimeMillis()}")
        loadPokemon()
    }

    private fun loadPokemon() {
        Log.d(TAG, "Loading pokemon...")
        _uiState.value = Loading

        viewModelScope.launch {
            try {
                Log.d(TAG, "API call started")
                val response = apiService.getPokemonListSuspend(150, 0)
                Log.d(TAG, "API call success: ${response.results.size} pokemon")

                _uiState.value = Success(response.results)

            } catch (e: Exception) {
                Log.e(TAG, "API call failed", e)
                _uiState.value = Error(e.message ?: "Error")
            }
        }
    }

    override fun onCleared() {
        Log.d(TAG, "ViewModel cleared at ${System.currentTimeMillis()}")
        super.onCleared()
    }
}

// Logcat Output:
// D/PokemonListVM: ViewModel created at 1234567890
// D/PokemonListVM: Loading pokemon...
// D/PokemonListVM: API call started
// D/PokemonListVM: API call success: 150 pokemon
// [User navigiert zurück]
// D/PokemonListVM: ViewModel cleared at 1234567899
```

#### 🐛 Breakpoints

```kotlin
class PokemonListViewModel : ViewModel() {
    private fun loadPokemon() {
        _uiState.value = Loading  // ← Breakpoint hier

        viewModelScope.launch {
            val response = apiService.getPokemonListSuspend(150, 0)
            _uiState.value = Success(response.results)  // ← Breakpoint hier
        }
    }
}

// Im Debugger:
// - Inspect _uiState.value → Siehe aktuellen State
// - Inspect response → Siehe API Response
// - Call Stack → Wie sind wir hierher gekommen?
// - Evaluate Expression → Teste Code live
```

#### 📊 State Flow Tracking

```kotlin
class PokemonListViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        // Track alle State-Änderungen
        viewModelScope.launch {
            uiState.collect { state ->
                Log.d(TAG, "State changed to: $state")
                Log.d(TAG, "  at ${System.currentTimeMillis()}")
            }
        }

        loadPokemon()
    }
}

// Output:
// State changed to: Loading
//   at 1234567890
// State changed to: Success(150 pokemon)
//   at 1234567891
```

#### 🧪 Testing im Debugger

```kotlin
// Test ausführen mit Breakpoint
@Test
fun `loadPokemon should emit success`() = runTest {
    val viewModel = PokemonListViewModel(FakeApiService())

    viewModel.loadPokemon()  // ← Breakpoint hier

    advanceUntilIdle()

    val state = viewModel.uiState.value  // ← Breakpoint hier
    assertTrue(state is Success)
}
```

---

## Folie 64: Production-Ready ViewModel
### Komplettes Beispiel

```kotlin
// Production-ready ViewModel mit allen Best Practices
@HiltViewModel
class PokemonListViewModel @Inject constructor(
    private val repository: PokemonRepository,
    private val analytics: AnalyticsService,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val TAG = "PokemonListViewModel"
        private const val KEY_SEARCH_QUERY = "search_query"
    }

    // State
    private val _uiState = MutableStateFlow<PokemonListUiState>(Loading)
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    // Search State
    private val _searchQuery = savedStateHandle.getStateFlow(KEY_SEARCH_QUERY, "")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchResults = MutableStateFlow<List<Pokemon>>(emptyList())
    val searchResults: StateFlow<List<Pokemon>> = _searchResults

    // Init
    init {
        Log.d(TAG, "ViewModel created")
        analytics.logEvent("pokemon_list_opened")
        loadPokemon()
        observeSearch()
    }

    // Load Pokemon
    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = Loading
            Log.d(TAG, "Loading pokemon...")

            try {
                val pokemon = repository.getPokemonList()
                _uiState.value = Success(pokemon)
                analytics.logEvent("pokemon_loaded", mapOf("count" to pokemon.size))
                Log.d(TAG, "Pokemon loaded: ${pokemon.size}")

            } catch (e: Exception) {
                Log.e(TAG, "Error loading pokemon", e)
                _uiState.value = Error(e.message ?: "Unknown error")
                analytics.logEvent("pokemon_load_error", mapOf("error" to e.message))
            }
        }
    }

    // Search
    fun search(query: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = query

        if (query.isEmpty()) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            delay(300)  // Debounce

            val state = _uiState.value
            if (state is Success) {
                _searchResults.value = state.pokemonList.filter {
                    it.name.contains(query, ignoreCase = true)
                }

                analytics.logEvent("pokemon_searched", mapOf(
                    "query" to query,
                    "results" to _searchResults.value.size
                ))
            }
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            searchQuery.collect { query ->
                search(query)
            }
        }
    }

    // Actions
    fun retry() {
        Log.d(TAG, "Retry requested")
        analytics.logEvent("pokemon_retry")
        loadPokemon()
    }

    fun selectPokemon(pokemon: Pokemon) {
        analytics.logEvent("pokemon_selected", mapOf("id" to pokemon.id))
    }

    // Cleanup
    override fun onCleared() {
        Log.d(TAG, "ViewModel cleared")
        analytics.logEvent("pokemon_list_closed")
        super.onCleared()
    }
}
```

---

## Folie 65: Teil 4 Zusammenfassung
### Was haben wir gelernt?

#### ✅ Kernkonzepte

**🏗️ VIEWMODEL BASICS**
- Überlebt Configuration Changes (Rotation)
- Trennt UI und Business Logic
- Zentrale State-Verwaltung
- Lifecycle-aware (onCleared)

**⏰ LIFECYCLE**
- Lebt länger als Activity bei Config Changes
- Stirbt erst bei finalem Activity Destroy
- isChangingConfigurations bestimmt das Verhalten

**🔄 VIEWMODELSCOPE**
- CoroutineScope für Coroutines
- Automatisches Canceling bei onCleared()
- Besser als Callbacks (structured concurrency)

**📦 STATE MANAGEMENT**
- Private mutable, public immutable Pattern
- StateFlow für reactive UI
- Sealed Classes für UI State

**💉 DEPENDENCY INJECTION**
- Constructor Injection für Testbarkeit
- ViewModelFactory oder Hilt
- Repository Pattern

**💾 SAVEDSTATEHANDLE**
- Überlebt Process Death
- Nur für kleine Daten (IDs, etc.)
- Parcelable Required

**🧪 TESTING**
- Einfach testbar (kein Android Framework)
- Fake/Mock Dependencies
- runTest für Coroutines

#### 📊 Entscheidungsbaum Recap

```
Brauche ich ViewModel?
│
├─ Nur UI State (Scroll, Focus) → remember
│
├─ UI State + Config Changes → rememberSaveable
│
└─ Business Logic / API Daten → ViewModel ✅
   │
   ├─ Einfache App → ViewModel ohne DI
   │
   ├─ Mittlere App → ViewModel + Repository
   │
   └─ Große App → ViewModel + Repository + Use Cases + Hilt
```

#### 🎯 Projekt-Anwendung

**Im Pokedex-Projekt:**
- ✅ PokemonListViewModel überlebt Rotation
- ✅ Business Logic (API-Calls) im ViewModel
- ✅ StateFlow für reactive UI
- ✅ Sealed Class für UI State
- ✅ Thread-Safety mit synchronized
- ⚠️ Könnte verbessert werden:
  - Coroutines statt Callbacks
  - Repository Pattern
  - Dependency Injection (Hilt)
  - Testing

#### 🚀 Next Steps

**Für Production:**
1. Refactor zu Coroutines (suspend functions)
2. Implementiere Repository Pattern
3. Füge Hilt für DI hinzu
4. Schreibe Unit Tests
5. Implementiere Caching (Room Database)
6. Füge Analytics hinzu
7. Error Tracking (Crashlytics)

---

## Folie 66: Live-Demo & Q&A
### ViewModel in Aktion

#### 🎬 Demo-Checkpoints

**1. ViewModel Lifecycle (2 Min)**
```kotlin
// In PokemonListViewModel.kt Logging hinzufügen:
init {
    Log.d(TAG, "ViewModel created: ${System.currentTimeMillis()}")
    loadPokemon()
}

override fun onCleared() {
    Log.d(TAG, "ViewModel cleared: ${System.currentTimeMillis()}")
    super.onCleared()
}

// Demo:
// 1. App starten → "ViewModel created"
// 2. Gerät rotieren → KEIN "ViewModel cleared"!
// 3. Back Button → "ViewModel cleared"
```

**2. Configuration Changes überleben (2 Min)**
```
1. App starten
2. Warte bis Liste geladen (150 Pokemon)
3. Scrolle nach unten (zu Pokemon #100)
4. Rotiere Gerät
5. Liste bleibt! Scroll-Position zurück oben (remember geht verloren)
6. Aber: Pokemon-Daten sind da! (ViewModel überlebt)
7. Kein erneuter API-Call! (Logcat prüfen)
```

**3. State Flow beobachten (1 Min)**
```kotlin
// Breakpoint bei State-Änderung:
_uiState.value = Success(pokemonList)  // ← Hier

// Debugger zeigt:
// - pokemonList.size = 150
// - pokemonList[0].name = "bulbasaur"
// - Thread = "DefaultDispatcher-worker-1"

// In Composable:
val uiState by viewModel.uiState.collectAsState()  // ← Hier

// Debugger zeigt:
// - uiState = Success(150 pokemon)
// - Thread = "main"
```

**4. Testing Demo (1 Min)**
```kotlin
// Test ausführen in Android Studio
@Test
fun `loadPokemon should emit success state`() = runTest {
    val viewModel = PokemonListViewModel(FakeApiService())

    advanceUntilIdle()

    val state = viewModel.uiState.value
    assertTrue(state is Success)
    assertEquals(150, (state as Success).pokemonList.size)
}

// → Grün! ✅
```

#### ❓ Q&A Topics

**Typische Fragen:**

1. **"Wann brauche ich ein ViewModel?"**
   - Wenn Daten Configuration Changes überleben sollen
   - Wenn Business Logic von UI getrennt werden soll
   - Bei API-Calls, Database-Operations

2. **"Kann ich mehrere ViewModels haben?"**
   - Ja! Ein ViewModel pro Screen ist Best Practice
   - Shared ViewModel für verwandte Screens möglich

3. **"Was ist besser: Callbacks oder Coroutines?"**
   - Coroutines! Weniger Code, einfacher, thread-safe
   - Projekt verwendet Callbacks (legacy)
   - Sollte zu Coroutines refactored werden

4. **"Wie teste ich ViewModels?"**
   - Unit Tests mit Fake/Mock Dependencies
   - runTest für Coroutines
   - Turbine für StateFlow Testing

5. **"Brauche ich Hilt?"**
   - Nicht zwingend, aber empfohlen für größere Apps
   - Vereinfacht DI enorm
   - Macht Code testbarer

6. **"Was ist der Unterschied zu AAC ViewModel und MVVM?"**
   - AAC ViewModel = Android Architecture Component (die Klasse)
   - MVVM = Architektur-Pattern (Model-View-ViewModel)
   - AAC ViewModel hilft MVVM zu implementieren

---

## 🎓 Dozenten-Notizen für Teil 4

### ⏱️ Timing (20 Minuten)

- Folien 49-50: **3 Min** (Warum ViewModel, Lifecycle)
- Folien 51-53: **3 Min** (Grundstruktur, Konzept, viewModelScope)
- Folien 54-55: **2 Min** (Instanziierung, State Management Pattern)
- Folien 56-58: **3 Min** (Error Handling, Testing, DI)
- Folien 59-61: **3 Min** (SavedStateHandle, Best Practices, Patterns)
- Folien 62-64: **3 Min** (Refactoring, Debugging, Production)
- Folien 65-66: **3 Min** (Zusammenfassung, Demo)

### 💡 Präsentations-Tipps

**Folie 49-50 (Warum & Lifecycle):**
- Sehr wichtig! Problem ohne ViewModel dramatisch darstellen
- Live-Demo: App ohne ViewModel → Rotation → Daten weg
- Dann: Mit ViewModel → Rotation → Daten da!

**Folie 52 (ViewModel ohne Libraries):**
- Zeigt dass Konzept simpel ist
- Aber: Library macht es VIEL einfacher
- Nicht zu lange hier verweilen

**Folie 53 (Coroutines):**
- Code-Vergleich wichtig: 80 Zeilen → 30 Zeilen
- Betone: "Das ist der moderne Weg!"

**Folie 57 (Testing):**
- Kurz Test ausführen in IDE
- Grünes Häkchen zeigen ✅

**Folie 62 (Refactoring):**
- Sehr praktisch! Zeigt wie man real code verbessert
- Könnte als Übungsaufgabe gegeben werden

### 🎤 Interaktive Elemente

**Demo nach Folie 50:**
> "Lasst uns live testen ob ViewModel wirklich überlebt..."
> 1. App starten mit Logging
> 2. Logcat zeigen: "ViewModel created"
> 3. Rotieren
> 4. Logcat: KEIN "ViewModel cleared"!
> 5. Back → "ViewModel cleared"

**Quiz nach Folie 55:**
> "Frage: Was überlebt Configuration Changes?"
> A) remember ❌
> B) rememberSaveable ✅
> C) ViewModel ✅
> D) LaunchedEffect ❌

**Hands-On nach Folie 57:**
> "Aufgabe: Schreibt einen Test der prüft ob initial state Loading ist!"

### ⚠️ Häufige Fragen

**F: "Ist ViewModel nicht overkill für kleine Apps?"**
A: Für sehr kleine Apps mit 1-2 Screens: Ja, vielleicht. Aber: Habit aufbauen! Auch kleine Apps wachsen.

**F: "Kann ich Context in ViewModel speichern?"**
A: NEIN! Memory Leak! Use ApplicationContext wenn unbedingt nötig, oder besser: Dependency Injection.

**F: "Warum nicht einfach Singleton für State?"**
A: Singleton lebt ewig (Memory Leak). ViewModel hat Lifecycle (onCleared).

**F: "Was ist mit Process Death?"**
A: ViewModel stirbt auch. Lösung: SavedStateHandle für kleine Daten, oder: Acceptieren und neu laden (meist OK).

### 🎬 DEMO-CHECKPOINT (nach Teil 4)

**Live-Demo (5 Minuten):**

1. **Lifecycle Demo** (2 Min):
   - Logging in ViewModel
   - App starten, rotieren, zurück
   - Logcat zeigen

2. **State Flow** (1 Min):
   - Breakpoint bei State-Änderung
   - Debugger zeigt pokemonList
   - Step through

3. **Test ausführen** (1 Min):
   - Einfacher Test
   - Run → Grün ✅

4. **Vergleich: Mit/Ohne ViewModel** (1 Min):
   - Zwei Versionen zeigen
   - Betone Unterschied

**Abschluss:**
> "Damit haben wir alle Grundlagen! Ihr könnt jetzt moderne Android Apps mit Compose + ViewModel bauen. Fragen?"

---

**Ende Teil 4** 🎉

**🎊 ENDE DER 90-MINUTEN VORLESUNG 🎊**

---

## 📚 Zusätzliche Ressourcen für Studenten

### Offizielle Docs
- https://developer.android.com/topic/libraries/architecture/viewmodel
- https://developer.android.com/jetpack/compose/state
- https://kotlinlang.org/docs/coroutines-overview.html

### Code-Beispiele
- Projekt: `/Users/patrickwire/AndroidStudioProjects/PokedexXML`
- Vollständiger Code: `ALL_KOTLIN_CODE.kt`

### Weitere Übungen
1. Refactore Projekt zu Coroutines
2. Implementiere Repository Pattern
3. Füge Hilt hinzu
4. Schreibe Unit Tests
5. Implementiere Search-Feature
6. Füge Favoriten hinzu (mit Room)

### Bücher & Tutorials
- "Kotlin Coroutines by Tutorials" (raywenderlich.com)
- "Android's Architecture Components" (developer.android.com)
- "Modern Android Development" Codelab

---

## Folie 67: Ausblick & Nächste Schritte
### Was fehlt noch für Production?

#### 🎯 Was wir NICHT im Projekt haben (aber lernen sollten!)

**Das Projekt ist ein exzellentes Lernbeispiel für die Grundlagen.** Aber für eine echte Production-App fehlen noch einige wichtige Konzepte:

#### 🔴 KRITISCH FEHLEND (⭐⭐⭐⭐⭐)

**1. Coroutines statt Callbacks**
```kotlin
// Aktuell (Callbacks): ~80 Zeilen
apiService.getPokemonList(...).enqueue(object : Callback { ... })

// Besser (Coroutines): ~30 Zeilen
viewModelScope.launch {
    val pokemon = apiService.getPokemonListSuspend(...)
}

// Vorteil: 62% weniger Code! ✅
```

**2. Unit Tests**
```kotlin
// Aktuell: Keine Tests! ❌

// Sollte sein:
@Test
fun `loadPokemon should emit success state`() = runTest {
    val viewModel = PokemonListViewModel(FakeApiService())
    assertEquals(Success::class, viewModel.uiState.value::class)
}
```

**3. @Preview Annotations**
```kotlin
// Aktuell: Keine Previews! ❌

// Sollte sein:
@Preview
@Composable
fun PokemonListItemPreview() {
    PokemonListItem(
        pokemon = Pokemon(id = 1, name = "bulbasaur", ...)
    )
}

// Vorteil: UI in Android Studio sehen ohne App zu starten! ✅
```

#### 🟠 WICHTIG FEHLEND (⭐⭐⭐⭐)

**4. Dependency Injection (Hilt)**
```kotlin
// Aktuell: Hardcoded Dependencies
private val apiService = PokeApiService.create()  // ❌

// Besser: Hilt
@HiltViewModel
class PokemonListViewModel @Inject constructor(
    private val apiService: PokeApiService  // ✅ Injected!
) : ViewModel()
```

**5. Repository Pattern**
```kotlin
// Aktuell: ViewModel spricht direkt mit API ❌

// Besser: Repository-Layer
interface PokemonRepository {
    suspend fun getPokemonList(): List<Pokemon>
}

class PokemonRepositoryImpl @Inject constructor(
    private val apiService: PokeApiService,
    private val database: PokemonDao  // Cache!
) : PokemonRepository {
    override suspend fun getPokemonList(): List<Pokemon> {
        // Try cache first, dann API
        return database.getAllPokemon().ifEmpty {
            apiService.getPokemonListSuspend(150, 0).also {
                database.insertAll(it)
            }
        }
    }
}
```

**6. Offline Support / Caching**
```kotlin
// Aktuell: Immer API-Call ❌

// Besser: Room Database für Cache
@Entity
data class PokemonEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val sprites: String  // JSON as String
)

@Dao
interface PokemonDao {
    @Query("SELECT * FROM pokemon")
    suspend fun getAllPokemon(): List<PokemonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pokemon: List<PokemonEntity>)
}

// Vorteil: App funktioniert offline! ✅
```

#### 🟡 NÜTZLICH FEHLEND (⭐⭐⭐)

**7. Error Types**
```kotlin
// Aktuell: Nur generischer Error-String
data class Error(val message: String) : UiState()  // ❌

// Besser: Spezifische Error-Typen
sealed class Error : UiState() {
    data class NetworkError(override val message: String) : Error()
    data class ServerError(val code: Int) : Error()
    data class UnknownError(val throwable: Throwable) : Error()
}

// UI kann spezifisch reagieren:
when (state) {
    is NetworkError -> ShowOfflineMessage()
    is ServerError -> ShowServerErrorMessage(state.code)
}
```

**8. Loading States**
```kotlin
// Aktuell: Nur "Loading" (boolean-artig)
object Loading : UiState()  // ❌

// Besser: Loading mit Progress
data class Loading(
    val progress: Float? = null,  // 0.0 - 1.0
    val loadedCount: Int = 0,
    val totalCount: Int = 0
) : UiState()

// UI kann Progress anzeigen:
LinearProgressIndicator(progress = state.progress ?: 0f)
Text("Loading... ${state.loadedCount}/${state.totalCount}")
```

**9. Pull-to-Refresh**
```kotlin
// Aktuell: Kein Refresh ❌

// Besser: SwipeRefresh
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel) {
    val refreshing by viewModel.isRefreshing.collectAsState()

    PullRefreshLayout(
        refreshing = refreshing,
        onRefresh = { viewModel.refresh() }
    ) {
        LazyColumn { /* ... */ }
    }
}
```

**10. Navigation Arguments**
```kotlin
// Aktuell: Keine Detail-Screen Navigation

// Besser: NavHost mit Arguments
NavHost(navController, startDestination = "list") {
    composable("list") {
        PokemonListScreen(
            onPokemonClick = { pokemon ->
                navController.navigate("detail/${pokemon.id}")
            }
        )
    }

    composable(
        route = "detail/{pokemonId}",
        arguments = listOf(navArgument("pokemonId") { type = NavType.IntType })
    ) { backStackEntry ->
        val pokemonId = backStackEntry.arguments?.getInt("pokemonId")
        PokemonDetailScreen(pokemonId = pokemonId)
    }
}
```

#### 🔵 PRODUCTION FEHLEND (⭐⭐)

**11. Analytics & Crashlytics**
```kotlin
class PokemonListViewModel @Inject constructor(
    private val analytics: AnalyticsService,
    private val crashlytics: CrashlyticsService
) : ViewModel() {
    fun loadPokemon() {
        analytics.logEvent("pokemon_list_opened")

        try {
            // Load pokemon...
        } catch (e: Exception) {
            crashlytics.recordException(e)
            analytics.logEvent("pokemon_load_error")
        }
    }
}
```

**12. Pagination**
```kotlin
// Aktuell: Lädt alle 150 auf einmal ❌

// Besser: Paging 3 Library
class PokemonPagingSource : PagingSource<Int, Pokemon>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Pokemon> {
        val page = params.key ?: 0
        val response = apiService.getPokemonList(limit = 20, offset = page * 20)

        return LoadResult.Page(
            data = response.results,
            prevKey = if (page == 0) null else page - 1,
            nextKey = if (response.results.isEmpty()) null else page + 1
        )
    }
}

// ViewModel:
val pokemonPager = Pager(PagingConfig(pageSize = 20)) {
    PokemonPagingSource()
}.flow.cachedIn(viewModelScope)
```

#### 📋 Zusammenfassung: Was lernen?

| Konzept | Wichtigkeit | Im Projekt | Sollte gelernt werden |
|---------|-------------|------------|----------------------|
| **Coroutines** | ⭐⭐⭐⭐⭐ | ❌ Callbacks | ✅ JA |
| **Unit Tests** | ⭐⭐⭐⭐⭐ | ❌ Keine | ✅ JA |
| **@Preview** | ⭐⭐⭐⭐⭐ | ❌ Keine | ✅ JA |
| **Hilt DI** | ⭐⭐⭐⭐ | ❌ Hardcoded | ✅ JA |
| **Repository** | ⭐⭐⭐⭐ | ❌ Direct API | ✅ JA |
| **Room Cache** | ⭐⭐⭐⭐ | ❌ Kein Cache | ✅ JA |
| **Error Types** | ⭐⭐⭐ | ⚠️ Basic | ✅ Empfohlen |
| **Pagination** | ⭐⭐ | ❌ All at once | ⚠️ Optional |
| **Analytics** | ⭐⭐ | ❌ Keine | ⚠️ Optional |

#### 🎓 Als Übungsaufgaben

**Leicht (1-2 Stunden):**
1. Füge @Preview Annotations für alle Composables hinzu
2. Implementiere Pull-to-Refresh
3. Erstelle spezifische Error-Typen

**Mittel (3-5 Stunden):**
4. Refactore zu Coroutines (suspend functions)
5. Schreibe Unit Tests für ViewModel
6. Implementiere Repository Pattern

**Schwer (1-2 Tage):**
7. Füge Hilt Dependency Injection hinzu
8. Implementiere Room Database für Offline-Support
9. Füge Detail-Screen mit Navigation hinzu

#### 💡 Wichtige Erkenntnis

> **Das Projekt zeigt die GRUNDLAGEN perfekt!**
>
> Aber: Production-Apps brauchen mehr:
> - Testing (Qualität)
> - Coroutines (Performance & Lesbarkeit)
> - Caching (Offline & UX)
> - DI (Wartbarkeit)
>
> **Nächster Schritt: Diese Konzepte als separate Module lernen!**

#### 🚀 Weiterführende Ressourcen

**Offiziell:**
- [Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [Testing Guide](https://developer.android.com/training/testing)
- [Hilt Guide](https://developer.android.com/training/dependency-injection/hilt-android)
- [Room Guide](https://developer.android.com/training/data-storage/room)

**Codelabs:**
- "Advanced Coroutines with Kotlin Flow"
- "Testing in Jetpack Compose"
- "Using Hilt in Android"

**Nächste Vorlesung:**
- Testing in Android (Unit, Integration, UI)
- Coroutines Deep Dive
- Clean Architecture mit Repository Pattern

---

**Viel Erfolg! 🚀**
