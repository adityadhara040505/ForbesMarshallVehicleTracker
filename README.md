# ForbesMarshallVehicleTracker

An accessible Android application for vehicle tracking designed for uneducated users. The app provides an easy-to-use interface with large buttons, dropdown destination selection, and real-time map display with route visualization.

## Features

✅ **Simple UI Design**
- Large, easy-to-tap buttons with emoji icons
- Intuitive dropdown destination selection
- Clear visual hierarchy with color-coded sections

✅ **Destination Selection**
- Pre-loaded Pune destinations with precise coordinates
- 15+ landmark locations including:
  - Dagdu Sheth Halwai
  - VIT Pune (Bibwewadi)
  - Aga Khan Palace
  - Shaniwarwada Fort
  - Osho Ashram
  - Koregaon Park
  - And more...

✅ **Real-time Tracking**
- Start/Stop tracking with location permission handling
- Current location detection using FusedLocationProviderClient
- Route visualization on interactive Google Map

✅ **Map Features**
- Full Google Maps integration
- Current location marker (You are here 📍)
- Destination marker (Your destination 🎯)
- Blue polyline route between current and destination
- Auto-zoom to fit both points with padding
- My Location button for re-centering

## Setup Instructions

### 1. Get Google Maps API Key

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project
3. Enable Google Maps SDK for Android
4. Create an API key for Android
5. Note your API key

### 2. Add API Key to Project

Create a file `app/src/main/res/values/google_maps_api.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="google_maps_key">YOUR_API_KEY_HERE</string>
</resources>
```

Replace `YOUR_API_KEY_HERE` with your actual API key.

### 3. Update Manifest

The app already has location permissions configured. Update the meta-data in `app/src/main/AndroidManifest.xml` to reference the string resource:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="@string/google_maps_key" />
```

## Build & Run

### From Android Studio
1. Open the project in Android Studio
2. Click **Run** (▶️) or press `Shift + F10`
3. Select a device or emulator with Google Play Services

### From Terminal
```bash
# Build APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

## Project Structure

```
app/src/main/
├── java/com/example/forbesmarshallvehicletracker/
│   ├── MainActivity.kt              # Main screen with destination selection
│   ├── MapActivity.kt               # Map and route display
│   └── DestinationsData.kt          # Pre-loaded Pune destinations
├── res/
│   ├── layout/
│   │   ├── activity_main.xml        # Main UI with dropdown
│   │   └── activity_map.xml         # Map display layout
│   └── values/
│       └── strings.xml              # String resources
└── AndroidManifest.xml              # App permissions & configuration
```

## Permissions Required

- `ACCESS_FINE_LOCATION` - For accurate GPS tracking
- `ACCESS_COARSE_LOCATION` - Fallback for less accurate location

The app requests these permissions at runtime for Android 6.0+.

## Current Implementation

### Destination Format
Destinations are stored with precise coordinates for high accuracy:

```kotlin
data class Destination(
    val name: String,
    val latLng: LatLng
)
```

Example:
```kotlin
Destination("Dagdu Sheth Halwai", LatLng(18.5204, 73.8567))
```

### Route Display
- Straight polyline route (geodesic line)
- Blue color with 5px width
- Auto-zoom to fit both start and destination
- Works without internet for basic marker display

## Future Enhancements

1. **Real Driving Routes** - Integrate Google Directions API for turn-by-turn navigation
2. **Continuous Tracking** - Implement foreground service for background location updates
3. **Voice Commands** - Add voice-to-speech for even simpler interaction
4. **Trip History** - Store and display past trips
5. **Multiple Users** - User profile support
6. **Emergency Features** - Quick SOS button

## Troubleshooting

### Map Not Loading
- Ensure Google Maps API key is correctly added
- Check if Google Play Services is installed on device
- Verify location permissions are granted

### Location Not Updating
- Ensure GPS is enabled on device
- Try restarting the app
- Check if fine location permission is granted

### Destination Not Found
- Ensure destination coordinates are correct in DestinationsData.kt
- Check Geocoder availability on device

## Dependencies

- **Android SDK**: API 21+
- **Google Maps SDK**: 19.2.0
- **Google Location Services**: 21.3.0
- **AndroidX**: Latest stable versions

## Accessibility Features

✨ Large buttons (100-120dp height)
✨ Big text (20-32sp)
✨ Emoji icons for quick recognition
✨ High contrast colors (#2196F3, #FF6F00, #388E3C)
✨ Simple dropdown for destination selection
✨ Clear Toast messages for user feedback

## Notes

- The app uses last known location for speed
- For continuous/accurate tracking during movement, consider implementing LocationRequest with LocationCallback
- Add API key restrictions in Google Cloud Console for production security
- Consider adding background location tracking (requires additional permissions and UI explanation)

---

**Developer**: Vehicle Tracking Team  
**Last Updated**: Nov 2025  
**License**: MIT
