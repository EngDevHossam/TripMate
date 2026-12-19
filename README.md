# TripMate — Kotlin Multiplatform Travel Planner

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.23-7F52FF?logo=kotlin)
![KMP](https://img.shields.io/badge/Kotlin-Multiplatform-blue)
![Android](https://img.shields.io/badge/Android-Jetpack%20Compose-3DDC84)
![iOS](https://img.shields.io/badge/iOS-SwiftUI-orange)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVI-green)
![Database](https://img.shields.io/badge/Database-SQLDelight-purple)

## Overview

TripMate is a multiplatform travel planning application built
with Kotlin Multiplatform, featuring native Android and iOS
user interfaces powered by a shared business logic layer.

The application helps users organize trips, manage itineraries,
track travel expenses, prepare packing lists, and access
destination weather information.

## Screenshots — Android

<p align="center">
  <img src="screenshots/android/Screenshot_20261219_175315.png" width="190" alt="Onboarding"/>
  <img src="screenshots/android/Screenshot_20261219_181028.png" width="190" alt="Home"/>
  <img src="screenshots/android/Screenshot_20261219_181627.png" width="190" alt="New Trip"/>
</p>

<p align="center">
  <img src="screenshots/android/Screenshot_20261219_181820.png" width="190" alt="Packing List"/>
  <img src="screenshots/android/Screenshot_20261219_181835.png" width="190" alt="Expenses"/>
</p>

## Features

- Trip creation, editing and deletion
- Onboarding with sample data
- Trip search
- Daily itinerary management
- Packing checklist
- Travel budget management
- Categorized expenses
- Destination weather integration
- Offline data persistence
- Multiple travel currencies
- Native trip summary sharing
- Light and dark mode
- Native Android and iOS interfaces

## Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin Multiplatform | Shared business logic |
| Jetpack Compose | Native Android UI |
| SwiftUI | Native iOS UI |
| Material 3 | Android design system |
| Coroutines | Asynchronous programming |
| StateFlow | Reactive state management |
| Ktor | REST API integration |
| SQLDelight | Multiplatform local database |
| Kotlin Serialization | JSON serialization |
| Kotlin DateTime | Date and time management |
| Navigation Compose | Android navigation |
| NavigationStack | iOS navigation |
| Combine | iOS observable state bridge |
| Kotlin Test | Shared testing |
| XCTest | iOS UI testing |
| GitHub Actions | Continuous integration |

## Architecture

The project follows Clean Architecture principles and
MVI-style unidirectional data flow.

Both platforms share domain models, business rules,
repository implementations, networking, persistence,
and application state.

```text
Android UI                 iOS UI
Jetpack Compose            SwiftUI
      |                       |
      +-----------+-----------+
                  |
          Shared KMP Module
                  |
         Presentation Layer
          MVI + StateFlow
                  |
            Domain Layer
      Models & Business Logic
       Repository Interfaces
                  |
             Data Layer
          Repositories
            /       \
      SQLDelight    Ktor API
```

## Architecture Highlights

- Shared business logic across platforms
- Independent native UI implementations
- Clean Architecture
- Unidirectional data flow
- Repository pattern
- Constructor dependency injection
- Reactive state management
- Modular project structure
- SOLID principles
- Testable business logic

## Project Structure

```text
TripMate/
├── androidApp/
│   └── Jetpack Compose UI
├── iosApp/
│   └── SwiftUI UI
├── shared/
│   └── src/
│       ├── commonMain/
│       ├── androidMain/
│       ├── iosMain/
│       ├── jvmMain/
│       ├── commonTest/
│       └── jvmTest/
├── screenshots/
│   └── android/
├── docs/
├── gradle/
└── .github/workflows/
```

## Testing

The project includes:

- Shared unit tests
- Business logic tests
- State management tests
- Repository tests
- SQLDelight database integration tests
- Ktor MockEngine API tests
- Jetpack Compose UI tests
- XCUITest
- GitHub Actions workflows

Run shared JVM tests:

```bash
./gradlew :shared:jvmTest
```

## Getting Started

### Requirements

- Android Studio
- JDK 17
- Android SDK 34
- Xcode 15.2 for iOS development
- iOS 16+

### Clone the repository

```bash
git clone https://github.com/EngDevHossam/TripMate.git
cd TripMate
```

### Android

1. Open the root project in Android Studio.
2. Synchronize Gradle.
3. Select the androidApp configuration.
4. Select an Android emulator.
5. Build and run.

### iOS

Open:

```text
iosApp/TripMate.xcodeproj
```

The shared Kotlin framework is built through Gradle
and integrated into the native SwiftUI application.

## Privacy

Travel records are stored locally on the device.
Destination weather is retrieved using the Open-Meteo API.

No account registration, real travel booking,
payment processing or cloud synchronization is required.

## Project Status

- Android: Built and launched successfully on an emulator.
- iOS: Native SwiftUI implementation included; runtime validation pending.
- Automated tests: Included; full test results pending.
- CI: GitHub Actions workflows included.
