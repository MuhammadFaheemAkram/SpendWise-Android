# Testing

SpendWise keeps tests close to the behavior they protect. The suite favors small deterministic tests with fake repositories and in-memory Room databases.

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

The current suite focuses on use cases and stateless validation logic. ViewModels are structured for future tests through constructor-injected dependencies, fake repositories, immutable UI state, and one-time effect flows.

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

## Full Local Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:lintDebug
```

`connectedDebugAndroidTest` requires a running emulator or attached Android device.
