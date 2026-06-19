# Phase 6 Summary: Reports, Recurring Transactions, And Settings

## Phase Goal

Complete the advanced app features: derived monthly reports, recurring transaction scheduling simulation, and persisted user preferences.

## What Was Implemented

- Monthly report domain model, repository, use cases, ViewModel, and screen
- Income versus expense, net balance, category spending, top category, and highest transaction calculations
- Simple Compose chart visuals and fake export feedback
- Recurring transaction CRUD with weekly/monthly frequency
- Enable/disable controls and upcoming run date display
- Unique WorkManager scheduling and cancellation simulation
- DataStore Preferences repository
- Currency, dark mode, notification preference, and monthly budget start day settings
- Demo data reset
- App-level dark mode observation
- Report/settings unit tests and settings Compose test

## Android Concepts Demonstrated

- Multi-source financial aggregation
- Custom Compose drawing
- DataStore Preferences and Flow
- App-wide persisted theme state
- WorkManager unique work
- `CoroutineWorker`
- One-time snackbar effects
- Settings and recurring feature state machines

## Data Flow

```text
Reports:
Room transaction/category Flows
   -> ReportRepository
   -> report use cases
   -> ReportsViewModel
   -> report cards and charts

Settings:
SettingsScreen event
   -> SettingsViewModel/use case
   -> DataStoreSettingsRepository
   -> DataStore Flow
   -> Settings UI and app theme

Recurring:
Recurring screen event
   -> use case/repository/Room
   -> RecurringReminderScheduler
   -> unique WorkManager request or cancellation
```

## Important Files

- `feature/reports/ReportsScreen.kt`: report cards, month selector, and charts
- `feature/reports/ReportsViewModel.kt`: report state and refresh coordination
- `data/repository/ReportRepositoryImpl.kt`: monthly report aggregation
- `domain/usecase/report/*`: report observation contracts
- `feature/recurring/RecurringScreen.kt`: recurring list and edit dialog
- `feature/recurring/RecurringViewModel.kt`: CRUD, toggle, and schedule coordination
- `data/recurring/RecurringReminderScheduler.kt`: unique WorkManager requests
- `data/recurring/RecurringReminderWorker.kt`: current success-only worker
- `data/settings/DataStoreSettingsRepository.kt`: preference persistence
- `feature/settings/SettingsViewModel.kt`: settings events and reset effects
- `feature/settings/AppSettingsViewModel.kt`: activity-level dark mode state

## Important Classes

- `MonthlyReport`: domain summary for a selected month
- `ReportsViewModel`: maps report data into presentation state
- `RecurringTransaction`: persisted recurring rule
- `RecurringReminderScheduler`: maps enabled state and dates to WorkManager
- `AppSettings`: typed settings snapshot
- `SettingsViewModel`: updates preferences and emits feedback

## Interview Notes

**Why observe dark mode above the navigation graph?**

Theme selection affects every destination. Collecting it in `MainActivity` lets the entire Compose tree receive one persisted theme.

**Does WorkManager create recurring transactions here?**

No. It demonstrates scheduling and cancellation only. The worker currently returns success; production notification or transaction materialization is future work.

## Learning Checklist

- [x] Trace a report from Room data to a chart
- [x] Update and observe a DataStore preference
- [x] Explain app-wide dark mode state
- [x] Schedule and cancel unique work
- [x] Distinguish simulation from production notification behavior

## Future Improvements

- Materialize due recurring items transactionally
- Post real notifications with permission and channel handling
- Add WorkManager constraints, retry, and scheduling tests
- Export real CSV/PDF reports
- Apply selected currency formatting consistently across all screens
- Add DataStore and report ViewModel tests
