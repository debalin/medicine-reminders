# 💊 CareMeds

*High-Reliability Senior-Friendly Medicine Reminder App & Pixel Watch Companion*

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Target: Android 14+](https://img.shields.io/badge/Android-14%2B%20%28API%2034%29-3DDC84.svg?logo=android)](https://developer.android.com)
[![Target: Wear OS 4+](https://img.shields.io/badge/Wear%20OS-4%2B-4285F4.svg?logo=wearos)](https://developer.android.com/wear)

**CareMeds** is an open-source, high-reliability medicine management application designed specifically for seniors (specifically tailored for pixel-perfect readability and accessibility) and their caregivers. Built to target modern Android smartphones (Android 14+) and the Google Pixel Watch (Wear OS), CareMeds solves the critical problem of missed or delayed medications through Doze-mode resistant full-screen alarms, wrist haptics, strict snooze policies, and real-time pill inventory tracking.

> ✨ **Built with AI:** This entire application and system design was vibe-coded from scratch with the help of **Antigravity** and Google DeepMind's **Gemini 3.5 / 3.6 Flash** models.

---

## ✨ Key Features

* 🚨 **Doze-Mode Resistant Alarm Engine:** Bypasses system battery optimizations using `AlarmManager.setExactAndAllowWhileIdle()`, Foreground Services, CPU WakeLocks, and `USE_FULL_SCREEN_INTENT` lockscreen overlays.
* ⌚ **Pixel Watch (Wear OS) Companion:** Bilateral synchronization via Google Play Services Wearable Data Layer API (`DataClient` and `MessageClient`). Ring/vibrate on wrist, answer alarms, and sync progress seamlessly even offline.
* 👥 **Dynamic Time Slot Grouping:** Automatically groups multiple medications scheduled for the same time slot (e.g. 08:00 AM Morning Doses) into a single card / alarm with a 1-tap **"TAKE ALL NOW"** button.
* ⏳ **Strict Snooze Policy & Exhaustion Guard:** Enforces 15-minute snooze increments (maximum 3 snoozes / 45 mins). Once exhausted, the snooze option disappears, requiring either **"TAKE NOW"** or **"SKIP DOSE"**.
* ⏭️ **Skip Dose Tracking:** Allows recording skipped doses (e.g. if sick or clinically advised) to prevent false "Missed" records or infinite alarm loops.
* 📦 **Inventory & Refill Reminders:** Automatic stock tracking that decrements on each "Take" action and triggers high-visibility refill warnings when inventory drops below custom thresholds.
* 👓 **Senior-Optimized Interface:** Extra-large text, ultra-high contrast dark mode, giant touch targets (minimum 56dp/64dp), clear text labels, and iconography driven by medication type (tablets, capsules, liquids, ointments, injections).
* 🔋 **Homescreen Glance Widget:** Jetpack Glance widget displaying daily adherence progress rings, refill warnings, and the next upcoming dose.

---

## 🚀 Current Status & Roadmap

- [x] **Senior UX Design & Wireframing:** High-contrast designs for Phone Timeline, Medicines Management, Add/Edit Form, Settings, Widget, and Wear OS Alert Screen.
- [x] **Data Schema & Architecture:** Room DB schemas supporting `Medicine`, `MedicineSchedule`, `DoseLog`, `MedicineType` iconography, and inventory tracking.
- [x] **Multi-Module Initialization:** Setting up root Gradle build with `:app` (phone), `:wear` (Pixel Watch), and `:shared` modules.
- [ ] **Room DB & Repository:** Offline-first data persistence, inventory auto-decrementing, and refill alerts.
- [ ] **Alarm Engine & Fullscreen Activity:** Foreground service playback, `WakeLock` management, and lockscreen overlay bypass.
- [ ] **Wear OS Data Layer Sync:** `DataClient` & `MessageClient` handlers for bilateral sync and wrist haptic alerts.
- [ ] **Jetpack Glance Widget:** Homescreen widget syncing adherence progress and next due dose.
- [ ] **P1: Local Autocomplete Database:** Bundled `common_medicines.json` containing top 500 prescription/OTC medications for instant name suggestions.
- [ ] **P1: Prescription Scanner (OCR):** Camera-based scanning via Google ML Kit to parse medicine name, strength, and instructions.
- [ ] **P1: Brand vs. Active Component Detection:** Disambiguating brand names (e.g. Tylenol) from active ingredients (e.g. Acetaminophen).
- [ ] **P1: Kotlin Multiplatform (KMP) & 2-Way Doors:** Architecting domain logic for future iOS / Apple Watch compatibility.

---

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| **Mobile OS** | Android 14+ (API 34+) |
| **Wearable OS** | Wear OS 4+ (Google Pixel Watch) |
| **Languages** | Kotlin 2.1 |
| **UI Framework** | Jetpack Compose (Phone) & Compose for Wear OS (Watch) |
| **Database** | Room DB (Kotlin Coroutines & Flow support) |
| **Wear OS Sync** | Google Play Services Wearable Data Layer API (`DataClient`, `MessageClient`) |
| **App Widget** | Jetpack Glance |
| **Async & Background** | WorkManager, Foreground Services, `AlarmManager` |
| **Architecture** | MVVM Clean Architecture (Multi-Module: `:app`, `:wear`, `:shared`) |
| **Build & Tooling** | Gradle (Kotlin DSL), GitHub Actions CI/CD |

---

## 📁 Project Structure

```
medicine-reminders/
├── app/                    # Handheld Phone Application module (Jetpack Compose)
│   └── src/main/java/com/caremeds/app/
│       ├── data/           # Local Room DB, Daos, Repositories
│       ├── alarm/          # AlarmManager Receiver, Foreground Service, Fullscreen Activity
│       ├── ui/             # Compose Screens (Home, Medicines, AddEdit, Settings)
│       └── widget/         # Jetpack Glance Homescreen Widget
├── wear/                   # Wear OS Companion App module (Compose for Wear OS)
│   └── src/main/java/com/caremeds/wear/
│       ├── service/        # WearableListenerService (Message & Data Client)
│       ├── ui/             # Wear OS Alarm Screen, ScalingLazyColumn
│       ├── tile/           # Wear OS Glance Tile
│       └── complication/   # Watch Face Complication Provider
├── shared/                 # Shared Data Models, Entities, Protocols & Constants
│   └── src/main/java/com/caremeds/shared/
│       ├── model/          # Medicine, MedicineSchedule, DoseLog, Enums
│       └── util/           # Common helpers & Data Layer constants
├── .github/
│   └── workflows/
│       └── ci.yml          # GitHub Actions CI/CD Pipeline
├── build.gradle.kts        # Root Gradle build script
├── settings.gradle.kts     # Multi-module settings script
└── README.md               # Project documentation
```

---

## 🔐 System Permissions & High-Reliability Alarm Architecture

To ensure alarms ring without fail even when the phone is in deep sleep (Doze Mode), CareMeds utilizes the following permissions:

* `SCHEDULE_EXACT_ALARM` & `USE_EXACT_ALARM`: Ensures millisecond-precise timing via `AlarmManager.setExactAndAllowWhileIdle()`.
* `USE_FULL_SCREEN_INTENT`: Launches the high-contrast `AlarmActivity` overlay over the lock screen.
* `POST_NOTIFICATIONS`: Displays persistent foreground service notifications.
* `WAKE_LOCK`: Holds CPU power during alarm sound playback and vibration alerts.
* `FOREGROUND_SERVICE`: Runs continuous audio/haptic playback until the user takes action.

---

## 🏃 Getting Started

### Prerequisites

* [Android Studio Ladybug (2024.2.1+)](https://developer.android.com/studio) or newer
* JDK 17+
* Android SDK 34+ (Android 14)
* Wear OS 4+ Emulator or Google Pixel Watch

### Building & Running

1. Clone the repository:
   ```bash
   git clone https://github.com/debalin/medicine-reminders.git
   cd medicine-reminders
   ```
2. Open the project in Android Studio.
3. Select the `:app` configuration to deploy the phone app, or `:wear` to deploy the Pixel Watch companion app.
4. Run on an Android Emulator or physical device.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
