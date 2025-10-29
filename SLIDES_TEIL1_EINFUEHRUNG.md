# TEIL 1: EINFÜHRUNG & PROJEKTÜBERSICHT
## Android Jetpack Compose - Moderne UI-Entwicklung
### Dauer: 0-15 Minuten | Folien 1-8

---

## Folie 1: Titel-Folie
### Android Jetpack Compose
# Moderne UI-Entwicklung mit Kotlin

**Themen:**
- Layout-Grundlagen: Text, Listen, Bilder
- Lifecycle & State Management
- ViewModel-Konzept

**Praktisches Beispiel:**
🎮 Pokedex App mit PokeAPI

**Dozent:** [Ihr Name]
**Datum:** [Datum]
**Dauer:** 90 Minuten

---

## Folie 2: Agenda
### Was erwartet Sie heute?

| Zeit | Thema | Inhalt |
|------|-------|--------|
| **0-15 Min** | 📚 **Einführung** | Projektübersicht, MVVM, Compose Grundlagen |
| **15-40 Min** | 🎨 **Layout-Grundlagen** | Text, Listen (LazyColumn), Bilder (AsyncImage) |
| **40-65 Min** | 🔄 **State Management** | Recomposition, StateFlow, Lifecycle |
| **65-85 Min** | 🏗️ **ViewModel** | Business Logic, Configuration Changes |
| **85-90 Min** | ✅ **Zusammenfassung** | Recap & Ausblick |

**Interaktive Elemente:**
- 🖥️ Live-Demos nach jedem Teil
- 💻 Code-Walkthrough durch das Projekt
- ❓ Q&A Sessions

---

## Folie 3: Lernziele
### Was können Sie nach dieser Vorlesung?

#### 🎯 Wissen & Verstehen
- ✅ Unterschied zwischen XML und Compose verstehen
- ✅ MVVM-Architektur erklären können
- ✅ State Management Konzepte kennen
- ✅ ViewModel Lifecycle verstehen

#### 🛠️ Können & Anwenden
- ✅ Composable Functions für UI-Layouts erstellen
- ✅ LazyColumn für große Listen implementieren
- ✅ StateFlow für reaktive UI nutzen
- ✅ ViewModel für Business Logic einsetzen

#### 🚀 Projekt-Fähigkeit
- ✅ Vollständige App mit API-Integration bauen
- ✅ 150 Pokemon von PokeAPI laden und anzeigen
- ✅ Navigation zwischen Screens implementieren
- ✅ Error Handling & Loading States umsetzen

---

## Folie 4: Das Pokedex-Projekt
### Unsere Demo-App im Überblick

#### 📱 App-Screenshots

```
┌─────────────────────┐         ┌─────────────────────┐
│    🎮 Pokedex       │         │  ← Bulbasaur        │
├─────────────────────┤         ├─────────────────────┤
│                     │         │                     │
│  [🐸] Bulbasaur     │   →     │      [🐸 Bild]      │
│  #001               │         │                     │
│                     │         │  Name: Bulbasaur    │
│  [🔥] Charmander    │         │  Type: Grass/Poison │
│  #004               │         │                     │
│                     │         │  ┌─────┬─────────┐  │
│  [💧] Squirtle      │         │  │Height│ Weight │  │
│  #007               │         │  │ 0.7m │ 6.9kg  │  │
│                     │         │  └─────┴─────────┘  │
│  [⚡] Pikachu        │         │                     │
│  #025               │         │                     │
│                     │         │                     │
└─────────────────────┘         └─────────────────────┘
   Liste (150 Pokemon)          Detail-Ansicht
```

