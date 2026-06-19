# Roadmap

SpendWise is functional as a portfolio sample. The roadmap below focuses on making it more realistic while keeping the architecture teachable.

## Near Term

- Add screenshot assets for the README.
- Add more Compose UI tests for dashboard, transactions, budgets, and reports.
- Add ViewModel tests with fake repositories.
- Add richer empty/error states to CRUD screens.
- Add better report export output instead of a snackbar-only fake export.
- Improve TalkBack labels, focus order, contrast checks, and large-font layouts.
- Add automated screenshot capture for portfolio documentation.

## Product Improvements

- Materialize recurring transactions into real transactions on schedule.
- Add account transfer support.
- Add attachments or receipt notes.
- Add category icon and color editing.
- Add optional app lock.
- Add CSV import and export.

## Architecture Improvements

- Introduce a real Retrofit implementation behind `FinanceApiService`.
- Add repository conflict-resolution examples.
- Add database migrations once schemas evolve.
- Add Turbine-based Flow tests if an external test dependency is introduced.
- Split stable core/data/domain/feature boundaries into Gradle modules if project scope grows.
- Add CI artifact uploads for APK, test reports, and lint reports.

## Not Planned For This Sample

- Real bank integrations
- Real financial advice
- Cloud authentication
- Production notification permission flows beyond the current simulation
