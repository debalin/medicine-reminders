# 🏛️ Tech Stack & Architecture Decisions

This document outlines the core technical stack, architectural patterns, and design trade-offs chosen for **CareMeds**. 

---

## ❓ Question 1: Are We Doing Kotlin Multiplatform (KMP)?

**YES.** We have deliberately chosen **Kotlin Multiplatform (KMP)** for our core business logic, domain models, and data layer (`:shared` module).

### Rationale & 2-Way Door Strategy:
1. **Zero Code Duplication**: Core business logic—such as Room/SQLDelight data schemas, schedule time slot math, dose log state machines, snooze exhaustion counters, inventory decrementing, and autocomplete indexing—is 100% platform-agnostic.
2. **2-Way Door Architectural Decision**: 
   - **Today**: Consumed natively by the Android Phone app (`:app`) and Google Pixel Watch app (`:wear`) via Jetpack Compose & Compose for Wear OS.
   - **Tomorrow**: If we expand to iOS and Apple Watch, Swift/SwiftUI can consume `:shared` directly without rewriting a single line of business or data logic.
3. **Offline-First Guarantee**: Seniors must be able to rely on their medicine reminders without an internet connection. KMP allows us to enforce strict offline-first persistence natively across platforms.

---

## 🛠️ Deep Dive: Core Technology Stack

| Domain / Layer | Technology Chosen | Rationale & Why We Picked It |
|---|---|---|
| **Shared Core Engine** | **Kotlin Multiplatform (KMP)** | Houses domain entities, schedule math, inventory rules, and sync protocols in `:shared`. Ready for iOS/Apple Watch expansion. |
| **Handheld UI** | **Jetpack Compose (Material 3)** | Declarative, senior-optimized UI framework with extra-large text scaling and custom high-contrast dark themes. |
| **Wearable UI** | **Compose for Wear OS** | Specialized wear components (`ScalingLazyColumn`, `SwipeToDismissBox`) optimized for round watch faces like the Google Pixel Watch. |
| **Local Database** | **Room DB / SQLDelight** | Offline-first persistence supporting Kotlin Coroutines & Flow for reactive UI state updates. |
| **Alarm Engine** | **AlarmManager + Foreground Service + WakeLock** | Bypasses Android Doze Mode. Uses `setExactAndAllowWhileIdle()`, CPU `WakeLock`, and `USE_FULL_SCREEN_INTENT` lockscreen overlays. |
| **Watch Synchronization** | **Wearable Data Layer API** | `DataClient` (offline state mirroring) + `MessageClient` (low-latency RPC commands like "Take All", "Snooze", "Skip"). |
| **Homescreen Widgets** | **Jetpack Glance** | Compose-based declarative widget framework replacing legacy RemoteViews. |
| **Background Processing** | **WorkManager** | Battery-aware background task scheduler for non-urgent tasks (log cleanup, weekly schedule recalculations). |
| **Settings & Preferences** | **DataStore Preferences** | Modern, asynchronous key-value storage for theme modes, sound volume, heavy haptics, and watch connectivity settings. |
| **CI/CD & Code Quality** | **GitHub Actions** | Automated linting (`ktlint`), unit testing, and build compilation verification on every push and PR. |

---

## 💡 Key Architectural Trade-Offs & Decisions

### 1. High-Reliability Alarm Architecture (Doze Mode Resistance)
- **Problem**: Standard system notifications get delayed or silenced when Android devices enter deep sleep (Doze Mode).
- **Decision**: We pair `AlarmManager.setExactAndAllowWhileIdle()` with `MedicineAlarmService` (a Foreground Service) holding a CPU `WakeLock` and firing a `USE_FULL_SCREEN_INTENT` activity (`AlarmActivity`).
- **Result**: Alarms ring at millisecond-precise timing and display full-screen action buttons over the lockscreen without forcing seniors to unlock their phones.

### 2. Time Slot Grouping ("Take All")
- **Problem**: Seniors taking 3-4 pills at breakfast (e.g. 08:00 AM) shouldn't be bombarded with 4 separate loud alarms.
- **Decision**: The scheduler groups all medications sharing a time slot under a single notification/overlay with a 1-tap **"TAKE ALL NOW"** button. Single-dose slots display **"TAKE NOW"**.

### 3. Strict Snooze Policy & Exhaustion Policy
- **Problem**: Infinite snoozing leads to forgotten or dangerous double-dosing.
- **Decision**: Snooze intervals are locked to 15 minutes with a maximum limit of 3 snoozes (45 mins total). When the 3rd snooze expires, the Snooze button disappears, forcing a resolution: **"TAKE NOW / TAKE ALL"** or **"SKIP DOSE"**.

### 4. Skip Dose Tracking
- **Problem**: Seniors feeling ill or advised to skip a dose had to let alarms ring or register false "Missed" marks.
- **Decision**: Added a first-class **"Skip"** status. Skipping silences alarms, logs adherence as `SKIPPED`, and decrements no inventory.

### 5. Medicine Type Iconography Driver
- **Problem**: Seniors recognize medications by shape/form rather than chemical names.
- **Decision**: Added `MedicineType` (`Tablet`, `Capsule`, `Liquid`, `Ointment`, `Injection`, `Inhaler`, etc.) which automatically sets vector iconography across Home, Widget, and Wear OS alert screens.

---

## 🔮 Future Extensibility (P1 Features)

1. **Local Autocomplete (`common_medicines.json`)**: Pre-indexing top 500 Rx/OTC drugs for fast name entry.
2. **ML Kit Prescription Scanner**: Camera OCR to parse medicine labels automatically.
3. **Brand vs. Active Component Disambiguation**: Disambiguating brand names (e.g. Tylenol) from active ingredients (e.g. Acetaminophen).
4. **iOS & Apple Watch Targets**: Compiling `:shared` KMP logic for SwiftUI iOS/watchOS apps.
