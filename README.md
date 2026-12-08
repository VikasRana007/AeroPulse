# AeroPulse 🚀 — Spaceflight News Android App

**AeroPulse** is a production-grade Android application delivering real-time spaceflight news, articles, and launch updates powered by the **Spaceflight News API v4** (`https://api.spaceflightnewsapi.net/v4/`).

Built with modern Android development best practices: 100% Jetpack Compose, state-driven **Navigation 3 (`androidx.navigation3`)**, strict Unidirectional Data Flow (**MVI architecture**), offline-first caching via **Room & Paging 3**, and a multi-module **Gradle convention plugin** infrastructure.

---

## 🛠 Core Tech Stack & Architecture

- **Language:** 100% Kotlin
- **UI Framework:** Jetpack Compose + Material 3 Design System
- **Navigation:** Navigation 3 (`androidx.navigation3`) with observable back-stack state
- **Architecture:** Unidirectional Data Flow (**MVI**) with pure synchronous Reducers, explicit `UiIntent` sealed interfaces, and `Channel<UiEffect>` events
- **Dependency Injection:** Hilt (`@HiltViewModel`, `@Singleton`)
- **Offline-First Storage:** Room Database (`:core:database`) as Single Source of Truth (SSOT) + Paging 3 `RemoteMediator`
- **Preferences:** Preferences DataStore (`:core:datastore`) for search history, filters, and settings
- **Networking:** Retrofit 2 + OkHttp 4 + Kotlinx Serialization
- **Build Infrastructure:** Included build (`build-logic`) with Gradle Convention Plugins
- **Build Variants:**
  - `debug`: Logging enabled, development configuration
  - `staging`: `.staging` applicationId suffix, R8 enabled, Timber logging enabled
  - `production`: Debug logs stripped via R8, resource shrinking enabled
- **Testing & Quality:** JUnit 5, Coroutines Test, Turbine, Detekt static analysis, GitHub Actions CI/CD

---

## 📦 Multi-Module Architecture

```
AeroPulse
├── :app                   # Application root, Hilt entry point, NavDisplay host
├── :build-logic           # Gradle convention plugins (Application, Library, Compose, Hilt)
├── :core
│   ├── :core:logger       # AppLogger interface (TimberLogger for staging/debug, ProductionLogger for release)
│   ├── :core:network      # Retrofit API service, OkHttp retry interceptor, AppError mapping (Phase 2)
│   ├── :core:database     # Room SSOT database, DAOs, TypeConverters (Phase 2)
│   ├── :core:datastore    # Preferences DataStore for search history & settings (Phase 2)
│   ├── :core:ui           # Material 3 Design System, Shimmer loaders, Error composables (Phase 4)
│   └── :core:testing      # MainDispatcherRule, Fake repositories, Turbine helpers (Phase 5)
├── :domain                # Pure Kotlin module: Entities, Repository Interfaces, Use Cases (Phase 2)
├── :data                  # Data implementation: RemoteMediator, DTO mappers, Repositories (Phase 2)
└── :feature
    ├── :feature:feed      # Paginated spaceflight news feed & search (Phase 4)
    ├── :feature:detail    # Article & launch detail view (Phase 4)
    └── :feature:create    # Mission Watchlist & Launch Notes form (Phase 4)
```

---

## 🚦 Build & Setup Instructions

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 36 (minSdk 26)

### Build Commands

```bash
# Build Staging APK
./gradlew assembleStaging

# Run Unit Tests
./gradlew testStagingUnitTest

# Run Detekt Lint Analysis
./gradlew detekt
```

---

## ⚙️ CI/CD Pipeline

Automated with **GitHub Actions** (`.github/workflows/ci-cd.yml`):
- Runs **Detekt** static code analysis on every push & pull request
- Executes `testStagingUnitTest` unit tests
- Builds `assembleStaging` APK on pull requests
- Bundles `bundleProduction` AAB on main branch merges

---

## 📄 License
Designed & Developed for Spaceflight Enthusiasts.
