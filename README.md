# Garage

> **Status: in progress.** Garage is a learning and portfolio project. The core features work, but it is not a finished product.

Garage is an offline-first Android app for browsing vehicle makes and models. It reads public data from the [NHTSA vPIC API](https://vpic.nhtsa.dot.gov/api/), stores it locally in Room, and lets you save favorites that work without a network connection.

## Table of contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Purpose](#purpose)
- [How it works](#how-it-works)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [Firebase setup](#firebase-setup)
- [Roadmap](#roadmap)
- [License](#license)

## Features

- **Makes:** browse every make from the vPIC API, with a 300 ms debounced search that runs against the local database. A letter rail filters makes by first letter, and a `#` entry collects names that don't start with A–Z.
- **Models:** view the models for a make, filtered by model year (current year back to 1996). Results are cached per make and year.
- **Favorites:** save makes and models, then view and remove them from a Favorites tab. Favorites are stored in Room, so they work offline. Favorites can be organized into folders, and deleting a folder asks for confirmation first.
- **Scrolling:** long lists show a thin scrollbar on the right edge that fades in while you scroll. List items reveal with a short staggered animation.
- **Offline-first:** the UI always reads from Room. Cached data still appears when the network is unavailable, and a refresh error shows a message without clearing the list.
- **Crash and event reporting:** optional Firebase Crashlytics and Analytics, enabled only when a local `google-services.json` is present.

## Screenshots

Screenshots are planned. See [Roadmap](#roadmap).

## Purpose

Garage was built to practice a clean Android architecture end to end:

- Clean MVVM with a single source of truth in Room
- Dependency injection with Hilt
- Reactive data flow with Kotlin Coroutines and Flow
- Network, local storage, and navigation with modern Android libraries
- Compose UI built with Material 3

It is aimed at learning and demonstrating these skills, not at being a commercial app.

## How it works

```
NHTSA vPIC API  -->  Retrofit / OkHttp  -->  Repository  -->  Room (single source of truth)
                                                                    |
                                                                    v
                                            ViewModel (StateFlow<UiState>)  -->  Compose screen
```

1. On launch, a ViewModel asks the repository to refresh data.
2. The repository calls the API, maps the response to Room entities, and writes them to the database.
3. The ViewModel observes Room through Flow and exposes an immutable `UiState`.
4. The Compose screen renders that state and sends user events back to the ViewModel.
5. If a refresh fails, the error is added to the state and cached data stays on screen.

## Tech stack

| Area                          | Technology                                    | Version                        |
| ----------------------------- | --------------------------------------------- | ------------------------------ |
| Language                      | Kotlin                                        | 2.3.20                         |
| UI                            | Jetpack Compose, Material 3                   | BOM 2026.03.01                 |
| Navigation                    | Navigation 3                                  | 1.0.1                          |
| Architecture                  | MVVM, Lifecycle ViewModel                     | Lifecycle 2.10.0               |
| Dependency injection          | Hilt (KSP)                                    | 2.59.2                         |
| Networking                    | Retrofit, OkHttp, logging interceptor         | Retrofit 2.12.0, OkHttp 3.14.9 |
| JSON                          | kotlinx.serialization                         | 1.11.0                         |
| Local database                | Room (KSP)                                    | 2.8.4                          |
| Concurrency                   | Kotlin Coroutines and Flow                    | 1.10.2                         |
| Crash reporting and analytics | Firebase Crashlytics and Analytics            | BoM 35.2.0                     |
| Testing                       | JUnit, kotlinx-coroutines-test, Turbine       | JUnit 4.13.2, Turbine 1.2.1    |
| Build                         | Android Gradle Plugin, Gradle version catalog | AGP 9.0.1                      |

Android targets: minimum SDK 24, target and compile SDK 36. The project uses Java and Kotlin 17.

## Project structure

```
app/src/main/kotlin/io/github/zeenith09/garage/
├── data/
│   ├── local/          Room database, entities, DAOs
│   ├── remote/         Retrofit API interface and DTOs
│   └── repository/     VehicleRepository interface and Room implementation
├── di/                 Hilt modules (network, database)
├── domain/             App models used by the UI
├── ui/
│   ├── main/           Main screen and its ViewModel
│   ├── makes/          Makes screen and ViewModel
│   ├── models/         Models screen and ViewModel
│   ├── favorites/      Favorites screen and ViewModel
│   └── theme/          Material 3 theme
├── Navigation.kt       Navigation 3 back stack and bottom bar
└── MainActivity.kt     Compose entry point
```

Layer rules:

- Composables do not reference Retrofit, Room, or DAOs.
- ViewModels expose `StateFlow<UiState>` and use only domain models.
- DTOs and entities stay inside the data layer.

## Getting started

Requirements: Android Studio with JDK 17 and Android SDK 36.

```bash
git clone https://github.com/zeenith09/garage-motorist.git
cd garage-motorist
./gradlew assembleDebug        # build
./gradlew testDebugUnitTest    # unit tests
./gradlew lintDebug            # Android lint
```

The app builds and runs without Firebase. See the next section to enable Firebase.

### Run from Android Studio

1. Open the project folder in Android Studio.
2. Let Gradle sync finish.
3. Pick an emulator or a connected device (Android 7.0 / API 24 or newer), then click **Run**.

### Download the test APK

Download the latest test build (a debug APK) from the [Releases page](https://github.com/zeenith09/garage-motorist/releases/latest/download/Garage-v1.0-debug.apk). Open the file on an Android phone and allow installs from your browser or file manager when Android asks. USB debugging is not needed.

### Install the debug APK from source

The debug APK is written to `app/build/outputs/apk/debug/Garage-v1.0-debug.apk` after `./gradlew assembleDebug`.

- **With a USB-connected device:** enable USB debugging, then run `adb install -r app/build/outputs/apk/debug/Garage-v1.0-debug.apk`.
- **Without adb:** copy the APK to the phone, open it, and allow installs from that source when Android asks.

The debug build is signed with a debug key, so it is not suitable for the Play Store. It is meant for testing.

## Firebase setup

Firebase is optional. Without the config file, Garage builds and runs with Firebase features turned off.

1. In the Firebase Console, create or open a project and enable Google Analytics.
2. Register an Android app with the application ID `io.github.zeenith09.garage`.
3. Download your `google-services.json` to `app/google-services.json`. Keep this file local and do not commit it.
4. Sync Gradle and run the debug build. In a debug build with Firebase configured, open Favorites and tap **Trigger test crash** (the button is hidden otherwise), then relaunch the app online and check the Crashlytics dashboard.

Adding the config file enables the Google services and Crashlytics Gradle plugins and the app's telemetry. Firebase dependencies are managed by the Firebase BoM.

See the [Firebase Android setup guide](https://firebase.google.com/docs/android/setup) and [Crashlytics test instructions](https://firebase.google.com/docs/crashlytics/android/test-implementation).

## Roadmap

Planned improvements, in no particular order:

- **Screenshots and images:** show a picture for each make and model, with image loading and caching.
- **Better favorites:** sort and group favorites, add notes to saved items, and export or import them.
- **Richer search:** filter makes and models together, and remember recent searches.
- **Tests:** add more unit tests for ViewModels and the repository, and an instrumented test for navigation.
- **Offline indicators:** show when data is cached and how old it is.
- **Accessibility and polish:** content descriptions, dark-theme review, and tablet layouts.

## License

No license has been chosen yet.
