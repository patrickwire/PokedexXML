# TEIL 2: LAYOUT-GRUNDLAGEN
## Text, Listen, Bilder in Jetpack Compose
### Dauer: 15-40 Minuten | Folien 9-28

---

## Folie 9: Layout-Grundlagen - Übersicht
### Die drei Säulen der UI

```
┌─────────────────────────────────────────────────────┐
│          LAYOUT-GRUNDLAGEN IN COMPOSE               │
├─────────────────────────────────────────────────────┤
│                                                     │
│  📝 TEXT                                            │
│  • Text Composable                                  │
│  • Material Typography                              │
│  • String-Formatierung                              │
│  • Styling & Modifiers                              │
│                                                     │
│  📜 LISTEN                                          │
│  • LazyColumn (vs RecyclerView)                     │
│  • items() Funktion                                 │
│  • Lazy Loading Prinzip                             │
│  • Performance-Optimierung                          │
│                                                     │
│  🖼️ BILDER                                          │
│  • AsyncImage (Coil Library)                        │
│  • Network Image Loading                            │
│  • Caching & Placeholder                            │
│  • ContentScale & Modifiers                         │
│                                                     │
└─────────────────────────────────────────────────────┘
```

#### 🎯 Lernziele für diesen Teil
- Text-Komponenten mit Material 3 Typography gestalten
- LazyColumn für effiziente Listen verstehen
- AsyncImage für Netzwerk-Bilder einsetzen
- Modifiers für Layout und Styling nutzen
- Material 3 Components (Card, Scaffold) anwenden

#### 📂 Relevante Dateien
- `PokemonListScreen.kt` - Alle drei Elemente in Aktion
- `PokemonDetailScreen.kt` - Komplexere Layouts

---

## Folie 10: Text in Compose - Grundlagen
### Das Text Composable

#### 🔤 Einfachstes Beispiel

```kotlin
@Composable
fun SimpleText() {
    Text(text = "Hello Compose!")
}
```

#### 🎨 Mit Styling

```kotlin
@Composable
fun StyledText() {
    Text(
        text = "Pikachu",
        fontSize = 24.sp,                              // Schriftgröße
        fontWeight = FontWeight.Bold,                  // Fett
        color = Color.Blue,                            // Farbe
        textAlign = TextAlign.Center,                  // Zentrierung
        modifier = Modifier.padding(16.dp)             // Abstand
    )
}
```

#### 📍 Im Projekt: `PokemonListScreen.kt:123-129`

```kotlin
Text(
    text = pokemon.name.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault())
        else it.toString()
    },
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold
)
```

#### 💡 Wichtige Parameter

| Parameter | Typ | Beschreibung | Beispiel |
|-----------|-----|--------------|----------|
| `text` | String | Der anzuzeigende Text | `"Bulbasaur"` |
| `fontSize` | TextUnit | Schriftgröße | `20.sp` |
| `fontWeight` | FontWeight | Schriftstärke | `FontWeight.Bold` |
| `color` | Color | Textfarbe | `Color.Red` |
| `textAlign` | TextAlign | Ausrichtung | `TextAlign.Center` |
| `style` | TextStyle | Material Typography | `MaterialTheme.typography.bodyLarge` |
| `modifier` | Modifier | Layout/Styling | `Modifier.padding(8.dp)` |

#### 📏 Einheiten verstehen

```kotlin
// sp = Scale-independent Pixels (für Text - skaliert mit System-Schriftgröße)
fontSize = 16.sp

// dp = Density-independent Pixels (für Layouts - skaliert mit Display-Dichte)
modifier = Modifier.padding(8.dp)
```

---

## Folie 11: Material 3 Typography
### Vordefinierte Text-Stile

#### 🎭 Typography Hierarchy

```kotlin
// Im Projekt: ui/theme/Type.kt
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    // Material 3 definiert automatisch alle anderen Stile
)
```

#### 📊 Material 3 Typography Scale

| Style | Verwendung | Font Size | Projekt-Beispiel |
|-------|------------|-----------|------------------|
| `displayLarge` | Große Headlines | 57sp | - |
| `displayMedium` | Medium Headlines | 45sp | - |
| `displaySmall` | Kleine Headlines | 36sp | - |
| `headlineLarge` | Große Überschriften | 32sp | - |
| `headlineMedium` | Medium Überschriften | 28sp | Pokemon Detail Name |
| `headlineSmall` | Kleine Überschriften | 24sp | - |
| `titleLarge` | Große Titel | 22sp | TopAppBar "Pokedex" |
| `titleMedium` | Medium Titel | 16sp | - |
| `titleSmall` | Kleine Titel | 14sp | - |
| `bodyLarge` | Haupttext groß | 16sp | Fehler-Meldungen |
| `bodyMedium` | Haupttext mittel | 14sp | Pokemon ID |
| `bodySmall` | Haupttext klein | 12sp | - |
| `labelLarge` | Große Labels | 14sp | Button-Text |
| `labelMedium` | Medium Labels | 12sp | - |
| `labelSmall` | Kleine Labels | 11sp | - |

#### 🎨 Verwendung im Projekt

```kotlin
// PokemonDetailScreen.kt:59-66
Text(
    text = pokemon.name.replaceFirstChar { ... },
    fontSize = 32.sp,                              // Custom Size
    fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center
)

// PokemonDetailScreen.kt:71-76
Text(
    text = "#${pokemon.id.toString().padStart(3, '0')}",
    fontSize = 18.sp,
    color = MaterialTheme.colorScheme.onSurfaceVariant,  // Theme Color!
    textAlign = TextAlign.Center
)

// PokemonListScreen.kt:150-153
Text(
    text = message,
    color = MaterialTheme.colorScheme.error,           // Error Color!
    style = MaterialTheme.typography.bodyLarge         // Typography Style!
)
```

#### 🌈 Theme Integration

```kotlin
// Automatisch angepasst an Theme (Light/Dark Mode)
Text(
    text = "Pokemon",
    color = MaterialTheme.colorScheme.primary,         // Theme-aware!
    style = MaterialTheme.typography.titleLarge        // Scale-aware!
)
```

---

## Folie 12: String-Formatierung im Projekt
### Praktische Kotlin String Operations

#### 🔤 Kapitalisierung

```kotlin
// PokemonListScreen.kt:124-126
pokemon.name.replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(Locale.getDefault())
    else it.toString()
}

// Input:  "pikachu"
// Output: "Pikachu"

// Input:  "PIKACHU"
// Output: "PIKACHU"  (bleibt unverändert)
```

**Warum `Locale.getDefault()`?**
- Verschiedene Sprachen haben unterschiedliche Kapitalisierungsregeln
- Türkisch: "i" → "İ" (mit Punkt!)
- Englisch: "i" → "I"

#### 🔢 Nummer Formatierung

```kotlin
// PokemonListScreen.kt:131-132
"#${pokemon.id.toString().padStart(3, '0')}"

// pokemon.id = 1   → "#001"
// pokemon.id = 25  → "#025"
// pokemon.id = 150 → "#150"
```

**`padStart(3, '0')` erklärt:**
- Füllt String links auf mit `'0'` bis Länge 3
- Konsistente 3-stellige Darstellung

#### 📐 Einheiten-Konvertierung

```kotlin
// PokemonDetailScreen.kt:149
"${pokemon.height / 10.0} m"

// API gibt Werte in Dezimetern zurück
// pokemon.height = 7   → "0.7 m"
// pokemon.height = 20  → "2.0 m"

// PokemonDetailScreen.kt:165
"${pokemon.weight / 10.0} kg"

// API gibt Werte in Hektogramm zurück
// pokemon.weight = 69  → "6.9 kg"
// pokemon.weight = 900 → "90.0 kg"
```

#### 🔗 Listen-Formatierung

```kotlin
// PokemonDetailScreen.kt:106-110
pokemon.types.joinToString(", ") { typeSlot ->
    typeSlot.type.name.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault())
        else it.toString()
    }
}

// Input:  types = [TypeSlot(Type("grass")), TypeSlot(Type("poison"))]
// Output: "Grass, Poison"
```

**`joinToString` erklärt:**
- Verbindet Liste mit Trennzeichen (hier: `", "`)
- Lambda transformiert jedes Element
- Sehr elegante Kotlin-Funktion

#### 💡 String Templates

```kotlin
// Einfaches Template
val name = "Pikachu"
val text = "Hello, $name!"  // "Hello, Pikachu!"

// Mit Expression
val id = 25
val text = "Pokemon #${id + 1000}"  // "Pokemon #1025"

// Mit Funktion
val text = "Type: ${type.name.uppercase()}"  // "Type: ELECTRIC"
```

---

## Folie 13: Modifiers - Das Styling-System
### Fluent API für Layout und Design

#### 🎨 Was sind Modifiers?

**Definition:**
> Modifiers erlauben es, Composables zu dekorieren oder zu erweitern - ähnlich wie CSS für HTML, aber typsicher und in Kotlin.

#### 🔗 Verkettung (Chaining)

