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
- `:core:ui_components` — Material 3 Design System, Shimmer loaders, Error/Empty state composables.
- `:core:testing` — `MainDispatcherRule`, Fake repositories, Turbine helpers.
- `build-logic` — Convention plugins (`aeropulse.android.application`, `aeropulse.android.library`, `aeropulse.android.compose`, `aeropulse.android.hilt`).

## 3. Verified Toolchain Matrix (Coordinated Baseline)
| Toolchain Component             | Version         | Purpose / Compatibility Notes                                   |
|:--------------------------------|:----------------|:----------------------------------------------------------------|
| **Android Gradle Plugin (AGP)** | `9.0.0`         | Matches Hilt 2.61 requirements & AGP 9 build type API.          |
| **Gradle Wrapper**              | `9.6.0`         | Cached local distribution (prevents network download timeouts). |
| **Kotlin (KGP)**                | `2.1.10`        | Fully supported on AGP 9.0.0 & Gradle 8.12.                     |
| **KSP Plugin**                  | `2.1.10-1.0.31` | Matches Kotlin 2.1.10 for Room compiler & Hilt code gen.        |
| **Compose Compiler Plugin**     | `2.1.10`        | Matched to Kotlin version.                                      |
| **Hilt**                        | `2.61`          | Latest Hilt DI release.                                         |
| **Java JDK**                    | `17`            | Standard JVM Target across all modules.                         |

## 4. Execution Roadmap
- **Phase 1 (Completed):** Version catalog, `build-logic` convention plugins, `:core:logger` (AppLogger, Timber, ProductionLogger, Hilt module, unit tests), and CI/CD workflow.
- **Phase 2:** `:domain` models/use cases/validators, `:core:network`, `:core:database`, `:core:datastore`, and `:data` repository implementations.
- **Phase 3:** Core MVI contracts (`UiState`, `UiIntent`, `UiEffect`, pure `Reducer`) + Navigation 3 `NavKey` routes & back-stack holder.
- **Phase 4:** `:core:ui_components` + `:feature:feed`, `:feature:detail`, and `:feature:create` Compose screens.
- **Phase 5:** Unit test suite for pure `Reducer` transitions, Use Cases, and ViewModel `Flow`/debounce behavior.
