# 🏗️ Architecture & Data Flow

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     ForbesMarshallVehicleTracker             │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              MainActivity (Main Screen)              │  │
│  ├──────────────────────────────────────────────────────┤  │
│  │ • Header: "🚗 Vehicle Tracker" (Blue)               │  │
│  │ • Spinner: 15 Pre-loaded Pune Destinations          │  │
│  │ • Button: "Start Tracking 🚗" (Green, 120dp)        │  │
│  │ • Button: "Show Route 🗺️" (Orange, 100dp)          │  │
│  │                                                      │  │
│  │ → Sends destination coordinates via Intent          │  │
│  └──────────────────────────────────────────────────────┘  │
│                           ↓                                  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              MapActivity (Map Screen)                │  │
│  ├──────────────────────────────────────────────────────┤  │
│  │ • Google Maps Fragment                              │  │
│  │ • Current Location (FusedLocationProviderClient)    │  │
│  │ • Destination Marker (from Intent)                  │  │
│  │ • Blue Polyline Route                               │  │
│  │ • CardView: Destination Display                     │  │
│  │                                                      │  │
│  │ → Gets current location from device                 │  │
│  │ → Draws route between points                        │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow Diagram

```
┌────────────────────────────────────────────────────────────────┐
│                    START: App Launches                         │
└────────────────────────────────────────────────────────────────┘
                              ↓
                    ┌─────────────────┐
                    │ Load MainActivity│
                    └─────────────────┘
                              ↓
        ┌─────────────────────────────────────────┐
        │ Initialize Spinner with 15 Destinations │
        │ (from DestinationsData.kt)              │
        └─────────────────────────────────────────┘
                              ↓
            ┌──────────────────────────────┐
            │ User Selects Destination     │
            │ (e.g., Dagdu Sheth Halwai)  │
            └──────────────────────────────┘
                              ↓
           ┌────────────────────────────────┐
      ┌────┤ User Taps "Show Route" Button │
      │    └────────────────────────────────┘
      │                   ↓
      │    ┌──────────────────────────────┐
      │    │ Validate Selection           │
      │    │ (Show error if not selected) │
      │    └──────────────────────────────┘
      │                   ↓
      │    ┌──────────────────────────────────┐
      │    │ Create Intent to MapActivity     │
      │    │ Pass:                            │
      │    │  - dest_lat (Double)             │
      │    │  - dest_lng (Double)             │
      │    │  - dest_name (String)            │
      │    └──────────────────────────────────┘
      │                   ↓
      │    ┌──────────────────────────────────┐
      │    │ Start MapActivity                │
      │    └──────────────────────────────────┘
      │                   ↓
      │    ┌──────────────────────────────────┐
      │    │ MapActivity onCreate()           │
      │    │ Extract Intent Data              │
      │    │ Initialize Map Fragment          │
      │    └──────────────────────────────────┘
      │                   ↓
      │    ┌──────────────────────────────────┐
      │    │ onMapReady() Called              │
      │    └──────────────────────────────────┘
      │                   ↓
      │    ┌──────────────────────────────────┐
      │    │ Check Location Permission       │
      │    └──────────────────────────────────┘
      │         ↙                    ↖
   NO │   ┌──────────────┐      ┌──────────────┐
      │   │ Request Perm │      │ Continue     │ YES
      │   └──────────────┘      └──────────────┘
      │         ↓                      ↓
      │    ┌──────────────┐      ┌─────────────────────┐
      │    │ Get Callback │      │ Enable My Location  │
      │    └──────────────┘      │ Call FusedLocation  │
      │         ↓                │ getLastLocation()   │
      │    ┌──────────────┐      └─────────────────────┘
      │    │ onPermResult │             ↓
      │    └──────────────┘      ┌─────────────────────┐
      │         ↓                │ Get Current LatLng  │
      │    ┌──────────────┐      └─────────────────────┘
      └────┤ Re-call     │             ↓
           │ onMapReady  │      ┌─────────────────────────┐
           └──────────────┘      │ Add Markers:           │
                                 │  1. Current Location   │
                                 │  2. Destination        │
                                 └─────────────────────────┘
                                         ↓
                                 ┌─────────────────────────┐
                                 │ Draw Blue Polyline      │
                                 │ (Current → Destination)│
                                 └─────────────────────────┘
                                         ↓
                                 ┌─────────────────────────┐
                                 │ Create LatLngBounds     │
                                 │ Include both points     │
                                 └─────────────────────────┘
                                         ↓
                                 ┌─────────────────────────┐
                                 │ Animate Camera          │
                                 │ (Auto-zoom + padding)   │
                                 └─────────────────────────┘
                                         ↓
                                 ┌─────────────────────────┐
                                 │ Map Fully Loaded        │
                                 │ User can interact       │
                                 │ with map controls       │
                                 └─────────────────────────┘
```