```kotlin
Text(
    text = "Pokemon",
    modifier = Modifier
        .fillMaxWidth()              // 1. Breite: 100%
        .padding(16.dp)              // 2. Innenabstand
        .background(Color.Red)       // 3. Hintergrund
        .border(2.dp, Color.Black)   // 4. Rahmen
        .clickable { /* ... */ }     // 5. Klick-Handler
)
```

**⚠️ WICHTIG: Reihenfolge ist entscheidend!**

```kotlin
// Beispiel 1: Padding INNEN
Modifier
    .background(Color.Red)    // Hintergrund zuerst
    .padding(16.dp)           // Dann Abstand
// Ergebnis: Roter Hintergrund, dann 16dp transparenter Rand

// Beispiel 2: Padding AUSSEN
Modifier
    .padding(16.dp)           // Abstand zuerst
    .background(Color.Red)    // Dann Hintergrund
// Ergebnis: 16dp transparenter Rand, dann roter Hintergrund
```

#### 📏 Größe Modifiers

```kotlin
// Feste Größe
Modifier.size(80.dp)                    // Breite UND Höhe
Modifier.width(100.dp)                  // Nur Breite
Modifier.height(50.dp)                  // Nur Höhe

// Prozentuale Größe
Modifier.fillMaxWidth()                 // 100% Breite
Modifier.fillMaxHeight()                // 100% Höhe
Modifier.fillMaxSize()                  // 100% beides

// Minimale/Maximale Größe
Modifier.widthIn(min = 50.dp, max = 200.dp)
Modifier.heightIn(min = 100.dp)
```

#### 📦 Spacing Modifiers

```kotlin
// Padding (Innenabstand)
Modifier.padding(16.dp)                           // Alle Seiten
Modifier.padding(horizontal = 8.dp, vertical = 4.dp)  // H/V unterschiedlich
Modifier.padding(start = 8.dp, top = 4.dp, end = 8.dp, bottom = 4.dp)

// Im Projekt: PokemonListScreen.kt:106-108
modifier = Modifier
    .fillMaxWidth()
    .padding(16.dp)
```

#### 🎨 Visual Modifiers

```kotlin
// Hintergrund
Modifier.background(Color.Red)
Modifier.background(MaterialTheme.colorScheme.primary)

// Rahmen
Modifier.border(2.dp, Color.Black)
Modifier.border(1.dp, Color.Gray, RoundedCornerShape(8.dp))

// Schatten (elevation)
// Für Cards: CardDefaults.cardElevation(defaultElevation = 4.dp)

// Transparenz
Modifier.alpha(0.5f)  // 50% transparent
```

#### 🖱️ Interaction Modifiers

```kotlin
// Klickbar machen
Modifier.clickable {
    println("Clicked!")
}

// Klickbar mit Ripple-Effekt
Modifier.clickable(
    onClick = { /* ... */ },
    indication = rememberRipple(),
    interactionSource = remember { MutableInteractionSource() }
)

// Im Projekt: PokemonListScreen.kt:102
.clickable(onClick = onClick)
```

#### 🎯 Projekt-Beispiele

```kotlin
// 1. Pokemon List Item Card - PokemonListScreen.kt:99-103
Card(
    modifier = Modifier
        .fillMaxWidth()           // Volle Breite
        .padding(8.dp)            // Außenabstand
        .clickable(onClick = onClick),  // Klickbar
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
)

// 2. Pokemon Image - PokemonListScreen.kt:115
AsyncImage(
    model = pokemon.sprites.front_default,
    modifier = Modifier.size(80.dp),  // Feste Größe 80x80dp
    contentScale = ContentScale.Fit
)

// 3. Detail Screen Column - PokemonDetailScreen.kt:50-55
Column(
    modifier = Modifier
        .fillMaxSize()                        // Voller Bildschirm
        .padding(paddingValues)               // Scaffold padding
        .verticalScroll(rememberScrollState()) // Scrollbar
        .padding(16.dp),                      // Innenabstand
    horizontalAlignment = Alignment.CenterHorizontally  // Zentriert
)
```

#### 🔄 Alignment & Arrangement

```kotlin
// In Column
Column(
    horizontalAlignment = Alignment.CenterHorizontally,  // Links, Mitte, Rechts
    verticalArrangement = Arrangement.spacedBy(8.dp)     // Abstand zwischen Items
)

// In Row
Row(
    verticalAlignment = Alignment.CenterVertically,      // Top, Mitte, Bottom
    horizontalArrangement = Arrangement.SpaceEvenly      // Gleichmäßig verteilt
)

// In Box
Box(modifier = Modifier.fillMaxSize()) {
    Text(
        text = "Centered",
        modifier = Modifier.align(Alignment.Center)  // Zentriert im Box
    )
}
```

---

## Folie 14: Bilder - AsyncImage mit Coil
### Netzwerk-Bilder laden leicht gemacht

#### 📦 Coil Library

**Dependency (bereits im Projekt):**
```gradle
implementation("io.coil-kt:coil-compose:2.5.0")
```

**Was ist Coil?**
- **CO**routine **I**mage **L**oader
- Speziell für Compose entwickelt
- Nutzt Kotlin Coroutines
- Automatisches Caching (Memory + Disk)
- Sehr performant und leichtgewichtig

#### 🖼️ Einfachstes Beispiel

```kotlin
import coil.compose.AsyncImage

@Composable
fun PokemonImage() {
    AsyncImage(
        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
        contentDescription = "Pikachu"
    )
}
```

#### 🎨 Im Projekt: `PokemonListScreen.kt:112-117`

```kotlin
AsyncImage(
    model = pokemon.sprites.front_default,        // URL vom API
    contentDescription = pokemon.name,            // Accessibility
    modifier = Modifier.size(80.dp),              // Feste Größe
    contentScale = ContentScale.Fit               // Aspect Ratio beibehalten
)
```

#### 📏 ContentScale Optionen

```kotlin
// Fit: Bild passt in Container, Aspect Ratio bleibt
contentScale = ContentScale.Fit
┌────────────┐
│            │
│   [IMG]    │  ← Bild wird verkleinert, aber proportional
│            │
└────────────┘

// Crop: Bild füllt Container, wird ggf. beschnitten
contentScale = ContentScale.Crop
┌────────────┐
│[IMG IMG IM]│  ← Bild wird vergrößert und beschnitten
│[IMG IMG IM]│
└────────────┘

// FillBounds: Bild füllt Container, Aspect Ratio ignoriert
contentScale = ContentScale.FillBounds
┌────────────┐
│[IMG STRETCH│  ← Bild wird verzerrt
│ IMG STRETCH│
└────────────┘

// Inside: Wie Fit, aber nie größer als Original
contentScale = ContentScale.Inside

// None: Original-Größe, kein Scaling
contentScale = ContentScale.None
```

#### 🎯 Detail Screen: Größeres Bild

```kotlin
// PokemonDetailScreen.kt:81-86
AsyncImage(
    model = pokemon.sprites.front_default,
    contentDescription = pokemon.name,
    modifier = Modifier.size(200.dp),     // Größer als in Liste
    contentScale = ContentScale.Fit
)
```

#### 🔄 Wie funktioniert AsyncImage?

```
┌──────────────────────────────────────────────────┐
│  1. URL wird an Coil übergeben                   │
│     model = "https://pokeapi.co/.../25.png"      │
└────────────────┬─────────────────────────────────┘
                 │
                 ↓
┌──────────────────────────────────────────────────┐
│  2. Coil prüft Memory Cache                      │
│     → Schon geladen? Sofort anzeigen!            │
└────────────────┬─────────────────────────────────┘
                 │ Cache Miss
                 ↓
┌──────────────────────────────────────────────────┐
│  3. Coil prüft Disk Cache                        │
│     → Schon heruntergeladen? Laden von Disk!     │
└────────────────┬─────────────────────────────────┘
                 │ Cache Miss
                 ↓
┌──────────────────────────────────────────────────┐
│  4. Coil lädt von Netzwerk (Coroutine)           │
│     → HTTP Request im Hintergrund                │
└────────────────┬─────────────────────────────────┘
                 │
                 ↓
┌──────────────────────────────────────────────────┐
│  5. Bild wird decodiert und angezeigt            │
│     → In Memory Cache + Disk Cache gespeichert   │
└──────────────────────────────────────────────────┘
```

#### ⚙️ Erweiterte Optionen

```kotlin
AsyncImage(
    model = ImageRequest.Builder(LocalContext.current)
        .data(pokemon.sprites.front_default)      // URL
        .crossfade(true)                          // Fade-In Animation (300ms)
        .placeholder(R.drawable.placeholder)      // Während Laden
        .error(R.drawable.error_image)            // Bei Fehler
        .fallback(R.drawable.fallback)            // Wenn URL null
        .memoryCacheKey("pokemon_${pokemon.id}")  // Custom Cache Key
        .diskCacheKey("pokemon_${pokemon.id}")
        .build(),
    contentDescription = pokemon.name,
    modifier = Modifier.size(80.dp),
    contentScale = ContentScale.Fit
)
```

#### 📊 Performance Vorteile