#### ✨ Hauptfeatures
1. **Pokemon-Liste:** Scrollbare Liste mit 150 Pokemon (Generation I)
2. **Bilder:** Sprite-Grafiken von jedem Pokemon
3. **Detail-Ansicht:** Name, Typen, Größe, Gewicht
4. **Live-Daten:** Echte API-Integration (https://pokeapi.co)
5. **Error Handling:** Loading & Error States
6. **Material Design 3:** Moderne UI mit Dynamic Colors

---

## Folie 5: Technologie-Stack
### Was wird im Projekt verwendet?

#### 🎯 Core Technologies

| Kategorie | Technologie | Version | Zweck |
|-----------|-------------|---------|-------|
| **Sprache** | Kotlin | 2.0.21 | Moderne JVM-Sprache |
| **UI Framework** | Jetpack Compose | 2024.10.00 | Deklaratives UI |
| **Design System** | Material 3 | Latest | Google's Design Language |
| **Architektur** | MVVM | - | Separation of Concerns |

#### 📚 Key Libraries

| Library | Version | Verwendung im Projekt |
|---------|---------|----------------------|
| **Retrofit** | 2.9.0 | REST API Calls (PokeAPI) |
| **Gson** | 2.9.0 | JSON Serialisierung |
| **OkHttp** | 4.12.0 | HTTP Client |
| **Coil** | 2.5.0 | Async Image Loading |
| **Navigation Compose** | 2.8.4 | Screen Navigation |
| **Coroutines** | 1.7.3 | Asynchrone Programmierung |
| **StateFlow** | - | Reactive State Management |

#### 📊 Projekt-Statistiken
- **Kotlin Files:** 13 Dateien
- **Lines of Code:** ~600 Zeilen
- **Min SDK:** API 30 (Android 11)
- **Target SDK:** API 36 (Android 15)
- **Pokemon geladen:** 150 (Gen I: Bulbasaur bis Mewtu)

---

## Folie 6: Projektstruktur
### Clean Architecture im Detail

#### 📁 Datei-Organisation

```
app/src/main/java/de/patrickwire/myapplication/pokedexcompose/
│
├── 📱 MainActivity.kt                    # Entry Point (Single Activity)
│
├── 📊 model/
│   └── Pokemon.kt                        # Data Classes
│       ├── Pokemon(id, name, height, weight, sprites, types)
│       ├── Sprites(front_default)
│       ├── TypeSlot(type)
│       └── Type(name)
│
├── 🌐 api/
│   └── PokeApiService.kt                 # Retrofit Interface
│       ├── getPokemonList()              # GET /pokemon?limit=150
│       └── getPokemon(id)                # GET /pokemon/{id}
│
├── 🎨 ui/
│   ├── screen/
│   │   ├── PokemonListScreen.kt          # Liste aller Pokemon
│   │   └── PokemonDetailScreen.kt        # Detail-Ansicht
│   └── theme/
│       ├── Color.kt                      # Color Palette
│       ├── Theme.kt                      # Material 3 Theme
│       └── Type.kt                       # Typography Definitions
│
├── 🧭 navigation/
│   └── Navigation.kt                     # NavHost & Routes
│       ├── Screen.PokemonList
│       └── Screen.PokemonDetail
│
└── 🏗️ viewmodel/
    ├── PokemonListViewModel.kt           # List Screen Logic
    │   ├── loadPokemon()                 # API Integration
    │   ├── StateFlow<PokemonListUiState>
    │   └── retry()
    └── PokemonDetailViewModel.kt         # Detail Screen Logic
        └── StateFlow<Pokemon?>
```

#### 🎯 Architektur-Prinzipien
- **Single Responsibility:** Jede Datei hat einen klaren Zweck
- **Separation of Concerns:** UI ↔ Logic ↔ Data getrennt
- **Unidirectional Data Flow:** Daten fließen nur in eine Richtung
- **Type Safety:** Kotlin's Type System nutzen

---

## Folie 7: MVVM-Architektur im Detail
### Model - View - ViewModel Pattern

#### 🏗️ Architektur-Diagramm

```
┌─────────────────────────────────────────────────────────────┐
│                         USER                                 │
│                    (Touch, Click)                            │
└────────────────────────────┬────────────────────────────────┘
                             │
                             ↓ Events
┌─────────────────────────────────────────────────────────────┐
│                    VIEW LAYER (UI)                           │
│  ┌──────────────────────────────────────────────────────┐   │
│  │         Composable Functions                         │   │
│  │  • PokemonListScreen.kt                              │   │
│  │  • PokemonDetailScreen.kt                            │   │
│  │                                                       │   │
│  │  @Composable                                         │   │
│  │  fun PokemonListScreen(viewModel: VM) {              │   │
│  │      val state by viewModel.uiState.collectAsState() │   │
│  │      LazyColumn { items(state.pokemonList) { ... } } │   │
│  │  }                                                    │   │
│  └──────────────────────────────────────────────────────┘   │
└────────────────────────────┬────────────────────────────────┘
                             │
                             ↓ Observes State
                             ↑ Calls Actions (retry, click)
┌────────────────────────────┴────────────────────────────────┐
│                   VIEWMODEL LAYER                            │
│  ┌──────────────────────────────────────────────────────┐   │
│  │         PokemonListViewModel : ViewModel()           │   │
│  │                                                       │   │
│  │  // Private mutable state                            │   │
│  │  private val _uiState = MutableStateFlow(Loading)    │   │
│  │                                                       │   │
│  │  // Public immutable state (UI kann nur lesen)       │   │
│  │  val uiState: StateFlow<UiState> = _uiState          │   │
│  │                                                       │   │
│  │  // Business Logic                                   │   │
│  │  fun loadPokemon() {                                 │   │
│  │      apiService.getPokemonList().enqueue {           │   │
│  │          _uiState.value = Success(pokemon)           │   │
│  │      }                                               │   │
│  │  }                                                    │   │
│  │                                                       │   │
│  │  fun retry() { loadPokemon() }                       │   │
│  └──────────────────────────────────────────────────────┘   │
└────────────────────────────┬────────────────────────────────┘
                             │
                             ↓ Uses
┌────────────────────────────┴────────────────────────────────┐
│                     MODEL LAYER                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              Data Classes (Pokemon.kt)               │   │
│  │                                                       │   │
│  │  data class Pokemon(                                 │   │
│  │      val id: Int,                                    │   │
│  │      val name: String,                               │   │
│  │      val sprites: Sprites,                           │   │
│  │      val types: List<TypeSlot>                       │   │
│  │  )                                                    │   │
│  └──────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │          API Service (PokeApiService.kt)             │   │
│  │                                                       │   │
│  │  interface PokeApiService {                          │   │
│  │      @GET("pokemon")                                 │   │
│  │      fun getPokemonList(): Call<Response>            │   │
│  │                                                       │   │
│  │      @GET("pokemon/{id}")                            │   │
│  │      fun getPokemon(@Path("id") id: String)          │   │
│  │  }                                                    │   │
│  └──────────────────────────────────────────────────────┘   │
└────────────────────────────┬────────────────────────────────┘
                             │
                             ↓ HTTP Requests
┌────────────────────────────┴────────────────────────────────┐
│                      EXTERNAL API                            │
│                 https://pokeapi.co/api/v2/                   │
│                                                              │
│  GET /pokemon?limit=150      → Liste von Pokemon            │
│  GET /pokemon/bulbasaur      → Detail-Daten                 │
└──────────────────────────────────────────────────────────────┘
```

#### 🎯 Vorteile von MVVM

| Vorteil | Erklärung | Beispiel im Projekt |
|---------|-----------|---------------------|
| **Testbarkeit** | ViewModel unabhängig von UI | `PokemonListViewModel` kann ohne Activity getestet werden |
| **Wiederverwendbarkeit** | Logic mehrfach nutzbar | `loadPokemon()` könnte von mehreren Screens genutzt werden |
| **Separation** | UI und Logic getrennt | UI (Composables) kennt keine API Details |
| **Lifecycle** | Überlebt Config Changes | Pokemon-Liste bleibt bei Rotation erhalten |
| **Wartbarkeit** | Klare Struktur | Fehler im API-Call? → ViewModel anschauen |

---

## Folie 8: XML vs. Compose - Der Paradigmenwechsel
### Warum Jetpack Compose?

#### 🔄 Der große Unterschied

```kotlin
// ❌ TRADITIONAL XML APPROACH (Alt)
// activity_main.xml
<LinearLayout>
    <TextView
        android:id="@+id/pokemonName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Pokemon Name" />
    <RecyclerView
        android:id="@+id/pokemonList"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />
</LinearLayout>

// MainActivity.kt
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val textView = findViewById<TextView>(R.id.pokemonName)
        textView.text = "Pikachu"  // Imperative Update

        val recyclerView = findViewById<RecyclerView>(R.id.pokemonList)
        recyclerView.adapter = PokemonAdapter()  // 100+ Zeilen Code
        recyclerView.layoutManager = LinearLayoutManager(this)
    }
}
```

```kotlin
// ✅ MODERN COMPOSE APPROACH (Neu)
@Composable
fun PokemonListScreen(pokemonList: List<Pokemon>) {
    Column {
        Text(text = "Pikachu")  // Direkt deklarativ

        LazyColumn {
            items(pokemonList) { pokemon ->
                Text(text = pokemon.name)
            }
        }
    }
}
```

#### 📊 Vergleich: XML vs. Compose

| Aspekt | Traditional XML | Modern Compose | Gewinner |
|--------|----------------|----------------|----------|
| **Sprachen** | XML + Kotlin (2) | Nur Kotlin (1) | 🏆 Compose |
| **Code-Menge** | RecyclerView: ~100 Zeilen | LazyColumn: ~10 Zeilen | 🏆 Compose |
| **Type Safety** | findViewById kann crashen | Compiler-checked | 🏆 Compose |
| **Preview** | Emulator starten | Live Preview in IDE | 🏆 Compose |
| **Reusability** | Include, Merge Tags | Composable Functions | 🏆 Compose |
| **State Updates** | Imperative (setText) | Declarative (Recomposition) | 🏆 Compose |
| **Learning Curve** | 2 Paradigmen lernen | 1 Paradigma | 🏆 Compose |
| **Performance** | View Hierarchy | Flat Composition | 🏆 Compose |
| **Animations** | XML Animators | Animated* APIs | 🏆 Compose |
| **Interop** | - | Kann XML einbetten | 🏆 Compose |

#### 🎯 Kernunterschiede

**1. Deklarativ vs. Imperativ**

```kotlin
// XML/Traditional (Imperativ - WIE)
textView.text = "Pikachu"
if (pokemon.isFavorite) {
    imageView.setImageResource(R.drawable.star_filled)
} else {
    imageView.setImageResource(R.drawable.star_empty)
}

// Compose (Deklarativ - WAS)
Text(text = "Pikachu")
Icon(
    imageVector = if (pokemon.isFavorite) Icons.Filled.Star else Icons.Outlined.Star
)
```

**2. Recomposition statt Manual Updates**

```kotlin
// Traditional: Manuelles Update nötig
fun updatePokemonList(newList: List<Pokemon>) {
    adapter.updateData(newList)  // Manuell triggern
    adapter.notifyDataSetChanged()
}

// Compose: Automatische Recomposition
@Composable
fun PokemonList(pokemonList: List<Pokemon>) {
    LazyColumn {
        items(pokemonList) { pokemon ->  // Automatisch wenn pokemonList sich ändert
            Text(pokemon.name)
        }
    }
}
```

**3. Composable Functions = Building Blocks**

```kotlin
// Kleine, wiederverwendbare UI-Komponenten
@Composable
fun PokemonListItem(pokemon: Pokemon) { /* ... */ }

@Composable
fun PokemonTypeChip(type: String) { /* ... */ }

@Composable
fun PokemonImage(url: String) { /* ... */ }

// Zusammensetzen
@Composable
fun PokemonCard(pokemon: Pokemon) {
    Card {
        PokemonImage(pokemon.sprites.front_default)
        PokemonListItem(pokemon)
        pokemon.types.forEach { type ->
            PokemonTypeChip(type.name)
        }
    }
}
```

#### 🚀 Warum ist Compose die Zukunft?

**Google's Statement:**
> "Jetpack Compose is Android's modern toolkit for building native UI. It simplifies and accelerates UI development on Android."

**Adoption:**
- ✅ **Stable seit Juli 2021** (Version 1.0)
- ✅ **Google nutzt es selbst** (Google Play, Gmail, Maps)
- ✅ **40% weniger Code** im Durchschnitt
- ✅ **Kotlin-First** Design
- ✅ **Cross-platform** (Compose Multiplatform für iOS, Desktop, Web)

**Migration Path:**
```kotlin
// Compose kann schrittweise eingeführt werden!
// XML Layout kann Compose enthalten:
<androidx.compose.ui.platform.ComposeView
    android:id="@+id/compose_view"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />

// Und Compose kann XML enthalten:
@Composable
fun LegacyScreen() {
    AndroidView(factory = { context ->
        LayoutInflater.from(context).inflate(R.layout.old_layout, null)
    })
}
```

#### 💡 Was ist eine Composable Function?

```kotlin
@Composable  // ← Diese Annotation macht's möglich!
fun Greeting(name: String) {
    Text(text = "Hello, $name!")
}

// Verwendung:
@Composable
fun MyApp() {
    Column {
        Greeting("Pikachu")
        Greeting("Bulbasaur")
        Greeting("Charmander")
    }
}
```

**Eigenschaften:**
1. **Annotiert mit @Composable** - Compiler weiß: Das ist UI
2. **Beschreibt UI deklarativ** - Sagt WAS, nicht WIE
3. **Kann andere Composables aufrufen** - Komposition!
4. **Kein Return-Wert** - "Emittiert" UI direkt
5. **Automatische Recomposition** - Bei State-Änderung neu gerendert
6. **Idempotent** - Mehrfaches Aufrufen = Gleiches Ergebnis

**Analogie:**
> Composable Functions sind wie **React Components** oder **SwiftUI Views** - kleine, wiederverwendbare UI-Bausteine, die zusammengesetzt werden.

---

## 🎯 Teil 1 Zusammenfassung

### Was haben wir gelernt?

✅ **Projekt-Übersicht**
- Pokedex App mit 150 Pokemon
- Echte API-Integration (PokeAPI)
- Material Design 3

✅ **MVVM-Architektur**
- Model: Data Classes + API
- View: Composable Functions
- ViewModel: Business Logic + State

✅ **Compose vs. XML**
- Deklarativ statt Imperativ
- Weniger Code, mehr Type Safety
- Automatische Recomposition

✅ **Projekt-Struktur**
- 13 Kotlin-Dateien
- Clean Architecture
- Separation of Concerns

### ⏭️ Als Nächstes: Layout-Grundlagen

Im nächsten Teil tauchen wir tief ein in:
- 📝 **Text & Typography** (Material 3)
- 🖼️ **Bilder mit AsyncImage** (Coil Library)
- 📜 **Listen mit LazyColumn** (Goodbye RecyclerView!)
- 🎨 **Material Components** (Card, Scaffold, etc.)

**→ Live-Demo: Code-Walkthrough der Projektstruktur**

---

## 🎓 Dozenten-Notizen für Teil 1

### ⏱️ Timing (15 Minuten)
- Folie 1-2: **2 Min** (Intro, schnell durchgehen)
- Folie 3: **1 Min** (Lernziele vorlesen)
- Folie 4: **2 Min** (Screenshots zeigen, App einmal durchklicken)
- Folie 5: **2 Min** (Tech-Stack, nicht zu detailliert)
- Folie 6: **3 Min** (Projektstruktur, wichtigster Teil!)
- Folie 7: **3 Min** (MVVM-Diagramm erklären, Beispiele)
- Folie 8: **2 Min** (XML vs Compose, Highlights)

### 💡 Tipps für Präsentation
1. **Folie 4:** App auf Emulator/Gerät zeigen, einmal durchklicken
2. **Folie 6:** IntelliJ/Android Studio öffnen, Projektstruktur live zeigen
3. **Folie 7:** Am Whiteboard MVVM-Flow zeichnen (interaktiver!)
4. **Folie 8:** Code-Beispiel in IDE zeigen, Hot Reload demonstrieren

### 🎤 Interaktive Elemente
**Umfrage vor Folie 8:**
> "Wer hat schon einmal mit Android XML Layouts gearbeitet?"
> "Wer kennt React, Flutter oder SwiftUI?"

**Quick Quiz nach Folie 7:**
> "Frage: Wo würden Sie einen API-Call platzieren?"
> A) Composable Function
> B) ViewModel ✅
> C) Data Class
> D) MainActivity

