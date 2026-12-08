# Worth It Tho

An Android app that helps you pause before impulsive purchases by converting any item's price into the actual **work hours** and **work days** required to earn it.

Built with Kotlin, Jetpack Compose, on-device ML Kit OCR, and local-first storage.

---

## Features

- **Work-Cost Calculator**
  - Enter an item price (in IDR) and optional item name to see how many work hours, work days, and percentage of your monthly salary it costs.
- **On-Device Price Tag Scanner (OCR)**
  - Pick a photo of a price tag from your gallery (`PickVisualMedia`) and extract price candidates locally with Google ML Kit Text Recognition.
  - Automatically distinguishes final/promo prices from strikethrough original prices, discounts, shipping/admin fees, and monthly installments.
- **Purchase Decision & Savings Tracker**
  - Record every item as **Beli** (Bought), **Tidak jadi** (Skipped), or **Pikir dulu 24 jam** (Waiting).
  - Track monthly money and work hours saved in the **Hemat** tab and resolve pending items later in **Riwayat**.
- **Multiple Work Profiles**
  - Configure net monthly salary, work days (Mon–Fri, Mon–Sat, or custom days), and daily work hours, and switch active profiles anytime.
- **Local-First & Private**
  - All salary data, profiles, and decision history stay strictly on-device (`SharedPreferences`, `allowBackup="false"`). No accounts or cloud sync required.
- **Google Play In-App Updates**
  - Supports both **Flexible** (background download with restart prompt) and **Immediate** updates via the Play App Update API.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Edge-to-Edge, Navigation Compose
- **Architecture:** Feature-based Clean Architecture (`domain` / `data` / `presentation`) with manual DI ([`AppContainer`](app/src/main/java/com/elumi/worthittho/di/AppContainer.kt))
- **OCR:** Google ML Kit Text Recognition (`com.google.mlkit:text-recognition`)
- **Updates:** Google Play In-App Updates (`com.google.android.play:app-update-ktx`)
- **Build System:** Gradle Kotlin DSL, Android Gradle Plugin 9 (`minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`, Java 11)
- **Testing:** JUnit 4 unit tests for work-cost calculations and price extraction

---

## Project Structure

```text
app/src/main/java/com/elumi/worthittho/
├── MainActivity.kt
├── WorthItThoApp.kt
├── core/
│   ├── common/          # Currency, hour, and date formatting helpers
│   ├── designsystem/    # Theme, typography, and reusable Compose components
│   └── update/          # Play In-App Update controller
├── di/                  # Manual dependency container & ViewModel factory
├── feature/
│   ├── calculator/      # Work-cost calculation, decision recording, calculator UI
│   ├── history/         # Local item repository, savings & history screens
│   ├── pricescan/       # ML Kit text recognition & price candidate extraction
│   └── profile/         # Work profile setup, management, and preferences storage
└── navigation/          # AppNavHost, routes, and bottom-bar scaffold
```

---

## Getting Started

### Prerequisites

- Android Studio (with Android SDK 37)
- JDK 11 or newer

### Build & Run

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest
```

### Release Signing (`.aab`)

Release signing credentials are excluded from Git via `.gitignore`. To build a signed Android App Bundle locally:

1. Create a `keystore.properties` file in the project root:
   ```properties
   storeFile=../keystore/your-keystore.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=YOUR_KEY_ALIAS
   keyPassword=YOUR_KEY_PASSWORD
   ```
2. Build the release bundle:
   ```bash
   ./gradlew :app:bundleRelease
   ```
   The generated bundle will be located at `app/build/outputs/bundle/release/app-release.aab`.