| Feature | Vorteil |
|---------|---------|
| **Memory Cache** | Bilder sofort verfügbar ohne Disk/Network |
| **Disk Cache** | Offline-Verfügbarkeit, schneller als Network |
| **Coroutines** | Nicht-blockierend, UI bleibt responsive |
| **Automatisches Canceling** | Wenn Composable nicht mehr sichtbar |
| **Request Deduplication** | Gleiche URL mehrfach? Nur 1x laden |
| **Bitmap Pooling** | Memory Recycling für bessere Performance |

---

## Folie 15: Listen - RecyclerView vs. LazyColumn
### Der Paradigmenwechsel bei Listen

#### 📊 Der alte Weg: RecyclerView (XML)

```kotlin
// 1. XML Layout für Item (pokemon_item.xml) - ~30 Zeilen
// 2. ViewHolder Klasse
class PokemonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val imageView: ImageView = view.findViewById(R.id.pokemonImage)
    val nameText: TextView = view.findViewById(R.id.pokemonName)
    val idText: TextView = view.findViewById(R.id.pokemonId)

    fun bind(pokemon: Pokemon) {
        nameText.text = pokemon.name
        idText.text = "#${pokemon.id}"
        // Glide/Picasso für Bilder laden
        Glide.with(imageView).load(pokemon.sprites.front_default).into(imageView)
    }
}

// 3. Adapter Klasse - ~50 Zeilen
class PokemonAdapter : RecyclerView.Adapter<PokemonViewHolder>() {
    private var pokemonList = listOf<Pokemon>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.pokemon_item, parent, false)
        return PokemonViewHolder(view)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        holder.bind(pokemonList[position])
    }

    override fun getItemCount() = pokemonList.size

    fun updateData(newList: List<Pokemon>) {
        pokemonList = newList
        notifyDataSetChanged()  // Manuelles Update!
    }
}

// 4. Activity Setup - ~20 Zeilen
val recyclerView = findViewById<RecyclerView>(R.id.pokemonRecyclerView)
val adapter = PokemonAdapter()
recyclerView.adapter = adapter
recyclerView.layoutManager = LinearLayoutManager(this)

// 5. Daten setzen
adapter.updateData(pokemonList)
```

**Gesamt: ~100+ Zeilen Code** 😰

#### ✨ Der neue Weg: LazyColumn (Compose)

```kotlin
// Alles in einer Composable Function!
@Composable
fun PokemonList(
    pokemonList: List<Pokemon>,
    onPokemonClick: (Pokemon) -> Unit
) {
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

**Gesamt: ~15 Zeilen Code** 🎉

#### 📊 Vergleichstabelle

| Aspekt | RecyclerView (XML) | LazyColumn (Compose) | Gewinner |
|--------|-------------------|----------------------|----------|
| **Code-Menge** | ~100+ Zeilen | ~15 Zeilen | 🏆 LazyColumn |
| **Dateien** | 3+ (XML, ViewHolder, Adapter) | 1 (Composable) | 🏆 LazyColumn |
| **Updates** | `notifyDataSetChanged()` manuell | Automatisch bei State-Änderung | 🏆 LazyColumn |
| **Type Safety** | findViewById kann crashen | Compiler-checked | 🏆 LazyColumn |
| **Performance** | View Recycling | Composition Recycling | ⚖️ Gleich |
| **Lernkurve** | Steil (3 Konzepte) | Flach (1 Konzept) | 🏆 LazyColumn |
| **Animations** | ItemAnimator (komplex) | `animateItemPlacement()` | 🏆 LazyColumn |
| **Item Types** | `getItemViewType()` | Einfach verschiedene Composables | 🏆 LazyColumn |

#### 🎯 Warum "Lazy"?

**Lazy = Faul = Nur wenn nötig!**

```
┌─────────────────────────────┐
│  Bildschirm (sichtbar)      │
│  ┌─────────────────────┐    │ ← Item 1 (komponiert)
│  │ Pokemon #001        │    │
│  └─────────────────────┘    │
│  ┌─────────────────────┐    │ ← Item 2 (komponiert)
│  │ Pokemon #002        │    │
│  └─────────────────────┘    │
│  ┌─────────────────────┐    │ ← Item 3 (komponiert)
│  │ Pokemon #003        │    │
│  └─────────────────────┘    │
└─────────────────────────────┘
    Item 4-150: NICHT komponiert! ← Lazy!
```

**Vorteil:**
- Nur ~5-10 Items gleichzeitig im Memory
- 150 Pokemon? Kein Problem!
- 10.000 Items? Auch kein Problem!

---

## Folie 16: LazyColumn im Detail
### Effiziente Listen in Compose

#### 🏗️ Grundstruktur

```kotlin
LazyColumn(
    modifier = Modifier.fillMaxSize(),           // Layout Modifier
    contentPadding = PaddingValues(8.dp),        // Padding um Liste
    verticalArrangement = Arrangement.spacedBy(8.dp),  // Abstand zwischen Items
    horizontalAlignment = Alignment.CenterHorizontally  // Horizontale Ausrichtung
) {
    // Items hier
}
```

#### 📝 Items hinzufügen - Verschiedene Methoden

```kotlin
LazyColumn {
    // 1. Einzelnes Item
    item {
        Text("Header")
    }

    // 2. Liste von Items (häufigster Fall)
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon = pokemon)
    }

    // 3. Liste mit Index
    itemsIndexed(pokemonList) { index, pokemon ->
        Text("${index + 1}. ${pokemon.name}")
    }

    // 4. Mehrere einzelne Items
    item { Text("Item 1") }
    item { Text("Item 2") }
    item { Text("Item 3") }

    // 5. Feste Anzahl (für Performance)
    items(count = 100) { index ->
        Text("Item $index")
    }
}
```

#### 🎯 Projekt-Beispiel: `PokemonListScreen.kt:80-91`

```kotlin
@Composable
fun PokemonList(
    pokemonList: List<Pokemon>,
    onPokemonClick: (Pokemon) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp)    // 8dp Abstand rundum
    ) {
        items(pokemonList) { pokemon ->         // Für jedes Pokemon
            PokemonListItem(
                pokemon = pokemon,
                onClick = { onPokemonClick(pokemon) }
            )
        }
    }
}
```

#### 🔄 Automatisches Recomposition

```kotlin
@Composable
fun PokemonListScreen(viewModel: PokemonListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()  // Beobachtet State

    when (val state = uiState) {
        is PokemonListUiState.Success -> {
            PokemonList(
                pokemonList = state.pokemonList,  // Liste wird übergeben
                onPokemonClick = { /* ... */ }
            )
        }
        // ...
    }
}

// Wenn sich state.pokemonList ändert:
// 1. PokemonList wird neu komponiert
// 2. items() erkennt neue Liste
// 3. Nur neue/geänderte Items werden gerendert
// 4. UI ist automatisch aktuell!
```

#### ⚡ Performance: Lazy Loading in Aktion

```
Schritt 1: Initial Load
┌─────────────────────────────┐
│ Screen (visible)            │
├─────────────────────────────┤
│ [Item 1] Bulbasaur    ✓     │ ← Komponiert
│ [Item 2] Ivysaur      ✓     │ ← Komponiert
│ [Item 3] Venusaur     ✓     │ ← Komponiert
│ [Item 4] Charmander   ✓     │ ← Komponiert
└─────────────────────────────┘
  Item 5-150: Nicht komponiert ← Spart Memory!

Schritt 2: User scrollt nach unten
┌─────────────────────────────┐
│ Screen (visible)            │
├─────────────────────────────┤
│ [Item 3] Venusaur     ✓     │ ← Bleibt
│ [Item 4] Charmander   ✓     │ ← Bleibt
│ [Item 5] Charmeleon   ✓     │ ← NEU komponiert
│ [Item 6] Charizard    ✓     │ ← NEU komponiert
└─────────────────────────────┘
  Item 1-2: Recycelt (wiederverwendbar)
  Item 7-150: Noch nicht komponiert

Schritt 3: User scrollt zurück nach oben
┌─────────────────────────────┐
│ Screen (visible)            │
├─────────────────────────────┤
│ [Item 1] Bulbasaur    ✓     │ ← Aus Recycling wiederverwendet
│ [Item 2] Ivysaur      ✓     │ ← Aus Recycling wiederverwendet
│ [Item 3] Venusaur     ✓     │ ← Bleibt
│ [Item 4] Charmander   ✓     │ ← Bleibt
└─────────────────────────────┘
```

**Memory-Effizienz:**
- Nur ~10 Items gleichzeitig im Memory (sichtbare + Buffer)
- 150 Pokemon? ~10 Items komponiert
- Recycling von Compositions
- Automatisches Cleanup

#### 🎨 ContentPadding vs. Padding

```kotlin
// ContentPadding: Padding INNERHALB der scrollbaren Liste
LazyColumn(
    contentPadding = PaddingValues(8.dp)
) {
    items(pokemonList) { pokemon -> /* ... */ }
}
// Ergebnis: Erstes Item hat 8dp Abstand vom Top
//           Letztes Item hat 8dp Abstand vom Bottom
//           Liste kann komplett durchgescrollt werden

