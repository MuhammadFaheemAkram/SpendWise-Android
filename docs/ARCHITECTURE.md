# Architecture

SpendWise uses MVVM with clean architecture-inspired boundaries. The goal is not to add ceremony for its own sake, but to keep UI, business rules, persistence, and fake networking easy to test and explain.

## Why MVVM

MVVM fits Jetpack Compose well:

- Composables render immutable state and send user events upward.
- ViewModels survive configuration changes and expose `StateFlow`.
- Use cases keep business operations out of UI code.
- Repositories hide Room, DataStore, fake API, and seeding details.

## Layers

```text
feature/*
  Compose screens, UI state, UI models, ViewModels

domain/*
  Business models, repository interfaces, use cases

data/*
  Repository implementations, mappers, fake data seeding, WorkManager helpers

core/*
  Room database, DataStore, fake network API, design system, navigation

di/*
  Hilt modules
```

## UI Layer

Feature packages contain Compose screens and reusable UI models. Route-level composables obtain Hilt ViewModels, collect state with `collectAsStateWithLifecycle`, and pass values and event callbacks to mostly stateless content composables.

Shared Material 3 components live in `core/designsystem`. They include finance cards, fields, filters, navigation bars, loading/empty/error states, and confirmation dialogs.

## ViewModel Layer

Each feature ViewModel coordinates screen state and user events. Mutable flows and effect channels stay private; the public API is immutable `StateFlow` plus event functions such as `saveTransaction`, `selectCurrency`, or `deleteBudget`.

ViewModels use `viewModelScope` for coroutine work and combine repository-backed flows into screen-specific state. They format only presentation-specific data and delegate validation or financial rules to validators and use cases.

## Domain And Use Case Layer

`domain/model` contains framework-independent business models. `domain/repository` defines contracts, and `domain/usecase` exposes focused operations such as observing transactions, calculating budget progress, generating monthly reports, or updating settings.

Simple pass-through use cases make dependencies explicit at the feature boundary. Calculation use cases hold reusable business rules that can be tested without Android framework classes.

## Repository Layer

Repository implementations in `data/repository` coordinate fake remote responses, Room DAOs, demo seeding, and aggregation. Feature code depends on domain interfaces rather than concrete DAOs or API classes.

Read operations generally return Room-backed `Flow`. Refresh operations fetch fake API DTOs, map them, and write them to Room. CRUD operations keep persistence details behind the repository contract.

## Data Layer

Room stores transactions, categories, accounts, budgets, and recurring transactions. DataStore Preferences stores app settings. `FakeFinanceApiService` simulates remote calls, and mapper functions keep DTOs, entities, and domain models separate.

## Data Flow

```text
User action
   |
Composable callback
   |
ViewModel function
   |
UseCase
   |
Repository interface
   |
Repository implementation
   |
Room / DataStore / FakeFinanceApiService
   |
Flow emission
   |
ViewModel StateFlow
   |
Composable recomposition
```

Example: saving a transaction starts in `AddTransactionScreen`, validates in `TransactionFormValidator`, calls `AddTransactionUseCase`, delegates to `TransactionRepository`, writes to Room, and then the transaction list observes the updated Room flow.

## DTO vs Entity vs Domain vs UI Model

- DTOs live under `data/*` and represent fake remote API payloads.
- Entities live under `core/database/entity` and represent persisted Room rows.
- Domain models live under `domain/model` and represent business concepts such as `Transaction`, `Money`, `Budget`, and `MonthlyReport`.
- UI models live inside feature packages when formatted text, selection state, or screen-specific derived data improves readability.

Mappers in `data/mapper` translate between DTO, entity, and domain objects. Feature mappers translate domain models to UI models when needed.

## StateFlow

ViewModels expose immutable state:

```kotlin
val uiState: StateFlow<DashboardUiState>
```

Mutable flows stay private inside ViewModels. Screens collect with `collectAsStateWithLifecycle`, which keeps collection lifecycle-aware.

## One-Time UI Effects

One-time effects such as snackbars and navigation events use sealed effect types and channels. This avoids encoding transient events inside long-lived UI state.

Examples:

- `AddTransactionEffect.NavigateBack`
- `SettingsEffect.ShowSnackbar`
- `RecurringEffect.ShowSnackbar`

## Loading, Empty, And Error States

Feature UI state models carry loading, refreshing, empty-data, and error information. Shared `LoadingState`, `EmptyState`, and `ErrorState` composables render consistent feedback. ViewModels use flow `catch` blocks and `runCatching` around suspend operations to convert failures into state or one-time snackbar effects.

## Offline-First Approach

Room is the source of truth for finance data. Repository refresh methods call the fake API and persist results locally. Screens observe Room-backed flows, so the UI works offline after demo data is available.

DataStore stores app settings separately because preferences do not belong in relational finance tables.

## Dependency Injection

Hilt wires app dependencies:

- `DatabaseModule` provides Room and DAOs.
- `NetworkModule` provides `FinanceApiService`.
- `RepositoryModule` binds domain repository interfaces to data implementations.

This keeps feature ViewModels depending on use cases rather than concrete persistence or network classes.

## Navigation Structure

Navigation Compose defines route constants in `SpendWiseRoute`.

Bottom navigation:

- Dashboard
- Transactions
- Budgets
- Reports
- Settings

Drawer navigation:

- Dashboard
- Transactions
- Categories
- Accounts
- Recurring
- Reports
- Settings
- About

Detail and form screens, such as add transaction and transaction detail, are not bottom navigation destinations.