## Class Structure

```
MainActivity
├── onCreate()
│   ├── Initialize UI views
│   ├── Setup Spinner adapter
│   └── Setup button listeners
├── Spinner ItemSelectedListener
│   └── Store selected destination
└── Button Click Listeners
    ├── Start Tracking (check permission)
    └── Show Route (validate & launch MapActivity)

MapActivity
├── onCreate()
│   ├── Extract Intent data
│   └── Get map fragment
├── onMapReady()
│   ├── Check location permission
│   ├── Get current location
│   ├── Add markers
│   ├── Draw polyline
│   └── Auto-zoom camera
└── onRequestPermissionsResult()
    └── Re-call onMapReady() if granted

DestinationsData (Object)
└── puneDestinations: List<Destination>
    └── 15 Destination instances

Destination (Data Class)
├── name: String
└── latLng: LatLng
```

## Permissions Flow

```
User Taps "Start Tracking"
        ↓
Check if Permission Granted
        ↓
    ┌───┴───┐
    │       │
   YES     NO
    │       │
    │   Show Permission Dialog
    │       │
    │   User Allows/Denies
    │       │
    │   onRequestPermissionsResult()
    │       │
    ├───────┘
    │
    ↓
Permission Granted ✓
Show Toast: "Tracking started"
Enable location features
```

## Intent Data Transfer

```
MainActivity                          MapActivity
─────────────────────────────────────────────────

Select: Destination
Store: dest_lat, dest_lng, dest_name
                    │
                    ↓ Intent
            ┌───────────────┐
            │ Create Intent │
            │ putExtra(...)│
            └───────────────┘
                    ↓
            startActivity(intent)
                    │
                    ↓
            └────────────────────┐
                                 │
                          getDoubleExtra()
                          getStringExtra()
                                 │
                                 ↓
                            destLatLng
                            destName
                                 │
                                 ↓
                        Draw on Map
```

## Location Service Flow

```
MapActivity onMapReady()
        ↓
FusedLocationProviderClient
        ↓
  lastLocation (async)
        ↓
    ┌───┴───┐
    │       │
  Found   Not Found
    │       │
    │   Show Toast
    │   Center on Destination
    │       │
    └───┬───┘
        ↓
   Current LatLng
        ↓
  Add Current Marker
  Add Destination Marker
  Draw Polyline
  Auto-zoom Camera
```

## Map Rendering Flow

```
Step 1: Markers
┌──────────────────┐
│  📍 You are here │  ← Current location marker
│                  │
│                  │
│      🎯 Dest.   │  ← Destination marker
└──────────────────┘

Step 2: Polyline
┌──────────────────┐
│  📍──────────────┤
│   \             │
│    \            │
│     \           │
│      🎯         │  ← Blue geodesic line
└──────────────────┘

Step 3: Auto-Zoom
┌──────────────────┐
│  📍              │
│                  │  ← Padded bounds to fit both
│                  │
│      🎯          │
└──────────────────┘
   Camera animates to fit
```

## Error Handling Flow

```
Any Error Occurs
        ↓
   ┌────┴────┐
   │          │
Location  Geocoding  Permission
 Error     Error      Error
   │          │          │
   ↓          ↓          ↓
Toast     Toast      Dialog
Message   Message    & Toast
   │          │          │
   └────┬─────┴──────────┘
        ↓
User sees feedback
Can retry action
```

---

## Summary of Interactions

1. **Initialization**: App loads, UI ready, 15 destinations loaded
2. **Selection**: User picks destination from dropdown
3. **Tracking**: User taps Start (permission check)
4. **Route Display**: User taps Show Route
5. **Intent Transfer**: Current activity → Map activity
6. **Location Fetch**: Get current GPS location
7. **Map Draw**: Render markers, polyline, camera zoom
8. **Navigation**: User interacts with map, can go back

All operations are asynchronous and properly handled with error messages.