// Padding: Padding AUSSERHALB (nicht scrollbar)
LazyColumn(
    modifier = Modifier.padding(8.dp)
) {
    items(pokemonList) { pokemon -> /* ... */ }
}
// Ergebnis: Liste ist 8dp kleiner
//           Letztes Item "versteckt" unter Bottom
```

#### 🎯 Praktische Patterns

```kotlin
// Pattern 1: Header + Liste
LazyColumn {
    item {
        Text("Pokemon List", style = MaterialTheme.typography.headlineMedium)
    }
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon)
    }
}

// Pattern 2: Loading Footer
LazyColumn {
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon)
    }
    if (isLoadingMore) {
        item {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
    }
}

// Pattern 3: Empty State
LazyColumn {
    if (pokemonList.isEmpty()) {
        item {
            Text("No Pokemon found", modifier = Modifier.padding(32.dp))
        }
    } else {
        items(pokemonList) { pokemon ->
            PokemonListItem(pokemon)
        }
    }
}
```

---

## Folie 17: PokemonListItem - Komplexes Layout
### Card mit Row, Image und Column

#### 🎨 Projekt-Code: `PokemonListScreen.kt:94-138`

```kotlin
@Composable
fun PokemonListItem(
    pokemon: Pokemon,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pokemon Image (links)
            AsyncImage(
                model = pokemon.sprites.front_default,
                contentDescription = pokemon.name,
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(16.dp))
            // Pokemon Info (rechts)
            Column {
                Text(
                    text = pokemon.name.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault())
                        else it.toString()
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "#${pokemon.id.toString().padStart(3, '0')}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
```

#### 🏗️ Layout-Struktur Visualisiert

```
┌─────────────────────────────────────────────────┐
│ Card (elevation = 4.dp)                         │
│ ┌─────────────────────────────────────────────┐ │
│ │ Row (horizontally aligned)                  │ │
│ │                                             │ │
│ │  ┌─────────┐  ←[16dp]→  ┌────────────┐    │ │
│ │  │         │             │  Column    │    │ │
│ │  │  [IMG]  │             │            │    │ │
│ │  │  80x80  │             │  Pikachu   │    │ │
│ │  │   dp    │             │  #025      │    │ │
│ │  │         │             │            │    │ │
│ │  └─────────┘             └────────────┘    │ │
│ │                                             │ │
│ └─────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────┘
 ↑                                               ↑
 8dp padding                                  8dp padding
```

#### 🔍 Komponenten-Breakdown

**1. Card - Material Container**
```kotlin
Card(
    modifier = Modifier
        .fillMaxWidth()           // Volle Breite des Parents
        .padding(8.dp)            // 8dp Außenabstand (zwischen Cards)
        .clickable(onClick),      // Macht Card klickbar
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)  // Schatten
)
```

**2. Row - Horizontales Layout**
```kotlin
Row(
    modifier = Modifier
        .fillMaxWidth()               // Volle Breite der Card
        .padding(16.dp),              // 16dp Innenabstand
    verticalAlignment = Alignment.CenterVertically  // Vertikal zentriert
)
```

**3. AsyncImage - Pokemon Sprite**
```kotlin
AsyncImage(
    model = pokemon.sprites.front_default,  // URL: "https://...25.png"
    contentDescription = pokemon.name,      // "pikachu"
    modifier = Modifier.size(80.dp),        // 80x80 dp
    contentScale = ContentScale.Fit         // Proportional skalieren
)
```

**4. Spacer - Abstand zwischen Elementen**
```kotlin
Spacer(modifier = Modifier.width(16.dp))  // 16dp horizontaler Abstand
```

**5. Column - Vertikales Layout für Text**
```kotlin
Column {
    Text(/* Name */)
    Text(/* ID */)
}
```

#### 🎨 Material Design Elevation

```kotlin
// Card mit Elevation (Schatten)
elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)

// Verschiedene Elevation-Levels:
0.dp  →  Keine Elevation (flach)
2.dp  →  Leichte Elevation
4.dp  →  Standard Elevation (unser Projekt)
8.dp  →  Mittlere Elevation
16.dp →  Starke Elevation

// Material Design 3 nutzt tatsächlich keine echten Schatten mehr,
// sondern Tonal Elevation (Farbveränderung)
```

#### 🖱️ Clickable Ripple Effect

```kotlin
.clickable(onClick = onClick)

// Beim Klicken:
// 1. Ripple-Effekt breitet sich aus (Material Design)
// 2. onClick Lambda wird ausgeführt
// 3. In unserem Fall: Navigation zur Detail-Seite

// Im Parent (PokemonListScreen.kt:87):
onClick = { onPokemonClick(pokemon) }

// Wird weitergeleitet zu Navigation:
onPokemonClick = { pokemon ->
    val route = Screen.PokemonDetail.createRoute(pokemon)
    navController.navigate(route)
}
```

---

## Folie 18: Layout-Container - Column, Row, Box
### Die drei Basis-Layouts

#### 📦 Die drei Grundbausteine

```
┌─────────────────────────────────────────────────┐
│                                                 │
│  COLUMN (Vertikal)   ROW (Horizontal)   BOX    │
│                                                 │
│  ┌──────┐            ┌──────┬──────┐   ┌─────┐ │
│  │  1   │            │  1   │  2   │   │ 1   │ │
│  ├──────┤            └──────┴──────┘   │ 2   │ │
│  │  2   │                               │ 3   │ │
│  ├──────┤                               └─────┘ │
│  │  3   │                               (Stack) │
│  └──────┘                                       │
│                                                 │
└─────────────────────────────────────────────────┘
```

#### 📋 Column - Vertikales Layout

```kotlin
Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,  // Links, Mitte, Rechts
    verticalArrangement = Arrangement.Top                // Wie verteilen?
) {
    Text("Erste Zeile")
    Text("Zweite Zeile")
    Text("Dritte Zeile")
}

// Ergebnis:
// Erste Zeile
// Zweite Zeile
// Dritte Zeile
```

**HorizontalAlignment Optionen:**
```kotlin
Alignment.Start          // Links ausrichten
Alignment.CenterHorizontally  // Zentriert
Alignment.End            // Rechts ausrichten
```

**VerticalArrangement Optionen:**
```kotlin
Arrangement.Top          // Oben beginnen
Arrangement.Center       // Vertikal zentriert
Arrangement.Bottom       // Unten beginnen
Arrangement.SpaceEvenly  // Gleichmäßig verteilt
Arrangement.SpaceBetween // Zwischen Items verteilen
Arrangement.SpaceAround  // Um Items verteilen
Arrangement.spacedBy(8.dp)  // Fester Abstand
```

#### ➡️ Row - Horizontales Layout

```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,      // Top, Mitte, Bottom
    horizontalArrangement = Arrangement.Start            // Wie verteilen?
) {
    Text("Links")
    Text("Mitte")
    Text("Rechts")
}

// Ergebnis:
// Links Mitte Rechts
```

**VerticalAlignment Optionen:**
```kotlin
Alignment.Top            // Oben ausrichten
Alignment.CenterVertically  // Vertikal zentriert
Alignment.Bottom         // Unten ausrichten
```

**HorizontalArrangement Optionen:**
```kotlin
Arrangement.Start        // Links beginnen
Arrangement.Center       // Horizontal zentriert
Arrangement.End          // Rechts beginnen
Arrangement.SpaceEvenly  // Gleichmäßig verteilt
Arrangement.SpaceBetween // Zwischen Items
Arrangement.SpaceAround  // Um Items
Arrangement.spacedBy(8.dp)  // Fester Abstand
```

#### 📦 Box - Stacking Layout

```kotlin
Box(
    modifier = Modifier.size(200.dp)
) {
    // Elemente werden übereinander gestapelt (Z-Order)
    Image(/* Hintergrund */)                    // Unten
    Text("Overlay", modifier = Modifier         // Oben
        .align(Alignment.BottomCenter)
        .background(Color.Black.copy(alpha = 0.5f))
        .padding(8.dp)
    )
}
```

**Alignment in Box:**
```kotlin
Modifier.align(Alignment.TopStart)      // Oben links
Modifier.align(Alignment.TopCenter)     // Oben mitte
Modifier.align(Alignment.TopEnd)        // Oben rechts
Modifier.align(Alignment.CenterStart)   // Mitte links
Modifier.align(Alignment.Center)        // Zentriert
Modifier.align(Alignment.CenterEnd)     // Mitte rechts
Modifier.align(Alignment.BottomStart)   // Unten links
Modifier.align(Alignment.BottomCenter)  // Unten mitte
Modifier.align(Alignment.BottomEnd)     // Unten rechts
```

#### 🎯 Projekt-Beispiele

**1. Detail Screen - Column (Vertikal)**
```kotlin
// PokemonDetailScreen.kt:50-57
Column(
    modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
) {
    Text(/* Name */)
    Text(/* ID */)
    AsyncImage(/* Bild */)
    Card(/* Types */)
    Card(/* Stats */)
    Button(/* Back */)
}
```

**2. List Item - Row (Horizontal)**
```kotlin
// PokemonListScreen.kt:105-136
Row(
    modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    AsyncImage(/* Links: Bild */)
    Spacer(modifier = Modifier.width(16.dp))
    Column {  /* Rechts: Text */
        Text(/* Name */)
        Text(/* ID */)
    }
}
```

**3. Loading State - Box (Stacking)**
```kotlin
// PokemonListScreen.kt:46-71
Box(
    modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
) {
    when (val state = uiState) {
        is Loading -> {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)  // Zentriert
            )
        }
        is Success -> { /* Liste */ }
        is Error -> { /* Fehler zentriert */ }
    }
}
```

#### 🧩 Verschachtelung

```kotlin
// Real-World Pattern: Row mit Columns
Row {
    Column(modifier = Modifier.weight(1f)) {  // Linke Spalte
        Text("Name:")
        Text("Type:")
    }
    Column(modifier = Modifier.weight(1f)) {  // Rechte Spalte
        Text("Pikachu")
        Text("Electric")
    }
}

