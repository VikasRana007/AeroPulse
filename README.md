# AeroPulse 🚀 — Production Spaceflight News Android App

**AeroPulse** is a production-grade Android application delivering real-time spaceflight news, articles, and launch updates powered by the **Spaceflight News API v4** (`https://api.spaceflightnewsapi.net/v4/`).

Built with modern Android development best practices: 100% Jetpack Compose, state-driven **Navigation 3 (`androidx.navigation3`)**, strict Unidirectional Data Flow (**MVI architecture**), offline-first caching via **Room & Paging 3**, and a multi-module **Gradle convention plugin** infrastructure.

---

## 🚦 Project Status & Roadmap

- [x] **Phase 1 (Completed):** Version catalog, `build-logic` convention plugins, `:core:logger` (stateless `AppLogger`, `TimberLogger`, `ProductionLogger` with automatic PII data sanitizer, Hilt DI, unit tests), and GitHub Actions CI/CD workflow.
- [x] **Phase 2 (Completed):** Domain business logic (`:domain`), network infrastructure (`:core:network`), Room SSOT database (`:core:database`), Preferences DataStore (`:core:datastore`), and offline-first repositories & `ArticleRemoteMediator` (`:data`).
- [x] **Phase 3 (Completed):** Core MVI contracts (`UiState`, `UiIntent`, `UiEffect`), pure synchronous `Reducer` state machines (`FeedReducer`, `DetailReducer`, `CreateWatchlistReducer`), and Navigation 3 `NavKey` type-safe routes & `Navigator` reactive back-stack holder.
- [x] **Phase 4 (Completed):** `:core:ui_components` (Material 3 tokens, Shimmers, Error composables) + `:feature:feed`, `:feature:detail`, and `:feature:create` Compose screens.
- [x] **Phase 5 (Completed):** Complete unit test suite for ViewModels (`Flow`/debounce behavior), Use Cases, Repositories, and end-to-end MVI state flows.
- [x] **Phase 6 (Completed):** `:feature:bookmarks` Offline Saved Articles module with Deep Link Navigation (`aeropulse://bookmarks` and `https://aeropulse.app/bookmarks`).

---

## 🛠 Core Tech Stack & Verified Toolchain

| Toolchain Component         | Version         | Description                                                       |
|:----------------------------|:----------------|:------------------------------------------------------------------|
| **Android Gradle Plugin**   | `9.0.0`         | AGP 9.0 release configured with build-logic convention plugins    |
| **Gradle Wrapper**          | `9.6.0`         | Cached local distribution (eliminates download timeouts)          |
| **Kotlin (KGP)**            | `2.1.10`        | 100% idiomatic Kotlin with explicit types and coroutines          |
| **KSP Plugin**              | `2.1.10-1.0.31` | Kotlin Symbol Processing for Room & Hilt code generation          |
| **Compose Compiler Plugin** | `2.1.10`        | Jetpack Compose compiler matched to Kotlin version                |
| **Dependency Injection**    | Hilt `2.61`     | `@HiltViewModel` & `@Singleton` constructor injection             |
| **Java JDK**                | `17`            | Standard JVM Target across all 13 modules                         |

- **UI & Navigation:** Jetpack Compose + Material 3 + Navigation 3 (`androidx.navigation3`) + Deep Links
- **Architecture:** Unidirectional Data Flow (**MVI**) with pure synchronous Reducers, explicit `UiIntent` sealed interfaces, and `Channel<UiEffect>` events
- **Offline Storage:** Room Database (`:core:database`) as Single Source of Truth (SSOT) + Paging 3 `ArticleRemoteMediator`
- **Preferences:** Preferences DataStore (`:core:datastore`) for search history, filters, and settings
- **Networking:** Retrofit 2 + OkHttp 4 + Kotlinx Serialization + `NetworkRetryInterceptor` + `safeApiCall`
- **Image Loading:** Coil 3 (`coil-compose`)
- **Build Variants:**
  - `debug`: Logging enabled, development configuration
  - `staging`: `.staging` applicationId suffix, R8 enabled, Timber logging enabled
  - `production`: Debug logs stripped via R8, automatic PII data sanitizer, resource shrinking enabled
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
│   ├── :feature:create          # Mission Watchlist form screen
│   └── :feature:bookmarks       # Offline Bookmarked / Saved Articles screen
└── :core
    ├── :core:logger             # AppLogger interface (TimberLogger for debug/staging, ProductionLogger for release)
    ├── :core:network            # Retrofit API service, OkHttp retry interceptor, safeApiCall, NetworkResult
    ├── :core:database           # Room SSOT database, DAOs, ArticleRemoteKeysEntity
    ├── :core:datastore          # Preferences DataStore for search history & settings
    ├── :core:ui_components      # Material 3 Design System, Shimmer loaders, Error composables, NavKey & DeepLinkHandler
    └── :core:testing            # MainDispatcherRule, Fake repositories, Turbine helpers
