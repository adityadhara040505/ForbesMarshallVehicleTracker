# 🔑 FIX: Getting Your Google Maps API Key

## Why Map Is Not Showing
The map won't display without a valid Google Maps API key. The app is working correctly - it just needs the real API key!

## Quick Steps to Get Your API Key

### 1. Go to Google Cloud Console
```
https://console.cloud.google.com/
```

### 2. Create a New Project (if you don't have one)
- Click project dropdown
- Click "NEW PROJECT"
- Enter name: "ForbesMarshallVehicleTracker"
- Click CREATE

### 3. Enable Google Maps SDK
- In search bar, type: "Maps SDK for Android"
- Click "Maps SDK for Android"
- Click "ENABLE"
- Wait for it to enable (shows green checkmark)

### 4. Create API Key
- Go to "Credentials" (left sidebar)
- Click "+ CREATE CREDENTIALS"
- Select "API Key"
- Copy your API key (looks like: AIzaSy... with random characters)

### 5. Add to Your Project
Edit: `app/src/main/res/values/google_maps_api.xml`

Replace:
```xml
<string name="google_maps_key">AIzaSyDummyKeyForTesting_Replace_With_Your_Real_Key</string>
```

With your actual key:
```xml
<string name="google_maps_key">AIzaSy_YOUR_ACTUAL_KEY_HERE_with_long_string</string>
```

### 6. Rebuild and Run
```bash
./gradlew clean
./gradlew assembleDebug
./gradlew installDebug
```

### 7. Test
- Run app
- Select destination
- Tap "Show Route 🗺️"
- Map should now load! ✅

---

## Optional: Restrict Your API Key (Recommended)

1. Go back to Google Cloud Console
2. In Credentials, click your API key
3. Under "Application restrictions", select "Android apps"
4. Add your app's package name: `com.example.forbesmarshallvehicletracker`
5. Add your app's SHA-1 fingerprint

To get SHA-1 fingerprint, run:
```bash
./gradlew signingReport
```

Look for "SHA1:" line.

---

## That's It!

Once you add your real API key, the map will display perfectly with:
- 📍 Current location marker
- 🎯 Destination marker
- 🔵 Blue route line
- Auto-zoom to fit both

**The app is working correctly - it just needs the API key!** 🚀