### ⚠️ Häufige Fragen

**F: "Kann ich noch XML lernen oder ist das veraltet?"**
A: XML funktioniert weiterhin, aber Compose ist der moderne Standard. Für neue Projekte: Compose. Bestehende Apps: Kann schrittweise migriert werden.

**F: "Ist Compose production-ready?"**
A: Ja! Stable seit 2021. Google nutzt es selbst (Play Store, Gmail). Viele große Apps sind migriert.

**F: "Muss ich Compose UND XML können?"**
A: Für Berufseinsteiger: Fokus auf Compose. Für Wartung alter Apps: XML-Grundkenntnisse hilfreich.

**F: "Wie lange dauert es, Compose zu lernen?"**
A: Grundlagen: 1-2 Wochen. Fortgeschritten: 2-3 Monate. Wenn Sie schon Kotlin können: Schneller!

### 🔗 Weiterführende Ressourcen
- Compose Pathway: https://developer.android.com/courses/pathways/compose
- Compose Tutorial: https://developer.android.com/jetpack/compose/tutorial
- PokeAPI Docs: https://pokeapi.co/docs/v2

### 📝 Vorbereitung für nächsten Teil
- Android Studio geöffnet haben
- `PokemonListScreen.kt` bereit zum Zeigen
- Emulator läuft mit App installiert
- Hot Reload aktiviert

---

**🎬 DEMO-CHECKPOINT:**
Nach Teil 1 → **5 Minuten Code-Walkthrough**
1. Android Studio öffnen
2. Projektstruktur zeigen (Project View)
3. `MainActivity.kt` öffnen → Zeigen wie Compose gestartet wird
4. `Pokemon.kt` öffnen → Data Classes erklären
5. `PokemonListViewModel.kt` öffnen → MVVM in Aktion
6. App auf Emulator starten → Live zeigen

**Dann:** Übergang zu Teil 2 - Layout-Grundlagen

---
