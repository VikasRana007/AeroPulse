# Project: AeroPulse — Production Spaceflight News Android App
**API Source:** Spaceflight News API v4 (`https://api.spaceflightnewsapi.net/v4/`) — No API key required, Play Store compliant.

## 1. Core Tech Stack & Architectural Rules
- **UI & Navigation:** 100% Jetpack Compose + **Navigation 3 (`androidx.navigation3`)** where the app owns the back stack as an observable `SnapshotStateList<NavKey>`.
- **Architecture:** Strict Unidirectional Data Flow (**MVI**) with a **pure synchronous Reducer** (`(UiState, Result) -> UiState`), `Intent` sealed interfaces for user actions, `Channel<UiEffect>` for one-off navigation/snackbar events, and `:domain` Use Cases + Validators.
- **Dependency Injection:** Hilt (`@HiltViewModel`, `@Singleton` bindings).
- **Offline-First Persistence:** **Room** (`:core:database`) as Single Source of Truth (SSOT) fed by **Paging 3 `RemoteMediator`** + **Preferences DataStore** (`:core:datastore`) for recent search chips, preferred news site filters, and theme settings.
- **Build System:** Included build **`build-logic`** with Gradle Convention Plugins (do NOT use `buildSrc` so incremental build cache stays intact) managing `debug`, `staging` (`.staging` suffix, logging enabled, R8 enabled), and `production` (no suffix, debug logs stripped via R8 `-assumenosideeffects`, resource shrinking enabled).
- **Testing:** JUnit 5 + Kotlin Coroutines Test + Turbine for pure `Reducer` and `Flow` state-transition tests.

## 2. Multi-Module Dependency Graph (Strict Boundaries)
- `:app` — Application class, Hilt root, Nav3 `NavDisplay` host, `BuildConfig` wiring.
- `:feature:feed` — Paginated article feed, debounced search (`350ms`), pull-to-refresh, Loading/Empty/Error/Retry states. Depends ONLY on `:domain` and `:core:*`.
- `:feature:detail` — Article & launch detail screen via type-safe `NavKey.ArticleDetail(articleId: Int)`. Depends ONLY on `:domain` and `:core:*`.
- `:feature:create` — Validated "Create Mission Watchlist / Launch Note" form screen persisting locally to Room. Depends ONLY on `:domain` and `:core:*`.
- `:domain` — Pure Kotlin module (zero Android imports): Entities, Repository interfaces, Use Cases, Form Validators, and sealed `AppError` taxonomy.
- `:data` — Implements `:domain` interfaces: Retrofit SNAPI v4 service, Room SSOT sync, Paging 3 `RemoteMediator`, DataStore repository, DTO-to-Domain mappers.
- `:core:logger` — `AppLogger` interface; `staging`/`debug` binds `TimberLogger`, `production` binds `ProductionLogger` (no-op debug logs + crash reporting hook) with `consumer-rules.pro`.
- `:core:network` — OkHttp client with exponential backoff retry interceptor, Kotlinx Serialization converter, and `AppError` mapper.
- `:core:database` — Room Database, Article/RemoteKeys/Watchlist DAOs, TypeConverters.
- `:core:datastore` — Preferences DataStore manager for search history, filter preferences, and user settings.
- `:core:ui` — Material 3 Design System, Shimmer loaders, Error/Empty state composables.
- `:core:testing` — `MainDispatcherRule`, Fake repositories, Turbine helpers.
- `build-logic` — Convention plugins (`aeropulse.android.application`, `aeropulse.android.library`, `aeropulse.android.compose`, `aeropulse.android.hilt`).

## 3. Execution Roadmap (Execute Phase-by-Phase)
- **Phase 1 (Current Task):**
    1. Update `gradle/libs.versions.toml` with Compose BOM, Navigation 3, Hilt, Room, DataStore, Retrofit, Kotlinx Serialization, Paging 3, Timber, Detekt, JUnit 5, and Turbine.
    2. Set up `build-logic` included build with `BuildTypeConfig.kt` (`debug`, `staging`, `production` with `API_BASE_URL` and `ENABLE_LOGGING` `BuildConfig` fields) and convention plugins.
    3. Create `:core:logger` with `AppLogger` interface, `src/staging` (`TimberLogger`), `src/production` (`ProductionLogger`), and `consumer-rules.pro`.
    4. Add `.github/workflows/ci-cd.yml` running `detekt`, `testStagingUnitTest`, `assembleStaging` (on PRs), and `bundleProduction` (on `main`).
- **Phase 2:** `:domain` models/use cases/validators, `:core:network`, `:core:database`, `:core:datastore`, and `:data` repository implementations.
- **Phase 3:** Core MVI contracts (`UiState`, `UiIntent`, `UiEffect`, pure `Reducer`) + Navigation 3 `NavKey` routes & back-stack holder.
- **Phase 4:** `:core:ui` + `:feature:feed`, `:feature:detail`, and `:feature:create` Compose screens.
- **Phase 5:** Unit test suite for pure `Reducer` transitions, Use Cases, and ViewModel `Flow`/debounce behavior.

- **Public APIs Github** "https://github.com/public-apis/public-apis"
  AeroPulse
  ├── :app                      # App entry point & Hilt container
  ├── build-logic               # Included build for Gradle Convention Plugins
  ├── :domain                   # Pure Kotlin domain (Entities, Repositories, Use Cases, Validators)
  ├── :data                     # Data implementations (Retrofit, Room SSOT, RemoteMediator)
  ├── :feature
  │   ├── :feature:feed         # Paginated news feed & debounced search
  │   ├── :feature:detail       # Article & launch detail view
  │   └── :feature:create       # Mission Watchlist form screen
  └── :core
  ├── :core:logger          # AppLogger interface (Timber / Production loggers)
  ├── :core:network         # OkHttp client & Retrofit service
  ├── :core:database        # Room DB, DAOs & TypeConverters
  ├── :core:datastore       # Preferences DataStore manager
  ├── :core:ui_components   # Material 3 Design System & Shimmers
  └── :core:testing         # Coroutines & Turbine test rules