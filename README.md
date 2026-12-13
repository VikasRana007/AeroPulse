# AeroPulse 🚀 — Spaceflight News Android App

**AeroPulse** is a production-grade Android application delivering real-time spaceflight news, articles, and launch updates powered by the **Spaceflight News API v4** (`https://api.spaceflightnewsapi.net/v4/`).

Built with modern Android development best practices: 100% Jetpack Compose, state-driven **Navigation 3 (`androidx.navigation3`)**, strict Unidirectional Data Flow (**MVI architecture**), offline-first caching via **Room & Paging 3**, and a multi-module **Gradle convention plugin** infrastructure.

---

## 🛠 Core Tech Stack & Verified Toolchain

| Toolchain Component         | Version         | Description                                                       |
|:----------------------------|:----------------|:------------------------------------------------------------------|
| **Android Gradle Plugin**   | `9.0.0`         | Latest AGP release configured with build-logic convention plugins |
| **Gradle Wrapper**          | `9.6.0`         | Cached local distribution (prevents network download timeouts)    |
| **Kotlin (KGP)**            | `2.1.10`        | 100% idiomatic Kotlin with explicit types and coroutines          |
| **KSP Plugin**              | `2.1.10-1.0.31` | Kotlin Symbol Processing for Room & Hilt code generation          |
| **Compose Compiler Plugin** | `2.1.10`        | Jetpack Compose compiler matched to Kotlin version                |
| **Dependency Injection**    | Hilt `2.61`     | `@HiltViewModel` & `@Singleton` constructor injection             |
| **Java JDK**                | `17`            | Standard JVM Target across all 12 modules                         |

- **UI & Navigation:** Jetpack Compose + Material 3 + Navigation 3 (`androidx.navigation3`)
- **Architecture:** Unidirectional Data Flow (**MVI**) with pure synchronous Reducers, explicit `UiIntent` sealed interfaces, and `Channel<UiEffect>` events
- **Offline Storage:** Room Database (`:core:database`) as Single Source of Truth (SSOT) + Paging 3 `RemoteMediator`
- **Preferences:** Preferences DataStore (`:core:datastore`) for search history, filters, and settings
- **Networking:** Retrofit 2 + OkHttp 4 + Kotlinx Serialization
- **Image Loading:** Coil 3 (`coil-compose`)
- **Build Variants:**
  - `debug`: Logging enabled, development configuration
  - `staging`: `.staging` applicationId suffix, R8 enabled, Timber logging enabled
  - `production`: Debug logs stripped via R8, resource shrinking enabled
- **Testing & Quality:** JUnit 5, Coroutines Test, Turbine, Detekt static analysis, GitHub Actions CI/CD

---

## 📦 Multi-Module Architecture

```
AeroPulse
├── :app                         # Application root, Hilt entry point, NavDisplay host
├── :build-logic                 # Included build for Gradle convention plugins
├── :domain                      # Pure Kotlin module: Entities, Repository Interfaces, Use Cases, Validators
├── :data                        # Data implementation: RemoteMediator, DTO mappers, Repositories
├── :feature
│   ├── :feature:feed            # Paginated spaceflight news feed & debounced search
│   ├── :feature:detail          # Article & launch detail view
│   └── :feature:create          # Mission Watchlist form screen
└── :core
    ├── :core:logger             # AppLogger interface (TimberLogger for debug/staging, ProductionLogger for release)
    ├── :core:network            # Retrofit API service, OkHttp retry interceptor, AppError mapping
    ├── :core:database           # Room SSOT database, DAOs, TypeConverters
    ├── :core:datastore          # Preferences DataStore for search history & settings
    ├── :core:ui_components      # Material 3 Design System, Shimmer loaders, Error composables
    └── :core:testing            # MainDispatcherRule, Fake repositories, Turbine helpers
```

---

## 🚦 Build & Setup Instructions

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 36 (minSdk 26)

### Build & Test Commands

```bash
# Build Staging APK
./gradlew assembleStaging

# Run Unit Tests across all modules
./gradlew testStagingUnitTest

# Run Detekt Lint Analysis
./gradlew detekt
```

---

## ⚙️ CI/CD Pipeline

Automated with **GitHub Actions** (`.github/workflows/ci-cd.yml`):
- Runs **Detekt** static code analysis on every push & pull request
- Executes `testStagingUnitTest` unit tests across all 12 modules
- Builds `assembleStaging` APK on pull requests
- Bundles `bundleProduction` AAB on main branch merges

---

## 📄 License
Designed & Developed for Spaceflight Enthusiasts.
