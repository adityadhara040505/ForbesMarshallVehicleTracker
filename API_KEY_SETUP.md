# 🔑 Google Maps API Key Setup Guide

## Step-by-Step Instructions

### 1. Create Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Click on the project dropdown at the top
3. Click "NEW PROJECT"
4. Enter project name: "ForbesMarshallVehicleTracker"
5. Click "CREATE"

### 2. Enable Google Maps SDK

1. In Google Cloud Console, search for "Maps SDK for Android"
2. Click on "Maps SDK for Android"
3. Click "ENABLE"
4. Wait for the API to be enabled (shows green checkmark)

### 3. Create API Key

1. Go to **Credentials** section (left sidebar)
2. Click **+ CREATE CREDENTIALS**
3. Choose **API Key**
4. Your API key is displayed - copy it
5. (Optional) Click on the key to restrict it:
   - Choose "Android" as application type
   - Add your app's fingerprint for security

### 4. Get Your App's SHA-1 Fingerprint

From Android Studio terminal:
```bash
# On macOS/Linux:
./gradlew signingReport

# On Windows:
gradlew.bat signingReport
```

Look for the line with "SHA1:" - copy that value.

### 5. Add Key to Your Project

Create file: **app/src/main/res/values/google_maps_api.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="google_maps_key">YOUR_API_KEY_HERE</string>
</resources>
```

Replace `YOUR_API_KEY_HERE` with your actual API key from step 3.

### 6. Update AndroidManifest.xml

In **app/src/main/AndroidManifest.xml**, find and update:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="@string/google_maps_key" />
```

## ⚡ Quick Test Build

```bash
# Clean build
./gradlew clean

# Build and run
./gradlew installDebug
```

## ❓ Troubleshooting

### Map shows gray tiles or "Maps API error"
- Verify API key is correct
- Check SHA-1 fingerprint matches
- Wait 5-10 minutes for API to activate
- Restart app

### "Not authorized. Please check your key"
- API key is invalid or inactive
- Try generating a new key
- Verify Maps SDK is enabled

### App crashes on map screen
- Ensure location permissions are granted
- Check Google Play Services is installed
- Verify gradle build was successful

## 🔒 Security Best Practices

1. **Don't commit API key to git**
   - Add to .gitignore: `app/src/main/res/values/google_maps_api.xml`
   - Or use local.properties approach

2. **Restrict API Key**
   - Application restrictions: Android
   - Add package name: `com.example.forbesmarshallvehicletracker`
   - Add SHA-1 fingerprint from signingReport

3. **For Production**
   - Use signing key fingerprint, not debug
   - Enable API restrictions
   - Monitor usage in Google Cloud Console

## 📝 Example Configuration

Here's a complete example setup:

**app/src/main/res/values/google_maps_api.xml:**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Replace with your actual API key -->
    <string name="google_maps_key">AIzaSyDPLpKhZs9S7QxmCy0Zph2DPB4U9tNxJ8A</string>
</resources>
```

**app/src/main/AndroidManifest.xml:**
```xml
<application
    ...
    <meta-data
        android:name="com.google.android.geo.API_KEY"
        android:value="@string/google_maps_key" />
    ...
</application>
```

## ✅ Verification Checklist

- [ ] Created Google Cloud Project
- [ ] Enabled Maps SDK for Android
- [ ] Generated API Key
- [ ] Created google_maps_api.xml file
- [ ] Added API key to xml file
- [ ] Updated AndroidManifest.xml
- [ ] gradle sync successful
- [ ] Build successful (./gradlew assembleDebug)
- [ ] App installs (./gradlew installDebug)
- [ ] Map loads with markers and route

## 🎉 You're Ready!

Once you complete these steps, the app will:
1. Load the Google Map
2. Display your current location
3. Show the selected destination
4. Draw a blue route between them
5. Auto-zoom to show both points

Happy tracking! 🚗📍