// Ergebnis:
// Name:    Pikachu
// Type:    Electric
```

---

## Folie 19: Material 3 Components - Card & Scaffold
### Vorgefertigte UI-Komponenten

#### 🎴 Card - Material Container

**Was ist eine Card?**
> Eine Card ist ein Container mit Elevation (Schatten), abgerundeten Ecken und Hintergrund. Ideal für gruppierten Content.

#### 📦 Card Grundlagen

```kotlin
Card(
    modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp),
    elevation = CardDefaults.cardElevation(
        defaultElevation = 4.dp,        // Standard
        pressedElevation = 8.dp,        // Beim Drücken
        focusedElevation = 6.dp,        // Bei Fokus
        hoveredElevation = 6.dp         // Bei Hover (Desktop)
    ),
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ),
    shape = RoundedCornerShape(12.dp)  // Abgerundete Ecken
) {
    // Content hier
    Text("Card Content", modifier = Modifier.padding(16.dp))
}
```

#### 🎯 Card im Projekt - List Item

```kotlin
// PokemonListScreen.kt:98-104
Card(
    modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .clickable(onClick = onClick),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
) {
    Row(modifier = Modifier.padding(16.dp)) {
        // Pokemon Image + Text
    }
}
```

#### 🎯 Card im Projekt - Detail Screen

```kotlin
// PokemonDetailScreen.kt:91-114 (Types Card)
Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Types",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = pokemon.types.joinToString(", ") { /* ... */ },
            fontSize = 16.sp
        )
    }
}
```

#### 🏗️ Scaffold - App Layout Template

**Was ist Scaffold?**
> Scaffold ist ein Layout-Template für ganze Screens mit TopAppBar, BottomBar, FAB, etc.

```kotlin
Scaffold(
    topBar = { /* TopAppBar */ },
    bottomBar = { /* Navigation Bar */ },
    floatingActionButton = { /* FAB */ },
    snackbarHost = { /* Snackbar */ }
) { paddingValues ->
    // Content mit paddingValues
    Column(modifier = Modifier.padding(paddingValues)) {
        // Dein Content
    }
}
```

#### 🎯 Scaffold im Projekt

```kotlin
// PokemonListScreen.kt:35-72
Scaffold(
    topBar = {
        TopAppBar(
            title = { Text("Pokedex") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
) { paddingValues ->
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)  // ← WICHTIG! Sonst wird Content von TopAppBar überdeckt
    ) {
        when (val state = uiState) {
            is Loading -> CircularProgressIndicator(/* ... */)
            is Success -> PokemonList(/* ... */)
            is Error -> ErrorMessage(/* ... */)
        }
    }
}
```

#### ⚠️ WICHTIG: paddingValues verwenden!

```kotlin
// ❌ FALSCH: paddingValues ignoriert
Scaffold(topBar = { TopAppBar(/* ... */) }) { paddingValues ->
    Column {  // paddingValues nicht verwendet!
        Text("Content")  // Wird von TopAppBar überdeckt!
    }
}

// ✅ RICHTIG: paddingValues angewendet
Scaffold(topBar = { TopAppBar(/* ... */) }) { paddingValues ->
    Column(modifier = Modifier.padding(paddingValues)) {
        Text("Content")  // Korrekt positioniert
    }
}
```

#### 🎨 TopAppBar Varianten

```kotlin
// Small TopAppBar (Standard)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopAppBar() {
    TopAppBar(
        title = { Text("Title") },
        navigationIcon = {
            IconButton(onClick = { /* ... */ }) {
                Icon(Icons.Default.Menu, contentDescription = "Menu")
            }
        },
        actions = {
            IconButton(onClick = { /* ... */ }) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
            IconButton(onClick = { /* ... */ }) {
                Icon(Icons.Default.MoreVert, contentDescription = "More")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}
```

#### 🎯 Detail Screen mit Navigation Icon

```kotlin
// PokemonDetailScreen.kt:30-48
Scaffold(
    topBar = {
        TopAppBar(
            title = { Text("Pokemon Details") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
) { paddingValues ->
    // Content
}
```

---

## Folie 20: Spacing & Alignment
### Abstände und Ausrichtung meistern

#### 📏 Padding - Innenabstand

```kotlin
// Gleicher Abstand auf allen Seiten
Modifier.padding(16.dp)

// Horizontal & Vertikal unterschiedlich
Modifier.padding(horizontal = 16.dp, vertical = 8.dp)

// Alle Seiten individuell
Modifier.padding(
    start = 8.dp,    // Links (oder rechts bei RTL)
    top = 4.dp,
    end = 8.dp,      // Rechts (oder links bei RTL)
    bottom = 4.dp
)

// Verkettung für "Padding im Padding"
Modifier
    .padding(16.dp)          // Äußeres Padding
    .background(Color.Red)
    .padding(8.dp)           // Inneres Padding
```

#### 🎯 Padding im Projekt

```kotlin
// 1. Scaffold Padding (PokemonListScreen.kt:48-49)
modifier = Modifier
    .fillMaxSize()
    .padding(paddingValues)  // Von Scaffold (TopAppBar Space)

// 2. Card Padding (PokemonListScreen.kt:100-101)
modifier = Modifier
    .fillMaxWidth()
    .padding(8.dp)           // Abstand zwischen Cards

// 3. Content Padding (PokemonListScreen.kt:106-108)
modifier = Modifier
    .fillMaxWidth()
    .padding(16.dp)          // Abstand innerhalb der Card
```

#### ⬜ Spacer - Abstand zwischen Elementen

```kotlin
// Vertikaler Spacer (in Column)
Column {
    Text("Erste Zeile")
    Spacer(modifier = Modifier.height(16.dp))  // 16dp Abstand
    Text("Zweite Zeile")
}

// Horizontaler Spacer (in Row)
Row {
    Text("Links")
    Spacer(modifier = Modifier.width(16.dp))   // 16dp Abstand
    Text("Rechts")
}

// Flexibler Spacer (nimmt verfügbaren Platz)
Row {
    Text("Links")
    Spacer(modifier = Modifier.weight(1f))     // Alle verbleibende Breite
    Text("Rechts")  // Wird nach rechts gedrückt
}
```

#### 🎯 Spacer im Projekt

```kotlin
// PokemonListScreen.kt:119
Spacer(modifier = Modifier.width(16.dp))  // Zwischen Bild und Text

// PokemonDetailScreen.kt:68, 78, 88, etc.
Spacer(modifier = Modifier.height(8.dp))   // Zwischen Elementen
Spacer(modifier = Modifier.height(16.dp))
Spacer(modifier = Modifier.height(24.dp))  // Größere Abstände für Sections
```

#### 🎨 Arrangement - Verteilung in Column/Row

```kotlin
// SpaceBetween: Erster oben, letzter unten, Rest verteilt
Column(
    verticalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxHeight()
) {
    Text("Oben")
    Text("Mitte")
    Text("Unten")
}

// Ergebnis:
// Oben
//
//     Mitte
//
//            Unten

// SpaceEvenly: Alle gleichmäßig verteilt
Row(
    horizontalArrangement = Arrangement.SpaceEvenly,
    modifier = Modifier.fillMaxWidth()
) {
    Text("1")
    Text("2")
    Text("3")
}

// Ergebnis:
//    1      2      3

// spacedBy: Fester Abstand zwischen allen
Column(
    verticalArrangement = Arrangement.spacedBy(8.dp)
) {
    Text("A")
    Text("B")
    Text("C")
}

// Ergebnis:
// A
//   [8dp]
// B
//   [8dp]
// C
```

#### 🎯 Arrangement im Projekt

```kotlin
// PokemonDetailScreen.kt:134-169 (Physical Stats)
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceEvenly  // Gleichmäßig verteilt
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f)
    ) {
        Text("Height")
        Text("${pokemon.height / 10.0} m")
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f)
    ) {
        Text("Weight")
        Text("${pokemon.weight / 10.0} kg")
    }
}
```

#### ⚖️ Weight - Proportionale Größen

```kotlin
// Gleichmäßige Verteilung
Row(modifier = Modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier
            .weight(1f)              // 50% Breite
            .background(Color.Red)
    )
    Box(
        modifier = Modifier
            .weight(1f)              // 50% Breite
            .background(Color.Blue)
    )
}

// Unterschiedliche Proportionen
Row(modifier = Modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier
            .weight(2f)              // 66% Breite (2/3)
            .background(Color.Red)
    )
    Box(
        modifier = Modifier
            .weight(1f)              // 33% Breite (1/3)
            .background(Color.Blue)
    )
}
```

#### 📐 ContentPadding bei LazyColumn

```kotlin
LazyColumn(
    contentPadding = PaddingValues(
        start = 16.dp,
        top = 8.dp,
        end = 16.dp,
        bottom = 8.dp
    )
) {
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon)
    }
}

