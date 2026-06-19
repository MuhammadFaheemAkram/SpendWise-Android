# Phase 3 Summary: Dashboard And Transactions

## Phase Goal

Turn persisted finance records into useful read experiences: a monthly dashboard and a searchable, filterable, sortable transaction list.

## What Was Implemented

- Dashboard and transaction repository/use case flows
- Monthly summary aggregation for income, expense, balance, remaining budget, recent transactions, and top category
- Category spending aggregation
- `DashboardViewModel` and `TransactionsViewModel`
- Dashboard loading, refresh, empty, and error states
- Month selection and refresh behavior
- Balance, summary, transaction, and chart-style UI components
- Transaction search
- Type, category, account, and date filters
- Newest, oldest, highest amount, and lowest amount sorting
- Navigation from the list to transaction detail
- Unit tests for aggregation, searching, filtering, and sorting

## Android Concepts Demonstrated

- Combining multiple Flow sources
- Derived immutable UI state
- StateFlow in ViewModels
- `collectAsStateWithLifecycle`
- Lazy lists and filter UI
- Separating domain calculations from rendering
- Refresh operations that update Room

## Data Flow

```text
Room DAO Flows
   -> repository aggregation/mapping
   -> dashboard or transaction use cases
   -> ViewModel combines selections and data
   -> immutable UI state
   -> Compose cards, lists, filters, and charts
```

## Important Files

- `data/repository/DashboardRepositoryImpl.kt`: combines finance data for dashboard use
- `data/repository/FinanceAggregation.kt`: reusable monthly calculations
- `domain/usecase/dashboard/*`: dashboard observation and refresh operations
- `domain/usecase/transaction/*`: observation, search, filter, sort, and refresh
- `feature/dashboard/DashboardViewModel.kt`: dashboard state coordinator
- `feature/dashboard/DashboardScreen.kt`: dashboard UI
- `feature/transactions/TransactionsViewModel.kt`: query/filter/sort state coordinator
- `feature/transactions/TransactionsScreen.kt`: transaction list and filter UI

## Important Classes

- `DashboardSummary`: domain-level financial summary
- `DashboardViewModel`: combines month selection, summary, category spending, refresh, and errors
- `TransactionsViewModel`: derives visible transactions from source data and user filters
- `FilterTransactionsUseCase`: applies selected transaction constraints
- `SortTransactionsUseCase`: applies explicit ordering

## Interview Notes

**Why derive filtered transactions in the ViewModel?**

Filtering is application state, not drawing logic. Keeping it outside Compose makes behavior testable and prevents recomposition code from accumulating business rules.

**Why aggregate from flows?**

Dashboard values depend on several changing tables. Flow combination recalculates the summary whenever relevant local data changes.

## Learning Checklist

- [x] Follow a Room change to dashboard recomposition
- [x] Explain selected-month state
- [x] Test search, filter, and sort behavior independently
- [x] Identify loading, empty, and error rendering
- [x] Understand why refresh writes to Room

## Future Improvements

- Move large-dataset filtering and paging into optimized DAO queries
- Add richer chart interactions and accessibility descriptions
- Add dashboard and transaction ViewModel tests
- Add comprehensive Compose tests for filters and refresh
- Add user-configurable saved filter presets
