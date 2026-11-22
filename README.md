# SpendWise

SpendWise is an open-source Android personal finance tracker built as a portfolio-quality sample app. It demonstrates modern Android engineering with Kotlin, Jetpack Compose, Material 3, MVVM, clean architecture-inspired layering, Hilt, Coroutines, Flow, StateFlow, Room, DataStore Preferences, Retrofit + OkHttp + kotlinx.serialization, WorkManager, and automated tests.

**Backed by the SpendWise API.** The app talks to the [SpendWise API](../../BitFuse/Python/spendwise-api) (FastAPI + PostgreSQL): login, categories, accounts, transactions, budgets, recurring rules and settings live on the server, which also calculates the dashboard, reports, budget progress and account balances. Room is a cache of server data, so screens still show the last data offline. See [docs/BACKEND_INTEGRATION.md](docs/BACKEND_INTEGRATION.md).

## Project Status

The seven planned implementation phases are complete. SpendWise is a working portfolio sample with offline data, CRUD flows, reports, recurring reminders, persisted settings, tests, CI, and learning documentation. Planned extensions are listed in the roadmap rather than presented as existing features.

## Feature Overview

- Dashboard with monthly balance, income, expenses, remaining budget, recent transactions, and category analytics
- Transactions list with search, filtering, sorting, detail, edit, and delete flows
- Add transaction form with validation, category/account selection, date selection, and notes
- Budgets by category with progress and over-budget states
- Categories management with default and custom category support
- Accounts management with calculated balance summaries
- Monthly reports with income versus expense, top category, highest transaction, and simple charts
- Recurring transactions with weekly/monthly recurrence and WorkManager-based reminder simulation
- Settings backed by DataStore for currency, dark mode, notifications, monthly budget start day, and demo reset
- Offline-first Room database with fake API refresh simulation

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3
- Navigation Compose
- MVVM with immutable `StateFlow` UI state
- Hilt dependency injection
- Kotlin Coroutines and Flow
- Room
- DataStore Preferences
- WorkManager
- Fake Retrofit-style API services
- JUnit, coroutine tests, Room instrumentation tests, fake repositories, and Compose UI tests

## Screens

SpendWise includes these top-level and detail experiences:

- Dashboard
- Transactions
- Add transaction
- Transaction detail
- Budgets
- Categories
- Accounts
- Reports
- Recurring transactions
- Settings
- About

Screenshots are tracked in [docs/SCREENSHOTS.md](docs/SCREENSHOTS.md).

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Testing](docs/TESTING.md)
- [Data model](docs/DATA_MODEL.md)
- [Backend integration (real API, login, tokens, BigDecimal money)](docs/BACKEND_INTEGRATION.md)
- [Fake API simulation (historical, replaced in step 8A)](docs/API_SIMULATION.md)
- [Learning notes](docs/LEARNING_NOTES.md)
- [Interview notes](docs/INTERVIEW_NOTES.md)
- [Roadmap](docs/ROADMAP.md)
- [Phase 1 summary](docs/PHASE_1_SUMMARY.md)
- [Phase 2 summary](docs/PHASE_2_SUMMARY.md)
- [Phase 3 summary](docs/PHASE_3_SUMMARY.md)
- [Phase 4 summary](docs/PHASE_4_SUMMARY.md)
- [Phase 5 summary](docs/PHASE_5_SUMMARY.md)
- [Phase 6 summary](docs/PHASE_6_SUMMARY.md)
- [Phase 7 summary](docs/PHASE_7_SUMMARY.md)

## Architecture Overview

SpendWise follows a clean MVVM-style architecture. Composables are mostly stateless, ViewModels expose immutable `StateFlow`, UI events are sent through ViewModel functions, use cases contain business operations, repositories hide local and fake remote data sources, and mappers convert between DTO, entity, domain, and UI models.

```text
Compose UI
   |
ViewModel
   |
UseCase
   |
Domain repository interface
   |
Data repository implementation
   |
Room database + DataStore + FakeFinanceApiService
```

More detail is available in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Package Structure

```text
co.bitfuse.spendwise/
  SpendWiseApp.kt
  MainActivity.kt
  core/
    database/
    datastore/
    designsystem/
    navigation/
    network/
  data/
    account/
    budget/
    category/
    mapper/
    recurring/
    repository/
    settings/
    transaction/
  domain/
    model/
    repository/
    usecase/
  feature/
    accounts/
    addtransaction/
    budgets/
    categories/
    dashboard/
    recurring/
    reports/
    settings/
    transactiondetail/
    transactions/
  di/
```

## How To Run

1. Start the SpendWise API on port 8001 (in `~/BitFuse/Python/spendwise-api`: `fastapi dev app/main.py --port 8001`).
2. Open the project in Android Studio and let Gradle sync.
3. Run the `app` configuration on an emulator. The app reaches the Mac at `http://10.0.2.2:8001/api/v1/`.
4. Log in as `demo@spendwise.app` (password: `DEMO_USER_PASSWORD` in the API's `.env`), or create an account.

On a physical phone, pass your Mac's Wi-Fi address:
`./gradlew installDebug -PspendWiseApiBaseUrl=http://192.168.x.x:8001/api/v1/`

Terminal commands:

```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

## Network Layer

`core/network` holds the real API: `SpendWiseApi` (data, with tokens) and `AuthApi` (login, register, refresh, logout, without tokens), both on Retrofit + OkHttp + kotlinx.serialization. `core/auth` holds the session: tokens encrypted with an Android Keystore key, an `AuthInterceptor` that adds the bearer token, and a `TokenAuthenticator` that refreshes it silently on a 401. The fake API (`FakeFinanceApiService`) was removed in step 8A.

See [docs/BACKEND_INTEGRATION.md](docs/BACKEND_INTEGRATION.md).

## Storage: Room As A Cache

The server is the source of truth. Room is a cache of the server's data: screens read from Room (so they work offline), writes go to the server first and the server's answer is saved in Room, and a refresh replaces the cached tables. The cache has no foreign keys and is simply rebuilt when its schema changes. It is wiped on login and logout, so a second user never sees the first user's data. Screens the server calculates (dashboard, monthly report) keep the last answer per month in an `api_snapshots` table, so they also work offline.

Settings are stored separately in DataStore Preferences. Dark mode is observed at the app root and applied through the Compose theme.

See [docs/DATA_MODEL.md](docs/DATA_MODEL.md).

## Tests

Tests are organized by layer:

- Unit tests for use cases, validation, aggregation, reports, settings, filtering, and sorting
- Room instrumentation tests for DAO insert/read/update/delete behavior
- Compose UI tests for form validation and settings rendering
- Fake repositories for domain-level tests

Run checks from the terminal:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:lintDebug
```

See [docs/TESTING.md](docs/TESTING.md).

## Roadmap

- Add richer chart interactions and visual polish
- Add import/export formats beyond the current fake report action
- Add optional biometric app lock
- Add recurring transaction materialization into real transactions
- Add multi-currency conversion with a real exchange-rate API
- Add screenshot assets for store/GitHub presentation

See [docs/ROADMAP.md](docs/ROADMAP.md).

## Contributing

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md), [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md), and [SECURITY.md](SECURITY.md) before opening an issue or pull request.

## License

SpendWise is available under the [MIT License](LICENSE).