// Ergebnis:
// [8dp top padding]
// [16dp] Pokemon #001 [16dp]
// [16dp] Pokemon #002 [16dp]
// [16dp] Pokemon #003 [16dp]
// [8dp bottom padding]
```

---

## Folie 21: PokemonDetailScreen - Komplexes Layout
### Alle Konzepte zusammen

#### 🏗️ Gesamtstruktur

```kotlin
Scaffold(topBar = { TopAppBar }) { paddingValues →
    Column(scrollable) {
        Text(name)           ← Typography
        Text(id)             ← String Formatting
        AsyncImage(sprite)   ← Image Loading
        Card {               ← Material Component
            Column {
                Text(types)  ← List Formatting
            }
        }
        Card {
            Column {
                Row {        ← Layout Container
                    Column(weight) { Text(height) }
                    Column(weight) { Text(weight) }
                }
            }
        }
        Button(back)
    }
}
```

#### 📱 Vollständiger Code-Walkthrough

```kotlin
// PokemonDetailScreen.kt:24-184
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    pokemon: Pokemon,
    onBackClick: () -> Unit
) {
    // 1. SCAFFOLD - App-Layout
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pokemon Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->

        // 2. SCROLLABLE COLUMN - Hauptcontainer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)              // Scaffold Padding
                .verticalScroll(rememberScrollState()) // Scrollbar!
                .padding(16.dp),                     // Content Padding
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 3. POKEMON NAME
            Text(
                text = pokemon.name.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault())
                    else it.toString()
                },
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 4. POKEMON ID
            Text(
                text = "#${pokemon.id.toString().padStart(3, '0')}",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 5. POKEMON IMAGE
            AsyncImage(
                model = pokemon.sprites.front_default,
                contentDescription = pokemon.name,
                modifier = Modifier.size(200.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 6. TYPES CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Types",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = pokemon.types.joinToString(", ") { typeSlot →
                            typeSlot.type.name.replaceFirstChar {
                                if (it.isLowerCase()) it.titlecase(Locale.getDefault())
                                else it.toString()
                            }
                        },
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7. PHYSICAL STATS CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Physical Stats",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // ROW mit zwei gleichgroßen Columns
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Height Column
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Height",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pokemon.height / 10.0} m",
                                fontSize = 18.sp
                            )
                        }

                        // Weight Column
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Weight",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pokemon.weight / 10.0} kg",
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 8. BACK BUTTON
            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to List")
            }
        }
    }
}
```

#### 🎯 Verwendete Konzepte

| Konzept | Zeile | Was wird gemacht |
|---------|-------|------------------|
| **Scaffold** | 30 | App-Layout mit TopAppBar |
| **Column** | 50 | Vertikales Haupt-Layout |
| **verticalScroll** | 54 | Scrollbar aktivieren |
| **Alignment** | 56 | Horizontal zentrieren |
| **Typography** | 63 | Große Überschrift (32sp) |
| **String Formatting** | 60-62 | Kapitalisierung |
| **String Formatting** | 72 | Padding mit Nullen |
| **AsyncImage** | 81-86 | Bild von URL laden |
| **Card** | 91 | Material Container |
| **MaterialTheme** | 102 | Theme-aware Farbe |
| **joinToString** | 106 | Liste formatieren |
| **Row** | 134 | Horizontales Layout |
| **Arrangement** | 136 | SpaceEvenly Verteilung |
| **weight** | 141, 157 | Gleichmäßige Breite (50/50) |
| **Spacer** | 68, 78, etc. | Abstände zwischen Elementen |

---

## Folie 22: Error Handling & Loading States
### UI States in Aktion

#### 🔄 Die drei UI States

```kotlin
sealed class PokemonListUiState {
    object Loading : PokemonListUiState()
    data class Success(val pokemonList: List<Pokemon>) : PokemonListUiState()
    data class Error(val message: String) : PokemonListUiState()
}
```

#### ⏳ Loading State - CircularProgressIndicator

```kotlin
// PokemonListScreen.kt:52-56
is PokemonListUiState.Loading -> {
    CircularProgressIndicator(
        modifier = Modifier.align(Alignment.Center)
    )
}
```

**CircularProgressIndicator Optionen:**
```kotlin
CircularProgressIndicator(
    modifier = Modifier.size(64.dp),
    color = MaterialTheme.colorScheme.primary,
    strokeWidth = 4.dp
)

// Oder Determinate (mit Progress):
CircularProgressIndicator(
    progress = 0.75f,  // 75%
    modifier = Modifier.size(64.dp)
)
```

#### ✅ Success State - PokemonList

```kotlin
// PokemonListScreen.kt:57-62
is PokemonListUiState.Success -> {
    PokemonList(
        pokemonList = state.pokemonList,
        onPokemonClick = onPokemonClick
    )
}
```

#### ❌ Error State - ErrorMessage

```kotlin
// PokemonListScreen.kt:63-69
is PokemonListUiState.Error -> {
    ErrorMessage(
        message = state.message,
        onRetry = { viewModel.retry() },
        modifier = Modifier.align(Alignment.Center)
    )
}
```

#### 🔴 ErrorMessage Composable

```kotlin
// PokemonListScreen.kt:140-160
@Composable
fun ErrorMessage(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,      // Rote Error-Farbe
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
```

#### 🎨 MaterialTheme Error Colors

```kotlin
// Error Color (rot)
color = MaterialTheme.colorScheme.error

// Auf Error Color (meist weiß)
color = MaterialTheme.colorScheme.onError

// Error Container (helles rot)
color = MaterialTheme.colorScheme.errorContainer

// On Error Container (dunkles rot)
color = MaterialTheme.colorScheme.onErrorContainer
```

#### 🔄 Kompletter State Flow

```
ViewModel
    ↓
_uiState.value = Loading
    ↓
UI: CircularProgressIndicator
    ↓
API Call erfolgt
    ↓
Erfolg?
  ↓ Ja                     ↓ Nein
  ↓                        ↓
_uiState.value = Success   _uiState.value = Error
  ↓                        ↓
UI: PokemonList            UI: ErrorMessage
                             ↓
                          User klickt "Retry"
                             ↓
                          viewModel.retry()
                             ↓
                          → Zurück zu Start
```

---

## Folie 23: Praktisches Beispiel - Live Code
### Von Daten zu UI

#### 📦 Datenfluss im Projekt

```kotlin
// 1. DATEN KOMMEN VOM API (model/Pokemon.kt)
data class Pokemon(
    val id: Int,              // 25
    val name: String,         // "pikachu"
    val height: Int,          // 4 (Dezimeter)
    val weight: Int,          // 60 (Hektogramm)
    val sprites: Sprites,     // URLs zu Bildern
    val types: List<TypeSlot> // ["electric"]
)

// 2. VIEWMODEL LÄDT DATEN (viewmodel/PokemonListViewModel.kt)
apiService.getPokemonList(limit = 150, offset = 0).enqueue { response ->
    val pokemonList = response.body()!!.results
    _uiState.value = PokemonListUiState.Success(pokemonList)
}

// 3. UI BEOBACHTET STATE (ui/screen/PokemonListScreen.kt)
val uiState by viewModel.uiState.collectAsState()

when (val state = uiState) {
    is Success -> PokemonList(state.pokemonList, ...)
}

// 4. LISTE WIRD GERENDERT
LazyColumn {
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon)  // Für jedes Pokemon
    }
}

// 5. ITEM ZEIGT DATEN
@Composable
fun PokemonListItem(pokemon: Pokemon) {
    Card {
        Row {
            AsyncImage(pokemon.sprites.front_default)  // Bild
            Column {
                Text(pokemon.name)  // "Pikachu"
                Text("#${pokemon.id}")  // "#025"
            }
        }
    }
}
```

#### 🎯 Transformation der Rohdaten

```kotlin
// Rohdaten vom API:
{
    "id": 25,
    "name": "pikachu",
    "height": 4,
    "weight": 60,
    "sprites": {
        "front_default": "https://...25.png"
    },
    "types": [
        {"type": {"name": "electric"}}
    ]
}

// Darstellung in UI:
┌─────────────────────────────┐
│  [🖼️ Pikachu Sprite]        │
│                              │
│  Pikachu                     │  ← name.capitalize()
│  #025                        │  ← id.padStart(3, '0')
│                              │
│  Type: Electric              │  ← types[0].capitalize()
│  Height: 0.4 m               │  ← height / 10.0
│  Weight: 6.0 kg              │  ← weight / 10.0
└─────────────────────────────┘
```

---

## Folie 24: Performance-Tipps
### Optimierung in Compose

#### ⚡ Performance Best Practices

**1. LazyColumn statt Column mit Scroll**
```kotlin
// ❌ SCHLECHT: Alle Items werden sofort komponiert
Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
    pokemonList.forEach { pokemon ->
        PokemonListItem(pokemon)  // Alle 150 Items!
    }
}

