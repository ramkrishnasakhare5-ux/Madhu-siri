# 🐝 Madhu-Siri — Bee-Farmer Harmony App

A production-ready Android app that connects **beekeepers** and **crop farmers** to prevent bee deaths from pesticide spraying.

---

## 📱 Features

| Feature | Description |
|---------|-------------|
| 🗺️ Hive Map | Google Maps showing all registered hive locations with color-coded status markers |
| 🚨 Spray Alert | Farmers send real-time alerts; beekeepers receive push notifications instantly |
| 📊 Hive Health Log | Beekeepers track queen sightings, honey frames, varroa, harvest data |
| 🌿 Bee-Safe Tips | Curated guide on bee-friendly pesticides and safe spraying practices |
| 👤 Role-based Auth | Separate UX for Farmers (alert senders) and Beekeepers (alert receivers) |
| 🔔 FCM Push Notifications | Instant notifications to beekeepers within 2km radius |

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM (ViewModel + StateFlow)
- **Backend:** Firebase Auth + Firestore + FCM
- **Maps:** Google Maps SDK + Maps Compose
- **Min SDK:** 26 (Android 8.0)

---

## ⚙️ Setup Instructions (REQUIRED before running)

### Step 1: Firebase Setup
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create a new project called **"MadhuSiri"**
3. Add an Android app with package name: `com.madhusiri`
4. Download the `google-services.json` file
5. **Replace** `app/google-services.json` with your downloaded file

### Step 2: Enable Firebase Services
In your Firebase console:
- ✅ **Authentication** → Enable "Email/Password" sign-in method
- ✅ **Firestore Database** → Create in production mode
- ✅ **Cloud Messaging** → Already enabled by default

### Step 3: Firestore Rules
In Firebase Console → Firestore → Rules tab, paste the contents of `firestore.rules`

### Step 4: Firestore Indexes
Create these composite indexes in Firebase Console → Firestore → Indexes:

| Collection | Fields | Order |
|-----------|--------|-------|
| `hives` | `ownerId` ASC, `createdAt` DESC | Ascending, Descending |
| `spray_alerts` | `status` ASC, `createdAt` DESC | Ascending, Descending |
| `hive_health_logs` | `ownerId` ASC, `date` DESC | Ascending, Descending |
| `hive_health_logs` | `hiveId` ASC, `date` DESC | Ascending, Descending |

### Step 5: Google Maps API Key
1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Enable **Maps SDK for Android**
3. Create an API key (restrict to your app's package name)
4. Open `secrets.properties` and replace `YOUR_GOOGLE_MAPS_API_KEY_HERE` with your key:
```
MAPS_API_KEY=AIzaSy...your_actual_key...
```

### Step 6: Run the App
1. Open the `MadhuSiri` folder in Android Studio
2. Wait for Gradle sync to complete
3. Run on emulator or physical device (API 26+)

---

## 📂 Project Structure

```
MadhuSiri/
├── app/
│   ├── src/main/java/com/madhusiri/
│   │   ├── MainActivity.kt
│   │   ├── model/
│   │   │   └── Models.kt              # Data classes: User, Hive, SprayAlert, HiveHealthLog
│   │   ├── navigation/
│   │   │   ├── Screen.kt              # Route definitions
│   │   │   └── NavGraph.kt            # Navigation host
│   │   ├── repository/
│   │   │   ├── FirebaseRepository.kt  # All Firebase operations
│   │   │   └── BeeTipsData.kt         # Static tips content
│   │   ├── viewmodel/
│   │   │   ├── AuthViewModel.kt
│   │   │   ├── HiveViewModel.kt
│   │   │   ├── SprayAlertViewModel.kt
│   │   │   └── HiveHealthViewModel.kt
│   │   ├── service/
│   │   │   └── MadhuSiriMessagingService.kt  # FCM handler
│   │   └── ui/
│   │       ├── theme/
│   │       │   ├── Color.kt           # Honey/nature color palette
│   │       │   ├── Typography.kt
│   │       │   └── Theme.kt
│   │       ├── components/
│   │       │   └── Components.kt      # Reusable UI components
│   │       └── screens/
│   │           ├── SplashScreen.kt
│   │           ├── LoginScreen.kt
│   │           ├── RegisterScreen.kt
│   │           ├── HomeScreen.kt      # Dashboard
│   │           ├── HiveMapScreen.kt   # Google Maps
│   │           ├── AddHiveScreen.kt
│   │           ├── HiveDetailScreen.kt
│   │           ├── SprayAlertScreen.kt # Core feature
│   │           ├── AlertHistoryScreen.kt
│   │           ├── HiveHealthScreen.kt
│   │           ├── AddHealthLogScreen.kt
│   │           ├── BeeTipsScreen.kt
│   │           └── ProfileScreen.kt
│   ├── google-services.json           # ⚠️ Replace with your own!
│   └── build.gradle
├── secrets.properties                 # ⚠️ Add your Maps API key here
├── firestore.rules                    # Paste into Firebase console
└── build.gradle
```

---

## 🎨 Design System

**Color Palette:** Honey/Nature tones
- Primary: `#F59E0B` (Amber/Honey)
- Secondary: `#4CAF70` (Forest Green)
- Alert: `#DC2626` (Warning Red)
- Background: `#FAF6EE` (Warm Cream)

---

## 🧪 Testing the App

### As a Farmer:
1. Register with role "Farmer"
2. Go to **Send Spray Alert**
3. Enter your field coordinates, select pesticide type, set radius
4. Tap "Send Spray Alert Now"

### As a Beekeeper:
1. Register with role "Beekeeper"
2. Go to **Add Hive** → pin your hive on the map
3. You will receive push notifications when nearby farmers spray
4. Go to **Hive Health** → log your inspection results

---

## ⚠️ Known Setup Notes

- The `google-services.json` in the repo is a **template** — replace it with your real file
- Without valid Firebase config, the app will crash on launch
- FCM notifications require a real device (not emulator) for testing
- Maps require a valid API key with billing enabled on Google Cloud

---

*Built for Madhu-Siri Internship Demo — Protecting Pollinators, Empowering Farmers 🌻*
