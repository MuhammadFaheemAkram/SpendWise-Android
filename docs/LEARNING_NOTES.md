# Learning Notes

SpendWise is useful as a learning project because the same finance data travels through several Android architecture layers. These notes explain the concepts demonstrated by the code and where to look for them.

## MVVM

Model-View-ViewModel separates rendering from state coordination and business/data access.

- View: Compose screens in `feature/*` render UI state and forward events.
- ViewModel: Hilt ViewModels combine flows, launch coroutines, validate user actions, and expose immutable screen state.
- Model: Domain models, use cases, repositories, Room, DataStore, and the fake API represent application data and behavior.

This separation makes a screen easier to preview and test because the stateless content composable does not need to know how data was loaded.

## Jetpack Compose

SpendWise uses declarative UI. A composable describes what should be visible for the current state instead of manually updating views.

Examples include:

- `LazyColumn` transaction and management lists
- Material 3 cards, dialogs, chips, switches, date picker, and navigation components
- `Canvas`-based report visuals
- Stateless content composables that receive values and callbacks
- Shared components in `core/designsystem/component`

The central Compose idea is: state changes, then the relevant UI recomposes.

## StateFlow

ViewModels expose immutable `StateFlow` values such as dashboard, transaction, budget, recurring, and settings UI state.

Why this matters:

- A screen has one observable source of truth.
- State has an initial value.
- Multiple Room or local flows can be combined into one screen state.
- Mutable implementation details remain private to the ViewModel.

Screens collect state with `collectAsStateWithLifecycle`, which stops unnecessary collection when the UI is not active.

## Coroutines

Suspend repository and use case calls run from `viewModelScope`. This connects asynchronous work to the ViewModel lifecycle.

SpendWise uses coroutines for:

- Fake network delay
- Room and DataStore operations
- Refresh and CRUD actions
- One-time effect channels
- WorkManager's `CoroutineWorker`

`runCatching` is used around user-triggered operations so failures can become snackbar effects instead of uncaught exceptions.

## Repository Pattern

Domain repository interfaces describe what the app can do without exposing how it is done. Implementations hide DAOs, DTO mapping, fake API calls, and demo seeding.

For example, a ViewModel asks `TransactionRepository` to observe or save transactions. It does not import `TransactionDao` or `FakeFinanceApiService`.

This makes a future real API implementation possible without rewriting feature screens.

## Use Cases

Use cases give features a business-oriented API. Some delegate one repository operation; others contain calculations or filtering rules.

Examples:

- `ObserveTransactionsUseCase`
- `FilterTransactionsUseCase`
- `CalculateBudgetProgressUseCase`
- `CalculateAccountBalanceUseCase`
- `GenerateMonthlyReportUseCase`
- `ResetDemoDataUseCase`

Use cases are especially valuable when logic is shared, has multiple inputs, or deserves direct unit tests.

## Hilt

Hilt creates and connects application dependencies.

- `SpendWiseApp` enables Hilt for the application.
- `@AndroidEntryPoint` gives `MainActivity` access to Hilt ViewModels.
- `DatabaseModule` provides Room and DAOs.
- `NetworkModule` provides the fake `FinanceApiService`.
- `RepositoryModule` binds domain interfaces to data implementations.
- `@HiltViewModel` enables constructor injection for ViewModels.

Constructor injection makes dependencies visible and reduces manual object construction.

## Room

Room is the source of truth for finance records. It stores:

- Transactions
- Categories
- Accounts
- Budgets
- Recurring transactions

Foreign keys protect relationships. For example, a transaction references both a category and an account, and deleting a referenced record is restricted. DAO observation methods return `Flow`, allowing the UI to react to database changes.

## DataStore

DataStore Preferences stores small application settings rather than relational finance records:

- Currency code
- Dark mode
- Notification preference
- Monthly budget start day
- First-launch and demo-data flags

`AppSettingsViewModel` observes dark mode at the activity level so the selected theme applies across navigation destinations and survives restarts.

## Navigation Compose

`SpendWiseRoute` defines destination routes and labels. `SpendWiseNavHost` owns the navigation graph, bottom navigation, drawer, top bar, and add-transaction floating action button.

Top-level destinations use the bottom bar or drawer. Form/detail destinations use navigation arguments and a back button without appearing in bottom navigation.

## One-Time Effects

Navigation and snackbars should happen once, unlike durable UI state. SpendWise models these with sealed effect interfaces and buffered channels exposed as flows.

Examples include navigating back after a successful save and showing a snackbar after resetting demo data.

## Offline-First Data

The UI observes Room, not the fake API directly. Refresh calls fetch fake remote DTOs and write mapped data into Room. Room then emits updated rows to the repository and ViewModel.

This pattern gives the local database authority over what the user sees and provides a clear path toward a real sync implementation.

## WorkManager Simulation

Recurring transactions use `RecurringReminderScheduler` to enqueue unique one-time work. Enabled items schedule work for their next run date; disabling or deleting an item cancels that unique work.

`RecurringReminderWorker` currently returns success and does not post a real notification or create a real transaction. Those are future improvements, not existing behavior.

## Testing

The project demonstrates several test levels:

- Pure unit tests for validators, filtering, sorting, calculations, and use cases
- Fake repositories for domain contract tests
- In-memory Room instrumentation tests for DAO behavior and relationships
- Compose UI tests for form validation and settings content

Dedicated ViewModel, DataStore, fake API, and WorkManager tests remain good next steps.

## Suggested Study Path

1. Start with domain models such as `Transaction`, `Money`, and `Budget`.
2. Follow one DAO entity through its mapper and repository.
3. Read the matching observe/use case.
4. Inspect how the feature ViewModel creates UI state.
5. Read the stateless content composable.
6. Finish with the tests for that behavior.
