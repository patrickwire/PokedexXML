# Create New Android Emulator

## Step-by-Step Guide

### 1. Open AVD Manager

**In Android Studio:**
- Click **Tools** → **AVD Manager**
- Or click the **Device Manager** icon in the toolbar (phone with Android logo)

### 2. Create Virtual Device

1. Click **"Create Virtual Device"** button (bottom left or center)

### 3. Select Hardware

**Recommended devices:**
- **Pixel 3a** (good balance, official Google device)
- **Pixel 5** (modern, good performance)
- **Pixel 6** (latest features)

**Selection:**
1. Category: **Phone**
2. Select **Pixel 3a** from the list
3. Click **Next**

### 4. Select System Image

**Recommended:**
- **API Level 34** (Android 14) - Most stable
- **API Level 33** (Android 13) - Also very stable
- **API Level 30** (Android 11) - Your current min SDK

**Selection:**
1. Click the **"Recommended"** tab
2. Find **"UpsideDownCake"** (API 34) or **"Tiramisu"** (API 33)
3. If not downloaded, click **"Download"** link next to it
   - Wait for download (500-800 MB)
4. Select the downloaded image
5. Click **Next**

### 5. Configure AVD

**Settings:**
- **AVD Name:** `Pixel_3a_API_34_Clean` (or similar)
- **Startup orientation:** Portrait
- **Graphics:** Automatic (or Hardware - GLES 2.0)

**Advanced Settings** (click "Show Advanced Settings"):
- **RAM:** 2048 MB (or higher if you have 16GB+ RAM)
- **Internal Storage:** 2048 MB
- **SD Card:** 512 MB (optional)

**Important Network Settings:**
- Ensure **"Enable Device Frame"** is checked (aesthetic)
- **Boot option:** Cold Boot (ensures fresh start)

6. Click **"Finish"**

### 6. Start the New Emulator

1. In AVD Manager, find your new emulator
2. Click the **Play (▶)** button in the Actions column
3. Wait for boot (30 seconds - 2 minutes first time)
4. You'll see the Android home screen

### 7. Verify Emulator is Ready

**Check:**
- Home screen appears
- Can swipe up for app drawer
- No error messages

### 8. Close Old Emulators

**To avoid conflicts:**
1. In AVD Manager, find running emulators
2. Click the **Stop (■)** button for old ones
3. Or just close their windows

## Run Your App on New Emulator

### 1. Select New Device

**In Android Studio:**
- Look at the top toolbar
- Click the **device dropdown** (next to Run button)
- Select your new emulator: `Pixel_3a_API_34_Clean`

### 2. Run the App

- Click the **Run (▶)** button (green play icon)
- Or press **Shift + F10**

### 3. Wait for Installation

- App will install (5-15 seconds)
- App will launch automatically

### 4. Check DNS is Working

**You should see:**
- Progress bar appears briefly
- Toast message: **"Loaded 20 Pokemon!"**
- **Real Pokemon images loading!** 🎉
- List of 20 Pokemon with actual sprites

## Verify Images Loaded

**Check Logcat:**
1. Open Logcat (View → Tool Windows → Logcat)
2. Filter by "PokemonAdapter"
3. You should see:
   ```
   D/PokemonAdapter: Loading image for bulbasaur: https://...
   ```
4. **No "Unable to resolve host" errors!**

## If DNS Still Doesn't Work

### Quick Test in Emulator:

1. Open **Chrome** browser in the emulator
2. Navigate to: `https://pokeapi.co`
3. **Should load!** If it does, DNS is working

### If Chrome works but app doesn't:

- Clean and rebuild: `./gradlew clean build`
- Restart Android Studio
- Uninstall and reinstall app

## Switch to Real API (Optional)

Currently using test version. To switch to real API:

1. Edit: `app/src/main/AndroidManifest.xml`
2. Line 23: Change from:
   ```xml
   android:name=".MainActivityTest"
   ```
   To:
   ```xml
   android:name=".MainActivity"
   ```
3. Rebuild and run
4. Will load 20 Pokemon from PokeAPI!

## Troubleshooting

### Emulator Won't Start
- **Solution:** Close all emulators, restart Android Studio
- Check: Ensure virtualization is enabled in BIOS

### Emulator is Slow
- **Solution:** Increase RAM in AVD settings
- Use: Hardware graphics (not Software)
- Close: Other heavy applications

### "INSTALL_FAILED" Error
- **Solution:**
  ```bash
  adb uninstall de.patrickwire.myapplication.pokedexxml
  ```
- Then run again

### Still No Images
- Try: API Level 34 instead of 30
- Try: Different device model (Pixel 5)
- Last resort: Use physical device

## Expected Result

✅ App launches
✅ Shows "Loaded 20 Pokemon!" toast
✅ **Real Pokemon images visible**
✅ Smooth scrolling
✅ Tap Pokemon → Detail screen with image
✅ Back button works

## Success!

If you see actual Bulbasaur, Charmander, etc. images instead of Pokeballs:
- **DNS is fixed!** 🎉
- Emulator networking is healthy
- App is production-ready
- Ready for teaching!

## Next Steps

Once working:
1. Test navigation thoroughly
2. Try different Pokemon
3. Test back button from details
4. Show students the working app!

---

**Need help?** Check the logs or try a different API level/device combo.