```

---

## 🧪 Testing & Build Instructions

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 36 (minSdk 26)

### 📊 Comprehensive Unit Test Results (91/91 Passed 🚀)

| Module                | Test Classes / Coverage Focus                                                                 |           Status           |
|:----------------------|:----------------------------------------------------------------------------------------------|:--------------------------:|
| `:feature:feed`       | `FeedViewModelTest`, `FeedReducerTest`                                                        |      11/11 Passed ✅       |
| `:feature:detail`     | `DetailViewModelTest`, `DetailReducerTest`                                                    |      10/10 Passed ✅       |
| `:feature:create`     | `CreateWatchlistViewModelTest`, `CreateWatchlistReducerTest`                                  |      10/10 Passed ✅       |
| `:feature:bookmarks`  | `BookmarksViewModelTest`, `BookmarksReducerTest`                                              |       6/6 Passed ✅        |
| `:domain`             | Use Cases (`GetArticles`, `Search`, `Refresh`, `GetDetail`, `SaveWatchlist`), Form Validators |      15/15 Passed ✅       |
| `:data`               | `ArticleRepositoryImplTest`, `WatchlistRepositoryImplTest`, `ArticleMappersTest`              |       8/8 Passed ✅        |
| `:core:datastore`     | `UserPreferencesRepositoryTest`                                                               |       3/3 Passed ✅        |
| `:core:logger`        | `AppLoggerTest` (PII Sanitization, Timber/Production loggers)                                 |       5/5 Passed ✅        |
| `:core:network`       | `SafeApiCallTest` & Interceptor tests                                                         |       4/4 Passed ✅        |
| `:core:ui_components` | `NavigatorTest`, `DeepLinkHandlerTest` & UI Component tests                                   |      14/14 Passed ✅       |
| `:app` & `:core`      | Root project context tests                                                                    |       5/5 Passed ✅        |
| **Total**             | **All 13 Modules Verified**                                                                   | **91/91 Passed (100%)** 🎉 |

### Commands

```bash
# Run Unit Tests across all 13 modules (91 tests passing)
./gradlew testStagingUnitTest

# Test Bookmarks Deep Link via adb
adb shell am start -W -a android.intent.action.VIEW -d "aeropulse://bookmarks" com.vikas.aeropulse

# Build Staging APK
./gradlew assembleStaging

# Build Debug APK
./gradlew assembleDebug

# Run Detekt Static Code Analysis
./gradlew detekt
```

---

## 📚 Architectural & Interview Documentation

For a deep technical analysis of architecture selection decisions, Dependency Inversion, RemoteKeys, Paging 3 sequence diagrams, and senior Android interview prep:
- Refer to [ARCHITECTURE.md](file:///Users/vikassingh/Drive/Android_Work_Place/aeropulse_app/ARCHITECTURE.md)

---

## ⚙️ CI/CD Pipeline

Automated with **GitHub Actions** (`.github/workflows/ci-cd.yml`):
- Runs **Detekt** static code analysis on every push & pull request
- Executes `testStagingUnitTest` unit tests across all 13 modules
- Builds `assembleStaging` APK on pull requests
- Bundles `bundleProduction` AAB on main branch merges

---

## 📄 License
Designed & Developed for Spaceflight Enthusiasts.
