# Testing

SpendWise keeps tests close to the behavior they protect. The suite favors small deterministic tests with fake repositories and in-memory Room databases.

## Current Setup

- JUnit 4 for local unit tests
- `kotlinx-coroutines-test` for suspend and Flow-related tests
- AndroidX Test and an in-memory Room database for DAO tests
- Compose UI test APIs for stateless screen content and validation behavior
- Fake repository implementations for use case tests

## Unit Tests

Unit tests live in `app/src/test`.

Covered areas include:

- Transaction form validation
- Transaction search, filtering, and sorting
- Dashboard aggregation
- Budget progress calculation
- Category, account, report, and settings use cases
- Account balance calculation

Run:

```bash
./gradlew :app:testDebugUnitTest
```

## ViewModel Tests

There are no dedicated ViewModel test classes yet. The current suite focuses on use cases, aggregation, repositories, and stateless validation logic. ViewModels are structured for future tests through constructor-injected dependencies, fake repositories, immutable UI state, and one-time effect flows.

## Repository And Use Case Tests

Local tests cover transaction filtering and sorting, dashboard aggregation, category/account CRUD delegation, account balance, budget progress, report use cases, settings updates, and demo-data reset behavior.

## Flow Tests

Repository and use-case APIs expose `Flow` where state changes over time. Tests assert emissions using coroutine test utilities and fake repositories. Room instrumentation tests also collect DAO flows with `first()`.

## Room Tests

Room DAO tests live in `app/src/androidTest/java/com/example/spendwise/core/database/dao`.

They use an in-memory `SpendWiseDatabase` and cover:

- Insert/read/update/delete transactions
- Filtering transactions by category and type
- Insert/read categories
- Insert/read accounts
- Insert/read budgets
- Insert/read recurring transactions

Run:

```bash
./gradlew :app:connectedDebugAndroidTest
```

## Compose UI Tests

Compose tests live in `app/src/androidTest`.

Covered areas include:

- Add transaction form validation
- Settings screen dark mode toggle rendering

## Recommended Next Tests

- ViewModel state transition and effect tests
- Dashboard, transactions, budgets, and reports Compose tests
- DataStore repository instrumentation tests
- Fake API success/error tests
- WorkManager scheduling tests
- Flow emission tests using Turbine if that dependency is introduced

## Full Local Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:lintDebug
```

`connectedDebugAndroidTest` requires a running emulator or attached Android device.
