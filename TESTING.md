# Testing Guide for Pokedex XML App

## Testing the App

### 1. Running the App

1. Open the project in Android Studio
2. Connect an Android device or start an emulator (Android 11+, API level 30+)
3. Click "Run" or press Shift+F10
4. The app should launch and display the Pokedex title

### 2. Expected Behavior

#### Main Screen (MainActivity)
- **Loading State**: You should see a progress bar while Pokemon data is loading
- **Pokemon List**: After loading, you should see 20 Pokemon displayed in a scrollable list
- **Each Item Shows**:
  - Pokemon image (sprite)
  - Pokemon name (capitalized, e.g., "Bulbasaur")
  - Pokemon ID (with leading zeros, e.g., "#001")

#### Detail Screen (DetailActivity)
- **Navigation**: Tap any Pokemon in the list
- **Detail View Shows**:
  - Large Pokemon sprite
  - Pokemon name (large, colored)
  - Pokemon ID
  - Types (e.g., "Grass, Poison")
  - Height in meters
  - Weight in kilograms
  - "Back to List" button

### 3. Debugging with Logcat

If the list doesn't appear, check the Android Studio Logcat for debugging information:

```
Filter by: MainActivity
```

Look for these log messages:
- `Starting to load Pokemon from API...` - API call started
- `Received response: 200` - Successful API response
- `Pokemon list received: 20 Pokemon` - List endpoint successful
- `Fetching details for 20 Pokemon` - Starting to load details
- `Loaded Pokemon: bulbasaur (1)` - Individual Pokemon loaded
- `All Pokemon loaded: 20 total` - All data loaded
- `Displaying 20 Pokemon in RecyclerView` - Showing the list

### 4. Common Issues and Solutions

#### Issue: No Pokemon displayed

**Possible Causes:**
1. **No Internet Connection**
   - Solution: Check device/emulator internet connection
   - Error in Logcat: `Network error: ...`

2. **API Rate Limiting**
   - Solution: Wait a few moments and try again
   - PokeAPI is free but has rate limits

3. **Incorrect API Response**
   - Solution: Check Logcat for HTTP error codes
   - Look for: `Failed to load Pokemon list: [code]`

4. **Missing Internet Permission**
   - Solution: Verify AndroidManifest.xml includes:
     ```xml
     <uses-permission android:name="android.permission.INTERNET" />
     ```

#### Issue: Images not loading

**Possible Causes:**
1. **Glide library issue**
   - Solution: Check Gradle sync completed successfully
   - Verify dependency in build.gradle.kts

2. **Network Security Config**
   - Solution: Verify network_security_config.xml exists
   - Check AndroidManifest references it

#### Issue: App crashes on Pokemon tap

**Possible Causes:**
1. **Serialization issue**
   - Solution: Verify Pokemon model implements Serializable
   - Check all nested classes also implement Serializable

2. **Intent extras issue**
   - Solution: Check DetailActivity reads "pokemon" extra correctly

### 5. API Endpoint Testing

You can test the PokeAPI endpoints directly:

#### List Endpoint
```
URL: https://pokeapi.co/api/v2/pokemon?limit=20&offset=0
Method: GET
Expected: JSON with results array containing 20 Pokemon
```

#### Detail Endpoint
```
URL: https://pokeapi.co/api/v2/pokemon/1
Method: GET
Expected: JSON with Pokemon details for Bulbasaur
```

Test in browser or with curl:
```bash
curl https://pokeapi.co/api/v2/pokemon?limit=20
curl https://pokeapi.co/api/v2/pokemon/1
```

### 6. Manual Testing Checklist

- [ ] App launches without crashing
- [ ] Progress bar appears during loading
- [ ] 20 Pokemon display in the list
- [ ] Each Pokemon has image, name, and ID
- [ ] Tapping a Pokemon navigates to detail screen
- [ ] Detail screen shows all Pokemon information
- [ ] Images load correctly
- [ ] "Back to List" button returns to main screen
- [ ] Back button (system) works from detail screen
- [ ] App handles orientation changes gracefully

### 7. Performance Testing

- **Initial Load Time**: Should take 2-5 seconds depending on network
- **Scroll Performance**: Should be smooth (60fps)
- **Memory Usage**: Should be reasonable (~50-100MB)
- **Image Caching**: Images should load faster on second view

### 8. Student Exercise: Modify and Test

Try these modifications to understand the code:

1. **Change the number of Pokemon**:
   - In `MainActivity.kt`, line 64, change `limit = 20` to `limit = 50`
   - Rebuild and test

2. **Change pagination**:
   - Add `offset = 20` parameter to load Pokemon #21-40
   - See different Pokemon in the list

3. **Add error handling UI**:
   - Create a TextView to show error messages
   - Display it when network fails

4. **Add pull-to-refresh**:
   - Implement SwipeRefreshLayout
   - Reload Pokemon on swipe down

## Educational Notes

This app demonstrates:
- **REST API consumption** with Retrofit
- **Asynchronous network calls** with callbacks
- **RecyclerView** for efficient list display
- **Intent-based navigation** between Activities
- **XML layouts** for UI design
- **Material Design** principles
- **Image loading** with Glide
- **Data serialization** for passing objects between Activities

## Next Steps

After testing, students should:
1. Review the code structure
2. Understand the data flow from API to UI
3. Experiment with modifications
4. Try adding new features
5. Learn about modern alternatives (Compose, ViewBinding, etc.)
