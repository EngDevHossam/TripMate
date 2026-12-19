# TripMate — Native travel planner

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.23-7F52FF?logo=kotlin)
![Android](https://img.shields.io/badge/Android-Jetpack%20Compose-3DDC84)
![iOS](https://img.shields.io/badge/iOS-SwiftUI-007AFF)
![KMP](https://img.shields.io/badge/KMP-Shared%20logic-blue)
![Database](https://img.shields.io/badge/Storage-SQLDelight-green)

TripMate is an offline-first travel planning app with two native interfaces: Jetpack Compose on Android and SwiftUI on iOS. Its Kotlin Multiplatform module owns business rules, state, persistence and weather requests. Demo trips make the app immediately explorable.

## Features

- Onboarding with sample trips or an empty planner.
- Create, edit, search and delete trips; destination, dates, currency, budget and notes.
- Day-by-day itinerary: add, edit and remove activities with date and time validation.
- Packing list with completion tracking.
- Categorized expenses, spending summary, remaining budget and progress.
- Current destination weather through Open-Meteo (geocoding and weather); cached last result available offline.
- Native share sheet for a text itinerary summary.
- Light, dark and system appearance, saved locally.
- Offline trip storage; no sign-in or API key.

The app is a personal planner: no booking, payments, real-time flight tracking, maps, cloud synchronization or account backend. Weather shows **current** conditions, not future trip dates. Currency is per trip, not automatic currency conversion.

## Architecture

```text
androidApp (Compose + Android ViewModel + Navigation)
                      │
iosApp (SwiftUI + ObservableObject + NavigationStack)
                      │
              shared : Kotlin Multiplatform
              ├── presentation: TripStore, StateFlow, intents
              ├── domain: models, rules, repository interfaces
              ├── data: SQLDelight repository, Ktor REST client
              └── platform drivers: Android / iOS / JVM
```

Both interfaces call explicit actions on a shared state store, following unidirectional data flow (MVI-style). They observe immutable snapshots; Swift uses an Objective-C-compatible observer with cancellation. Domain rules are platform independent. The data layer implements repository contracts via constructor injection. SQLite stores a JSON aggregate per trip and a separate preferences table; this is intentionally a small aggregate model, not a normalized multi-table travel backend. Database calls are synchronous for this small local dataset; large-scale storage would need dispatching and pagination.

| Technology | Purpose |
|---|---|
| Kotlin Multiplatform | Shared domain, data and state |
| Jetpack Compose / Material 3 | Android native UI |
| SwiftUI / Combine | iOS native UI and observable bridge |
| Kotlin Coroutines, StateFlow | Shared async work and state |
| Ktor | REST with OkHttp and Darwin engines |
| kotlinx.serialization, datetime | JSON and date rules |
| SQLDelight | Native SQLite storage |
| Kotlin Test, MockEngine, XCTest, Compose Test | Automated checks |
| GitHub Actions | Android/JVM CI and optional iOS test workflow |

## Open and run

### Requirements

The project intentionally uses a legacy toolchain for Xcode 15.2 on Intel macOS Ventura: Kotlin 1.9.23, AGP 8.2.2, Gradle 8.2.1, Compose compiler 1.5.13, Android API 34, iOS 16+, JDK **17**. Do not auto-upgrade Gradle/AGP/Kotlin independently. Internet is required for first dependency downloads.

### Android

1. Extract the ZIP. Open the **TripMate** root folder in Android Studio (the one containing settings.gradle.kts).
2. Set **Gradle JDK = 17** in Settings > Build, Execution, Deployment > Build Tools > Gradle. Install Android SDK Platform 34 and build tools 34.0.0 with SDK Manager if missing.
3. Sync Gradle. Choose the **androidApp** run configuration/module, select an emulator or device and Run.
4. Tap **Explore with demo trips**.

### iOS

1. Keep the extracted TripMate directory intact. Install JDK 17, Android SDK 34, and Xcode 15.2 with an installed iOS 17.2 simulator. The SDK is needed by Gradle even though iOS UI is native.
2. In Terminal check `/usr/libexec/java_home -v 17`. It must print an installed JDK path. Ensure Xcode Command Line Tools select Xcode 15.2:
   `xcode-select -p`.
3. Open **iosApp/TripMate.xcodeproj** in Xcode, choose **TripMate**, then iPhone 15 (iOS 17.2), and press Command + R.
4. The build phase calls `shared:embedAndSignAppleFrameworkForXcode` to compile the shared framework, selecting x86_64 on Intel and arm64 on Apple Silicon. No CocoaPods or prebuilt framework is required. The first build may take a while.
5. If command-line tools are not correctly selected, use Xcode > Settings > Locations > Command Line Tools. If the framework build fails, inspect the "Build Kotlin shared framework" phase in the build log. Do not delete `import Shared`.

## Testing

Run shared tests and build Android from a terminal in the root:

```bash
./gradlew :shared:jvmTest :androidApp:assembleDebug :androidApp:lintDebug
./gradlew :androidApp:connectedDebugAndroidTest
```

On an Intel Mac with Xcode 15.2:

```bash
./gradlew :shared:iosX64Test
```

On Apple Silicon with a compatible Xcode installation, use `:shared:iosSimulatorArm64Test` instead.
For iOS UI tests open the Xcode project and press Command + U.

CI runs Android/JVM on pushes and pull requests. iOS is a manual workflow for a configured Intel self-hosted runner labeled `tripmate-xcode15` with the exact legacy toolchain; do not trigger it without such a runner.

See [verification notes](docs/VERIFICATION.md) for actual validation performed and [architecture notes](docs/ARCHITECTURE.md).

## Privacy

Trip records and preferences stay on the device. Weather requests send the city name and resolved coordinates to Open-Meteo. No personal account or bank details are required. No location permission is requested. A shared itinerary leaves the app only when the user chooses a share destination.

Weather data: [Open-Meteo](https://open-meteo.com/). 
