# Daynox

Daynox is a calm, minimal Android habit tracker built with Kotlin and Jetpack Compose. It helps users build consistent daily practices with streak tracking, monthly photo-proof check-ins, insights, and scheduled reminders, backed by an offline-first Room + Cloud Firestore architecture.

## Screenshots

> Screenshots will be added soon.

## Features

- **Today Screen & Daily Practices:** Track scheduled habits, mark daily completions, view weekly consistency, and browse a daily reflection ("Word of the Day").
- **Monthly Photo-Proof Calendar:** Attach camera or gallery photos to completed days and inspect past check-ins in a pre-warmed monthly calendar view.
- **Streak & Progress Insights:** Automatic current and longest streak calculation (`StreakCalculator`), weekly completion rates, and habit breakdowns.
- **Moments Gallery:** Dedicated view of photo check-ins across habits.
- **Smart Local Reminders:** Configurable daily reminders (3 times daily at morning, midday, and evening, or once daily in the evening) scheduled via Android `WorkManager`.
- **Account & Sync:** Firebase Authentication (email/password sign-up, login, password reset), manual and automatic Cloud Firestore sync for habits and records, and in-app account deletion with re-authentication.
- **Custom Profile & Avatars:** Upload and crop a custom profile photo or pick a botanical preset avatar, manage archived habits, and view privacy details in Settings.

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3), Navigation Compose
- **Architecture:** MVVM + Repository pattern with unidirectional data flow (`StateFlow` / Kotlin `Flow`)
- **Dependency Injection:** Hilt (`@HiltAndroidApp`, `@HiltViewModel`, `@EntryPoint`)
- **Local Persistence:** Room Database (`daywell_database`) + Jetpack DataStore Preferences
- **Cloud & Auth:** Firebase Authentication & Cloud Firestore
- **Background Processing:** Android WorkManager (`CoroutineWorker`)
- **Image Loading:** Coil (`AsyncImage` with memory-cache pre-warming and downsampling)
- **Build Configuration:** Gradle Kotlin DSL (`minSdk 26`, `targetSdk 37`), R8 code and resource shrinking for release builds

## Project Structure

```text
app/src/main/java/com/example/daywell/
├── data/
│   ├── local/           # Room database, DAOs, and entities
│   └── repository/      # AuthRepository, ActivityRepository, WordOfTheDayRepository
├── di/                  # Hilt modules (DatabaseModule)
├── domain/
│   ├── model/           # Domain models (ActivityItem, ActivityWithStats, User, etc.)
│   └── usecase/         # StreakCalculator
├── preferences/         # DataStoreManager
├── ui/
│   ├── components/      # Reusable cards, MonthlyPhotoCalendar, BottomNavBar, dialogs
│   ├── navigation/      # DaywellNavGraph
│   ├── screens/         # Auth, Home, AddActivity, ActivityDetail, Insights, Moments, Profile
│   └── theme/           # Colors, typography, DaywellTheme
├── util/                # PhotoStorageHelper, ActivityIcons, formatters
└── workers/             # ReminderScheduler, ReminderWorker
```

## Architecture Highlights

- **Offline-First Sync:** Reads flow reactively from Room (`Flow` + `flatMapLatest` keyed by user UID) so the UI works offline immediately, while writes sync to Firestore in the background.
- **Off-Main-Thread Work:** Streak calculations, file existence checks, and 35/42-day calendar grid generation run on `Dispatchers.IO` and `Dispatchers.Default`.
- **Pre-Warmed Thumbnails:** Current-month proof thumbnails are preloaded into Coil's memory cache on startup (`ImageLoader.enqueue` at `size(120)`) to avoid frame drops or pop-in when opening habit details.

## Setup & Running Locally

1. Clone the repository:
   ```bash
   git clone https://github.com/anjali-ii323/Daynox.git
   ```
2. Open the project in Android Studio.
3. Add your Firebase configuration file to `app/google-services.json` (enable **Email/Password** in Firebase Authentication and create a **Cloud Firestore** database).
4. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
5. *(Optional)* For signed Play Store release builds, add a `keystore.properties` file in the project root with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`, then run:
   ```bash
   ./gradlew assembleRelease
   ```
