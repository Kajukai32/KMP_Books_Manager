# CMP Bookpedia

A cross-platform book catalog app built with **Kotlin Multiplatform** and **Compose Multiplatform**, sharing 100% of the UI and business logic across **Android, Desktop (JVM), and iOS**.

> **Disclaimer:** This is **not a production-oriented app**. It is a personal practice project built to learn and experiment with Compose Multiplatform, KMP libraries, and testing strategies. Expect rough edges, missing polish, and non-production decisions throughout.

## Features

- **Book search** powered by the [Open Library](https://openlibrary.org/) API, with debounced queries and minimum-length handling
- **Search results & favorites tabs**
- **Favorites** persisted locally with Room, surviving app restarts
- **Book details**: cover, authors, languages, rating/pages/editions chips, and synopsis (fetched local-first, falling back to remote)
- **Graceful error handling** for the unreliable Open Library API: request timeouts, rate limiting (HTTP 429), server errors, no internet, and malformed responses are all mapped to user-facing messages instead of crashes

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.0.21 |
| UI | Compose Multiplatform 1.7.0 (Material 3) |
| Architecture | MVVM + unidirectional data flow (state/action pattern) |
| Dependency Injection | Koin 4.0.0 |
| Networking | Ktor 3.0.0 + kotlinx.serialization |
| Persistence | Room 2.7.0 (KMP) with `BundledSQLiteDriver` |
| Image Loading | Coil 3 |
| Navigation | JetBrains navigation-compose multiplatform |

### Project Structure

```
composeApp/src/
├── commonMain/        # Shared code (UI, ViewModels, repository, network, database)
│   └── book/
│       ├── data/      # Ktor data source, Room DB/DAO, DTOs, mappers
│       ├── domain/    # Models, repository interface, Result/Error types
│       └── presentation/  # Screens, ViewModels, components
├── androidMain/       # Android entry point + platform module
├── desktopMain/       # Desktop entry point + platform module
└── iosMain/           # iOS entry point + platform module
```

Platform-specific differences (database factory, HTTP engine) are handled with `expect`/`actual` declarations wired through Koin.

## Testing

The project has a test suite focused on proving the shared logic works end-to-end. Tests run on the JVM (desktop target); `commonTest` suites also compile for every target.

| Test class | Source set | Tests | Covers |
|---|---|---|---|
| `BookListViewModelTest` | commonTest | 9 | Debounced search, min-length rules, error messages, tabs, favorites add/remove, job cancellation |
| `BookDetailViewModelTest` | commonTest | 6 | Description fetch/error, favorite toggle, book selection, loading state |
| `KtorRemoteBookDataSourceTest` | commonTest | 11 | Request shape, JSON parsing (incl. polymorphic `description`), timeout/DNS simulation, HTTP error mapping — all via Ktor `MockEngine`, zero real network |
| `BookMappersTest` | commonTest | 9 | ID normalization, cover URL fallback chain, null defaults, entity↔domain round-trip |
| `KoinModulesTest` | desktopTest | 5 | Every DI binding resolves, including parameterized ViewModels |
| `FavoriteBookDaoTest` | desktopTest | 7 | Room DAO CRUD against a real on-disk database |
| `BookRepositoryIntegrationTest` | desktopTest | 10 | Repository with real Room + fake remote |
| `BookDetailViewModelIntegrationTest` | desktopTest | 6 | ViewModel against real database end-to-end |

**Total: 63 tests**

Notable practices used in the suite:

- **JUnit 4** (via `kotlin-test`) and `kotlinx-coroutines-test` with virtual-time dispatchers
- **Room under virtual time**: query execution bound to the test dispatcher via `setQueryCoroutineContext(...)` so ViewModel integration tests stay deterministic
- **No real network anywhere**: timeouts, DNS failures, rate limits, and malformed payloads are simulated deterministically with Ktor's `MockEngine`

The test suite paid for itself during development by catching two real bugs:

1. Malformed/missing-field JSON from the API crashed the app instead of returning a `SERIALIZATION_ERROR` result
2. Books without a publish year displayed a literal `"null"` string due to a mapper bug

### Running the tests

```bash
./gradlew :composeApp:desktopTest   # runs commonTest + desktopTest on the JVM
./gradlew :composeApp:allTests      # runs every target that has tests
```

Or from Android Studio: open any test class and use the gutter run icons (choose the *desktop* target).

## Running the App

Open the project root in **Android Studio** (or IntelliJ IDEA with the Compose Multiplatform plugin) and pick a run configuration:

- **Android**: `composeApp` configuration on an emulator/device
- **Desktop**: `composeApp [desktop]` main class `MainKt`
- **iOS**: `iosApp` configuration on a simulator (macOS required)

## Acknowledgments

This project started as a hands-on exercise following the **[Philipp Lackner](https://www.youtube.com/@PhilippLackner)** YouTube channel and his Compose Multiplatform / Bookpedia tutorial series — all credit to him for the original app concept, architecture guidance, and base material. The project was then extended well beyond the tutorial with integration/unit testing, DI verification, and reliability fixes of my own.
