# Pokedex XML - Educational Android App

A simple Pokedex app demonstrating the traditional Android development approach using XML layouts and multiple Activities. This project is designed for students learning Android development fundamentals.

## Project Overview

This app fetches Pokemon data from [PokeAPI](https://pokeapi.co) and displays it in two screens:
1. **Overview Screen (MainActivity)** - Shows a list of Pokemon with their images and IDs
2. **Detail Screen (DetailActivity)** - Shows detailed information about a selected Pokemon

## Key Learning Concepts

### 1. XML Layouts (Traditional Approach)

This project uses XML layouts instead of modern approaches like Jetpack Compose:

- **activity_main.xml** - Main screen with RecyclerView
- **activity_detail.xml** - Detail screen with ScrollView
- **item_pokemon.xml** - RecyclerView item layout using MaterialCardView

### 2. Multiple Activities

The app demonstrates navigation between Activities:
- `MainActivity` displays the Pokemon list
- `DetailActivity` shows Pokemon details
- Data is passed between Activities using `Intent` extras
- Back navigation is configured in AndroidManifest.xml

### 3. RecyclerView Pattern

Learn the traditional RecyclerView implementation:
- **Adapter** (`PokemonAdapter.kt`) - Binds data to views
- **ViewHolder** - Holds view references for performance
- **LayoutManager** - LinearLayoutManager for vertical scrolling

### 4. findViewById Pattern

All Activities use `findViewById()` to access views from XML layouts:

```kotlin
// Traditional approach (NOT ViewBinding or Compose)
pokemonRecyclerView = findViewById(R.id.pokemonRecyclerView)
progressBar = findViewById(R.id.progressBar)
```

### 5. Networking with Retrofit

API calls to PokeAPI using Retrofit:
- `PokeApiService.kt` - Defines API endpoints
- Asynchronous calls using `enqueue()` with `Callback`
- Handles success and error cases

### 6. Image Loading with Glide

Loading Pokemon images from URLs:
```kotlin
Glide.with(context)
    .load(imageUrl)
    .placeholder(R.drawable.ic_launcher_foreground)
    .into(imageView)
```

## Project Structure

```
app/src/main/
├── java/de/patrickwire/myapplication/pokedexxml/
│   ├── MainActivity.kt              # Main screen with Pokemon list
│   ├── DetailActivity.kt            # Detail screen for selected Pokemon
│   ├── adapter/
│   │   └── PokemonAdapter.kt        # RecyclerView adapter
│   ├── api/
│   │   └── PokeApiService.kt        # Retrofit API service
│   └── model/
│       └── Pokemon.kt               # Data models
└── res/
    ├── layout/
    │   ├── activity_main.xml        # Main screen layout
    │   ├── activity_detail.xml      # Detail screen layout
    │   └── item_pokemon.xml         # RecyclerView item layout
    └── values/
        ├── colors.xml               # Color definitions
        ├── strings.xml              # String resources
        └── themes.xml               # App theme
```

## Dependencies

- **AndroidX Core KTX** - Kotlin extensions
- **AppCompat** - Backward compatibility
- **Material Components** - Material Design 3 UI components
- **Retrofit** - HTTP client for API calls
- **Gson** - JSON parsing
- **OkHttp** - HTTP networking
- **Glide** - Image loading and caching

## Building and Running

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Run the app on an emulator or physical device (min SDK 30)
4. The app will fetch the first 20 Pokemon from PokeAPI

## Key Android Concepts Demonstrated

1. **Activity Lifecycle** - onCreate(), proper initialization
2. **Intent System** - Passing data between Activities
3. **RecyclerView** - Efficient list display
4. **XML Layouts** - UI design with constraints and linear layouts
5. **Resource Management** - Strings, colors, drawables
6. **Network Permissions** - Internet permission in AndroidManifest
7. **Asynchronous Programming** - Callbacks for network operations
8. **Material Design** - Using Material Components

## Educational Notes

### Why This Approach?

This project intentionally uses the "old" approach to teach fundamentals:

- **XML layouts** help understand view hierarchy and attributes
- **findViewById** shows explicit view access (before ViewBinding)
- **Multiple Activities** demonstrate classic Android navigation
- **Callbacks** teach asynchronous programming basics

### Modern Alternatives

After learning these concepts, students should explore:
- **ViewBinding** - Type-safe view access (replaces findViewById)
- **Jetpack Compose** - Modern declarative UI
- **Single Activity + Fragments** - Modern navigation pattern
- **Coroutines** - Modern async programming (replaces callbacks)
- **ViewModel + LiveData** - Architecture components

## API Information

This app uses the [PokeAPI](https://pokeapi.co/):
- **List endpoint**: `https://pokeapi.co/api/v2/pokemon?limit=20`
- **Detail endpoint**: `https://pokeapi.co/api/v2/pokemon/{id}`

## License

This educational project is provided as-is for learning purposes.

## Tips for Students

1. **Explore XML Layouts** - Open layout files in Design and Code view
2. **Debug with Logcat** - Add `Log.d()` statements to track execution
3. **Experiment** - Try changing layouts, colors, and data displays
4. **Read Comments** - Code comments explain key concepts
5. **Break Things** - Remove code to understand what each part does

## Possible Extensions

Practice by adding these features:
- Search functionality
- Favorites system (save to SharedPreferences)
- Pagination (load more Pokemon)
- Different Pokemon types filtering
- Cache images and data locally
- Add more Pokemon stats (abilities, moves)
