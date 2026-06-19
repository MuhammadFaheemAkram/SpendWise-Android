# Interview Notes

These questions use SpendWise as the concrete example. Answers distinguish current implementation from reasonable future improvements.

## Why Use MVVM Here?

MVVM keeps Compose rendering separate from state coordination and data access. Screens receive immutable state and callbacks, ViewModels manage lifecycle-aware state and coroutines, and repositories/use cases handle business and persistence concerns. This makes individual layers easier to test and replace.

## Why Expose Immutable StateFlow?

Only the ViewModel should mutate its state. Exposing `StateFlow` gives the UI an observable current value while preventing composables from changing it directly. It also works naturally with `collectAsStateWithLifecycle` and Compose recomposition.

## Why Use A Repository Pattern?

Repositories hide whether data comes from Room, DataStore, demo seeding, or the fake API. Domain and feature layers depend on stable interfaces, so data-source changes do not spread across the UI.

## Why Add Use Cases Instead Of Calling Repositories Directly?

Use cases give each user operation a clear name and provide a home for reusable rules such as filtering, account balance, budget progress, and report calculations. They also reduce the number of repository details a ViewModel must understand.

## Why Separate DTO, Entity, Domain, And UI Models?

Each model changes for a different reason:

- DTO changes when the API contract changes.
- Entity changes when the database schema changes.
- Domain model changes when business concepts change.
- UI model changes when presentation needs change.

Separation avoids leaking API strings or database constraints into business and UI code. The tradeoff is mapper code, which is worthwhile when boundaries are real and explicit.

## Why Use Room?

Room provides compile-time SQL validation, observable queries, relationship constraints, and a reliable local source of truth. For a finance tracker, structured queries and offline access are more appropriate than keeping records only in memory.

## Why Use DataStore Instead Of Room For Settings?

Currency, theme, notification preference, and budget start day are key-value preferences rather than relational records. DataStore provides asynchronous, Flow-based persistence without creating unnecessary database tables.

## How Is SpendWise Offline-First?

UI flows are backed by Room. Refresh operations call the fake API and persist mapped results locally; they do not hand remote lists directly to Compose. The UI therefore reflects the local database and remains usable without a backend.

## How Does Navigation Work?

Navigation Compose uses route definitions in `SpendWiseRoute` and a graph in `SpendWiseNavHost`. Bottom navigation covers five primary destinations, the drawer exposes the broader feature set, and add/detail routes stay outside bottom navigation. Transaction detail receives an ID as a navigation argument.

## How Does Hilt Help?

Hilt constructs the database, DAOs, API service, repository implementations, use cases, schedulers, and ViewModels. Constructor injection makes dependencies explicit, avoids service locators, and allows tests to instantiate use cases with fakes.

## How Are One-Time Events Handled?

ViewModels use sealed effect types and channels for events such as navigation and snackbars. Durable screen data remains in `StateFlow`; transient effects are collected in `LaunchedEffect` and handled once.

## How Are Loading And Errors Represented?

Feature UI state includes loading/refreshing/error fields, and shared composables render loading, empty, and error states. Flow `catch` handles stream failures, while user actions use `runCatching` and emit snackbar effects on failure.

## How Do Category And Account Delete Rules Work?

Room foreign keys use restricted deletes, and feature logic checks whether categories/accounts are in use before deletion. This protects transaction, budget, and recurring references from becoming invalid.

## How Are Reports Calculated?

Report repositories and use cases aggregate transaction flows for the selected month. They calculate income, expense, net balance, category spending, top category, and highest transaction. The UI maps those domain results into formatted cards and charts.

## What Does WorkManager Do In This Project?

It demonstrates unique scheduled work for recurring reminders. The scheduler enqueues or cancels work based on enabled state and next run date. The current worker only returns success; it does not post a production notification or materialize a transaction.

## How Would You Replace The Fake API With A Real Backend?

Add Retrofit and serialization, implement the existing `FinanceApiService` contract with HTTP endpoints, provide it from `NetworkModule`, and keep repositories responsible for mapping and writing results to Room. A production version would also add authentication, network error models, retry policy, conflict resolution, and sync metadata.

## How Would You Handle Real Offline Sync?

Add pending-operation or sync-status fields, use stable server/client IDs, record local mutations in an outbox, and let WorkManager retry uploads under network constraints. The repository would resolve conflicts and update Room in a transaction, preserving Room as the UI source of truth.

## How Would You Improve Money Handling?

The sample uses `Double` for readability, but production finance code should use integer minor units or a decimal type with explicit rounding rules. Currency-aware formatting and exchange rates would also belong in dedicated domain services.

## How Would You Scale The Project?

Keep the current boundaries, then split stable areas into Gradle modules such as `core:database`, `core:designsystem`, `domain`, `data`, and feature modules. Add build conventions, database migrations, broader test fixtures, real sync, accessibility checks, and CI artifacts only when project size justifies the overhead.

## What Testing Gaps Would You Address First?

Add ViewModel state/effect tests, fake API error tests, DataStore instrumentation tests, WorkManager scheduling tests, and Compose tests for dashboard/transactions/budgets/reports. Turbine would make multi-emission Flow assertions clearer if introduced as a test dependency.
