# How to Run the Pokedex App

## Quick Start

1. **Open Project**
   - Open Android Studio
   - File -> Open -> Select this folder

2. **Wait for Gradle Sync**
   - Android Studio will automatically sync dependencies
   - Wait for "Gradle sync finished" message

3. **Start Emulator or Connect Device**
   - Use Android 11+ (API 30+)
   - Ensure internet connection is enabled

4. **Run the App**
   - Click the green "Run" button (or press Shift+F10)
   - Select your device/emulator
   - App will install and launch

5. **Open Logcat**
   - View -> Tool Windows -> Logcat
   - Filter by: "MainActivity"
   - Watch the logs to see Pokemon loading

## What Should Happen

1. **App Launch**: You see "Pokedex" title at the top
2. **Loading**: A progress spinner appears
3. **Loading Pokemon**: (Check Logcat - you'll see Pokemon being loaded)
4. **Success**: Toast message "Loaded 20 Pokemon!" appears
5. **Display**: List of 20 Pokemon with images and names
6. **Tap Pokemon**: Opens detail screen with more info

## If No Pokemon Show Up

### Quick Check
Open **Logcat** and look for:
- ✅ "Starting to load Pokemon from API..." - Good start
- ✅ "Received response: 200" - API connected
- ✅ "Pokemon list received: 20 Pokemon" - List loaded
- ✅ "All Pokemon loaded: 20 total" - Details loaded
- ✅ "Adapter set with 20 items" - Should be visible now

### Quick Fix #1: Use Test Version

Test with hardcoded data to verify UI works:

1. Open `app/src/main/AndroidManifest.xml`
2. Find line 19: `<activity android:name=".MainActivity"`
3. Change to: `<activity android:name=".MainActivityTest"`
4. Run again

If 5 Pokemon show up now, the issue is with network/API calls.

### Quick Fix #2: Check Internet

- Emulator: Open Chrome browser in emulator, try browsing
- Device: Ensure WiFi/data is enabled

### Quick Fix #3: Test API Manually

Open terminal and run:
```bash
curl "https://pokeapi.co/api/v2/pokemon?limit=5"
```

Should return JSON with Pokemon names.

## Build from Command Line

```bash
# Clean and build
./gradlew clean assembleDebug

# Install on connected device
./gradlew installDebug

# Run tests
./gradlew test
```

## Project Structure

```
MainActivity.kt           - Main list screen
DetailActivity.kt         - Pokemon detail screen
MainActivityTest.kt       - Test version with hardcoded data
PokemonAdapter.kt         - RecyclerView adapter
PokeApiService.kt         - API interface
Pokemon.kt                - Data models

activity_main.xml         - Main screen layout
activity_detail.xml       - Detail screen layout
item_pokemon.xml          - List item layout
```

## Educational Value

This app demonstrates:
- ✅ XML layouts (traditional approach)
- ✅ Multiple Activities navigation
- ✅ RecyclerView with Adapter
- ✅ findViewById() view access
- ✅ Retrofit API calls
- ✅ Callbacks for async operations
- ✅ Intent-based data passing
- ✅ Material Design components
- ✅ Image loading with Glide

## For Students

### To Experiment

1. **Change number of Pokemon**: In MainActivity.kt line 64, change `limit = 20` to `limit = 50`
2. **Change starting point**: Add `offset = 20` to load different Pokemon
3. **Modify layouts**: Edit XML files to change colors, sizes, etc.
4. **Add features**: Try adding search, favorites, or filtering

### To Learn

1. **Read the code comments** - Explains each step
2. **Check Logcat** - See the app flow in real-time
3. **Use debugger** - Set breakpoints to step through code
4. **Modify and rebuild** - Learn by doing!

## Need Help?

1. Check **TROUBLESHOOTING.md** for detailed debug steps
2. Check **DEBUG_STEPS.md** for systematic debugging
3. Check **TESTING.md** for testing guide
4. Review Logcat output for errors

## Success Criteria

- [ ] App launches without crashing
- [ ] "Pokedex" title appears
- [ ] Progress bar shows during loading
- [ ] Toast "Loaded 20 Pokemon!" appears
- [ ] 20 Pokemon display with images
- [ ] Tapping Pokemon shows detail screen
- [ ] Detail shows image, types, height, weight
- [ ] Back button returns to list

If all checked, the app is working perfectly!