// ✅ GUT: Nur sichtbare Items
LazyColumn {
    items(pokemonList) { pokemon ->
        PokemonListItem(pokemon)  // Nur ~10 Items gleichzeitig
    }
}
```

**2. remember für teure Berechnungen**
```kotlin
// ❌ SCHLECHT: Bei jeder Recomposition neu berechnet
@Composable
fun ExpensiveList(items: List<Int>) {
    val sorted = items.sortedDescending()  // Jedes Mal neu sortiert!
    LazyColumn {
        items(sorted) { Text("$it") }
    }
}

// ✅ GUT: Nur bei items-Änderung neu berechnen
@Composable
fun ExpensiveList(items: List<Int>) {
    val sorted = remember(items) {
        items.sortedDescending()  // Nur wenn items sich ändert
    }
    LazyColumn {
        items(sorted) { Text("$it") }
    }
}
```

**3. Stable Collections verwenden**
```kotlin
// ✅ GUT: Immutable List (Compose erkennt Änderungen effizient)
@Composable
fun PokemonList(pokemonList: List<Pokemon>) { /* ... */ }

// ⚠️ VORSICHT: Mutable List (kann zu unnötigen Recompositions führen)
@Composable
fun PokemonList(pokemonList: MutableList<Pokemon>) { /* ... */ }
```

**4. Schlüssel für items() bei dynamischen Listen**
```kotlin
// Mit keys: Compose weiß welches Item welches ist
LazyColumn {
    items(
        items = pokemonList,
        key = { pokemon -> pokemon.id }  // Eindeutiger Key
    ) { pokemon ->
        PokemonListItem(pokemon)
    }
}
```

#### 📊 Performance im Projekt

**Gut gemacht:**
- ✅ LazyColumn statt Column mit forEach
- ✅ AsyncImage mit automatischem Caching
- ✅ Immutable Data Classes (Pokemon)
- ✅ StateFlow für reaktive Updates

**Könnte verbessert werden:**
- ⚠️ Items ohne Keys (bei Sortierung/Filterung könnte es Probleme geben)
- ⚠️ String-Formatierung bei jeder Recomposition (könnte mit remember optimiert werden)

---

## Folie 25: Compose vs XML - Praktischer Vergleich
### Gleiche Funktion, völlig anderer Code

#### 📱 Aufgabe: Liste mit Pokemon anzeigen

**XML/RecyclerView Approach:**

**1. XML Layout für Item (pokemon_item.xml):**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="8dp"
    app:cardElevation="4dp"
    app:cardCornerRadius="8dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="16dp">

        <ImageView
            android:id="@+id/pokemonImage"
            android:layout_width="80dp"
            android:layout_height="80dp"
            android:contentDescription="Pokemon" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="16dp"
            android:orientation="vertical">

            <TextView
                android:id="@+id/pokemonName"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="20sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/pokemonId"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="14sp" />
        </LinearLayout>
    </LinearLayout>
</androidx.cardview.widget.CardView>
```

**2. ViewHolder (PokemonViewHolder.kt):**
```kotlin
class PokemonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val imageView: ImageView = view.findViewById(R.id.pokemonImage)
    private val nameText: TextView = view.findViewById(R.id.pokemonName)
    private val idText: TextView = view.findViewById(R.id.pokemonId)

    fun bind(pokemon: Pokemon, onClickListener: (Pokemon) -> Unit) {
        nameText.text = pokemon.name.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }
        idText.text = "#${pokemon.id.toString().padStart(3, '0')}"

        Glide.with(imageView.context)
            .load(pokemon.sprites.front_default)
            .into(imageView)

        itemView.setOnClickListener { onClickListener(pokemon) }
    }
}
```

**3. Adapter (PokemonAdapter.kt):**
```kotlin
class PokemonAdapter(
    private val onPokemonClick: (Pokemon) -> Unit
) : RecyclerView.Adapter<PokemonViewHolder>() {

    private var pokemonList = listOf<Pokemon>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.pokemon_item, parent, false)
        return PokemonViewHolder(view)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        holder.bind(pokemonList[position], onPokemonClick)
    }

    override fun getItemCount() = pokemonList.size

    fun updateData(newList: List<Pokemon>) {
        pokemonList = newList
        notifyDataSetChanged()
    }
}
```

**4. Activity Setup (MainActivity.kt):**
```kotlin
class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PokemonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        adapter = PokemonAdapter { pokemon ->
            // Handle click
        }

        recyclerView = findViewById(R.id.pokemonRecyclerView)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Load data
        viewModel.pokemonList.observe(this) { pokemonList ->
            adapter.updateData(pokemonList)
        }
    }
}
```

**Gesamt: ~150 Zeilen Code über 4+ Dateien**

---

**Compose Approach:**

```kotlin
// 1. List Composable (ALLES in einer Datei!)
@Composable
fun PokemonList(
    pokemonList: List<Pokemon>,
    onPokemonClick: (Pokemon) -> Unit
) {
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

// 2. Item Composable
@Composable
fun PokemonListItem(pokemon: Pokemon, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = pokemon.sprites.front_default,
                contentDescription = pokemon.name,
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = pokemon.name.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault())
                        else it.toString()
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "#${pokemon.id.toString().padStart(3, '0')}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 3. Screen mit State
@Composable
fun PokemonListScreen(
    onPokemonClick: (Pokemon) -> Unit,
    viewModel: PokemonListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is Success -> PokemonList(state.pokemonList, onPokemonClick)
        is Loading -> CircularProgressIndicator()
        is Error -> ErrorMessage(state.message, { viewModel.retry() })
    }
}
```

**Gesamt: ~80 Zeilen Code in 1 Datei**

#### 📊 Vergleich

| Aspekt | XML/RecyclerView | Compose | Ersparnis |
|--------|-----------------|---------|-----------|
| **Zeilen Code** | ~150 | ~80 | **47% weniger** |
| **Dateien** | 4+ (XML, VH, Adapter, Activity) | 1 | **75% weniger** |
| **Konzepte** | ViewHolder, Adapter, LayoutManager | Composable Functions | **Einfacher** |
| **Updates** | `notifyDataSetChanged()` manuell | Automatisch | **Reaktiv** |
| **Type Safety** | findViewById crasht bei falschem ID | Compiler-geprüft | **Sicherer** |

---

## Folie 26: Häufige Fehler & Lösungen
### Troubleshooting Guide

#### ❌ Fehler 1: Content von TopAppBar überdeckt

```kotlin
// ❌ FALSCH
Scaffold(topBar = { TopAppBar(/* ... */) }) { paddingValues ->
    Column {  // paddingValues ignoriert!
        Text("Content")  // Wird von TopAppBar überdeckt!
    }
}

// ✅ RICHTIG
Scaffold(topBar = { TopAppBar(/* ... */) }) { paddingValues ->
    Column(modifier = Modifier.padding(paddingValues)) {
        Text("Content")  // Korrekt positioniert
    }
}
```

#### ❌ Fehler 2: Modifier-Reihenfolge falsch

```kotlin
// ❌ FALSCH: Padding nach Clickable
Modifier
    .clickable { /* ... */ }
    .padding(16.dp)
// Ergebnis: Klickbare Fläche ist größer als sichtbarer Bereich

// ✅ RICHTIG: Padding vor Clickable
Modifier
    .padding(16.dp)
    .clickable { /* ... */ }
// Ergebnis: Nur sichtbarer Bereich ist klickbar
```

#### ❌ Fehler 3: remember vergessen bei State

```kotlin
// ❌ FALSCH: State geht bei Recomposition verloren
@Composable
fun Counter() {
    var count = 0  // Wird bei jeder Recomposition zurückgesetzt!
    Button(onClick = { count++ }) {
        Text("Count: $count")
    }
}

// ✅ RICHTIG: Mit remember
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }
    Button(onClick = { count++ }) {
        Text("Count: $count")
    }
}
```

#### ❌ Fehler 4: Column statt LazyColumn für lange Listen

```kotlin
// ❌ SCHLECHT: Performance-Problem bei vielen Items
Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
    pokemonList.forEach { pokemon ->  // Alle 150 Items sofort!
        PokemonListItem(pokemon)
    }
}

// ✅ GUT: LazyColumn
LazyColumn {
    items(pokemonList) { pokemon ->  // Nur sichtbare Items
        PokemonListItem(pokemon)
    }
}
```

#### ❌ Fehler 5: Vergessen @Composable Annotation

```kotlin
// ❌ FALSCH: Compiler Error
fun MyText() {
    Text("Hello")  // Error: @Composable invocations can only happen...
}

// ✅ RICHTIG
@Composable
fun MyText() {
    Text("Hello")
}
```

---

## Folie 27: Best Practices Zusammenfassung
### Dos and Don'ts

#### ✅ DO - Best Practices

1. **Verwende LazyColumn für Listen**
   ```kotlin
   LazyColumn { items(list) { item -> /* ... */ } }
   ```

