# Secure MPC — Android App

A standalone Android app where **two phones** connect over WiFi and jointly compute 5 statistics on their private datasets — without revealing raw values to each other.

## Statistics (semi-honest 2PC)

| Statistic | Protocol |
|-----------|----------|
| Mean | Additive secret sharing on (sum, count) |
| Variance | Additive secret sharing on (sum, sum², count) |
| Std Dev | Derived from variance |
| Median | Secure binary search (≤64 rounds of additive SS) |
| Mode | Masked frequency histogram exchange |

## Quick Start

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or newer **OR** Gradle 8.4 + Android SDK 34
- Android device / emulator running **Android 8.0+ (API 26+)**
- Both devices on the **same WiFi network**

### Build with Android Studio
```
1. Open /home/divyam/mpc_android/ in Android Studio
2. Let Gradle sync complete
3. Run → both devices (install the same APK on both)
```

### Build from CLI
```bash
cd /home/divyam/mpc_android

# Generate wrapper script (first time only; needs Gradle 8.x in PATH)
gradle wrapper

# Build debug APK
./gradlew assembleDebug

# APK location:
#   app/build/outputs/apk/debug/app-debug.apk
```

## Usage

### Phone A — HOST
1. Open app → **START** → **HOST**
2. Enter your private numbers (comma-separated)
3. Note the IP & port shown → share this with Phone B
4. Tap **START LISTENING**
5. Select a statistic → both phones see the result

### Phone B — JOINER
1. Open app → **START** → **JOIN**
2. Enter your private numbers
3. Enter HOST's IP & port → tap **CONNECT**
4. Select the **same** statistic → both phones see the result

> ⚠️ Both parties must choose the same statistic. If they mismatch the app shows an error.

## Project Layout

```
mpc_android/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/mpc/twoparty/
│       │   ├── AppState.kt          — UI state, enums
│       │   ├── MpcConnection.kt     — TCP socket wrapper
│       │   ├── Protocols.kt         — all 5 MPC protocols
│       │   ├── MpcViewModel.kt      — state + networking + dispatch
│       │   ├── MainActivity.kt      — single activity host
│       │   └── ui/
│       │       ├── Theme.kt         — Material 3 dark theme
│       │       ├── Components.kt    — shared composables
│       │       ├── WelcomeScreen.kt
│       │       ├── RoleScreen.kt
│       │       ├── DataInputScreen.kt
│       │       ├── NetworkSetupScreen.kt
│       │       ├── StatSelectScreen.kt
│       │       ├── ComputingScreen.kt
│       │       └── ResultScreen.kt
│       └── res/values/
│           ├── strings.xml
│           ├── themes.xml
│           └── colors.xml
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/wrapper/gradle-wrapper.properties
```

## Security Notes
- All protocols are **semi-honest secure**: correct against parties that follow the protocol but may try to infer extra information from messages they receive.
- Raw values are **never transmitted** — only masked shares and aggregate counts.
- Communication is plain TCP on the local network (no TLS needed in a LAN setting).