2. **Padding von Scaffold beachten**
   ```kotlin
   Scaffold(topBar = { /* ... */ }) { paddingValues ->
       Content(modifier = Modifier.padding(paddingValues))
   }
   ```

3. **MaterialTheme für Farben verwenden**
   ```kotlin
   color = MaterialTheme.colorScheme.primary
   style = MaterialTheme.typography.bodyLarge
   ```

4. **Composables klein und wiederverwendbar halten**
   ```kotlin
   @Composable fun PokemonImage(url: String) { /* ... */ }
   @Composable fun PokemonName(name: String) { /* ... */ }
   ```

5. **State hoisting anwenden**
   ```kotlin
   // State im Parent, Callback im Child
   @Composable
   fun Parent() {
       var state by remember { mutableStateOf(0) }
       Child(value = state, onValueChange = { state = it })
   }
   ```

#### ❌ DON'T - Anti-Patterns

1. **Nicht forEach mit Column für lange Listen**
   ```kotlin
   // ❌ list.forEach { Item(it) }
   // ✅ LazyColumn { items(list) { Item(it) } }
   ```

2. **Nicht hardcoded Farben verwenden**
   ```kotlin
   // ❌ color = Color.Red
   // ✅ color = MaterialTheme.colorScheme.error
   ```

3. **Nicht unnötige Recompositions auslösen**
   ```kotlin
   // ❌ var state = mutableStateOf(0)
   // ✅ var state by remember { mutableStateOf(0) }
   ```

4. **Nicht zu große Composables**
   ```kotlin
   // ❌ Eine 500-Zeilen Composable
   // ✅ Mehrere kleine, fokussierte Composables
   ```

5. **Nicht Side-Effects außerhalb von LaunchedEffect**
   ```kotlin
   // ❌ viewModel.loadData() direkt im Composable Body
   // ✅ LaunchedEffect(Unit) { viewModel.loadData() }
   ```

---

## Folie 28: Teil 2 Zusammenfassung & Ausblick
### Was haben wir gelernt?

#### ✅ Kernkonzepte aus Teil 2

**📝 TEXT**
- Text Composable mit verschiedenen Parametern
- Material 3 Typography System
- String-Formatierung (replaceFirstChar, padStart, joinToString)
- Theme-aware Colors

**📜 LISTEN**
- LazyColumn statt RecyclerView
- items() Funktion für dynamische Listen
- Lazy Loading Prinzip (nur sichtbare Items)
- 90% weniger Code als RecyclerView

**🖼️ BILDER**
- AsyncImage von Coil Library
- Automatisches Caching (Memory + Disk)
- ContentScale für Aspect Ratio
- Netzwerk-Bilder ohne Boilerplate

**🎨 LAYOUT**
- Column, Row, Box als Basis-Container
- Modifiers für Styling (padding, size, background, etc.)
- Material Components (Card, Scaffold, TopAppBar)
- Spacing mit Spacer und Arrangement

#### 🎯 Praktische Fähigkeiten

Sie können jetzt:
- ✅ Pokemon-Liste mit 150 Items effizient darstellen
- ✅ Bilder von URLs laden und cachen
- ✅ Text mit Material Typography stylen
- ✅ Komplexe Layouts mit Column/Row/Box bauen
- ✅ Cards und Scaffold für Material Design nutzen
- ✅ Modifiers für Layout und Styling einsetzen

#### 📊 Code-Vergleich Recap

| Aufgabe | XML/RecyclerView | Compose | Ersparnis |
|---------|-----------------|---------|-----------|
| Liste mit Items | ~150 Zeilen, 4 Dateien | ~80 Zeilen, 1 Datei | 47% Code, 75% Dateien |
| Bild laden | Glide Setup (20+ Zeilen) | AsyncImage (5 Zeilen) | 75% weniger |
| Text stylen | XML + findViewById | Text() mit Params | 90% weniger |

#### 🔗 Verbindung zu Teil 3

**Als Nächstes: Lifecycle & State Management**
- Wie werden diese UIs reaktiv?
- Was passiert bei Recomposition?
- Wie überleben Daten Configuration Changes?
- StateFlow, remember, collectAsState im Detail

**Preview:**
```kotlin
// In Teil 3 lernen wir:
val uiState by viewModel.uiState.collectAsState()  // ← Das!

when (val state = uiState) {  // ← Und das!
    is Loading -> CircularProgressIndicator()
    is Success -> PokemonList(state.pokemonList)
    is Error -> ErrorMessage(state.message)
}
```

#### 💡 Wichtigste Erkenntnisse

1. **Compose ist deklarativ** - Beschreibe WAS, nicht WIE
2. **Compose ist type-safe** - Compiler hilft dir
3. **Compose ist effizient** - LazyColumn = nur sichtbare Items
4. **Compose ist einfacher** - 90% weniger Code als XML
5. **Compose ist modern** - Best Practices von Google

---

## 🎓 Dozenten-Notizen für Teil 2

### ⏱️ Timing (25 Minuten)

- Folien 9-10: **2 Min** (Überblick, Text Basics)
- Folien 11-13: **3 Min** (Typography, String Formatting, Modifiers)
- Folien 14: **2 Min** (AsyncImage/Coil)
- Folien 15-17: **5 Min** (LazyColumn vs RecyclerView, Details, PokemonListItem)
- Folien 18-20: **4 Min** (Column/Row/Box, Material Components, Spacing)
- Folie 21: **3 Min** (PokemonDetailScreen Walkthrough)
- Folien 22-24: **3 Min** (Error Handling, Praktisches Beispiel, Performance)
- Folien 25-28: **3 Min** (Vergleich, Fehler, Best Practices, Zusammenfassung)

### 💡 Präsentations-Tipps

**Folie 15-16 (LazyColumn):**
- Zeige BEIDE Ansätze (XML RecyclerView UND LazyColumn)
- Betone die Code-Reduktion (150 → 15 Zeilen)
- Live-Demo: Scroll in App → nur sichtbare Items werden komponiert

**Folie 17 (PokemonListItem):**
- Code Step-by-Step durchgehen
- Am Whiteboard: Layout-Struktur zeichnen (Card → Row → Image + Column)
- Hot Reload: Ändere Padding live → Effekt zeigen

**Folie 21 (DetailScreen):**
- Screen im Emulator zeigen
- Jede Section einzeln highlighten: Name → Bild → Types → Stats
- Code parallel zur UI zeigen

**Folie 25 (Vergleich):**
- Sehr wichtig! Zeit nehmen!
- XML Code links am Screen, Compose rechts
- Studenten sollen die Komplexität SEHEN

### 🎤 Interaktive Elemente

**Demo nach Folie 17:**
> Live-Demo: "Schauen wir uns die App an. Ich scrolle jetzt durch die Liste..."
> → In Android Studio: Breakpoint in PokemonListItem setzen
> → Zeigen: Nur beim Scrollen werden neue Items komponiert

**Quiz nach Folie 20:**
> "Frage: Was passiert wenn ich Modifier.padding(16.dp).background(Color.Red) verwende?"
> A) Rote Fläche mit transparentem Rand
> B) Rote Fläche ohne Rand ✅
> C) Transparente Fläche mit rotem Rand
> D) Compiler Error

**Hands-On nach Folie 24:**
> "Aufgabe: Ändert die Farbe der Pokemon-Card in eurem Code. Nutzt MaterialTheme.colorScheme!"

### ⚠️ Häufige Fragen

**F: "Ist LazyColumn wirklich schneller als RecyclerView?"**
A: Performance ist ähnlich (beide nutzen Recycling). Aber: LazyColumn ist viel einfacher zu benutzen und weniger fehleranfällig.

**F: "Kann ich Glide statt Coil verwenden?"**
A: Ja, aber Coil ist speziell für Compose entwickelt und nutzt Coroutines. Glide braucht einen Adapter. Empfehlung: Coil.

**F: "Wann sollte ich Column statt LazyColumn verwenden?"**
A: Column für wenige Items (< 20), die alle gleichzeitig sichtbar sein sollen. LazyColumn für lange Listen.

**F: "Muss ich alle MaterialTheme Farben verwenden?"**
A: Nicht zwingend, aber sehr empfohlen. Automatische Dark Mode Unterstützung + konsistentes Design.

### 🎬 DEMO-CHECKPOINT (nach Teil 2)

**Live-Demo (5 Minuten):**
1. **PokemonListScreen öffnen** → LazyColumn Code zeigen
2. **Hot Reload Demo:**
   - Ändere `padding(8.dp)` zu `padding(16.dp)`
   - Speichern → App aktualisiert sich SOFORT
3. **AsyncImage:**
   - Internet ausschalten
   - App neu starten → Bilder aus Cache!
4. **Layout Inspector:**
   - Tools → Layout Inspector starten
   - Zeige Compose-Baum (Column → Row → Image/Text)
5. **Performance:**
   - Profiler öffnen → Memory Usage zeigen
   - Scrolle durch Liste → Memory bleibt stabil

**Übergang zu Teil 3:**
> "Wir haben jetzt gesehen WIE wir UI bauen. Aber WIE werden diese UIs reaktiv? Das ist State Management - unser nächstes Thema!"

---

**Ende Teil 2** 🎉
