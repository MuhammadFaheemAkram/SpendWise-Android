# Phase 5 Summary: Budgets, Categories, And Accounts

## Phase Goal

Add management features that support transaction organization and monthly planning, including CRUD flows, relationship guardrails, and derived financial calculations.

## What Was Implemented

- Budget list and monthly category budget CRUD
- Budget progress, remaining amount, and over-budget warning state
- Category list with default/custom metadata and CRUD
- Category validation and delete-if-unused behavior
- Account list and CRUD for cash, bank, and wallet-style accounts
- Account balance summaries derived from transactions
- Delete guardrails for referenced categories and accounts
- Hilt ViewModels and immutable UI states for all three features
- Unit tests for budget progress, account balance, and category/account use cases

## Android Concepts Demonstrated

- CRUD feature architecture
- Room relationship constraints
- Derived domain calculations
- Reusable dialogs and confirmation flows
- Combining transactions with reference data
- Domain guardrails surfaced as user feedback
- Feature-specific UI models

## Data Flow

```text
Budget/category/account screen event
   -> feature ViewModel
   -> CRUD or calculation use case
   -> domain repository
   -> Room DAO
   -> observable Flow
   -> derived UI models
   -> list/cards/dialog state
```

## Important Files

- `feature/budgets/BudgetsScreen.kt`: budget list, progress, and edit dialogs
- `feature/budgets/BudgetsViewModel.kt`: combines budgets, categories, transactions, and selected month
- `domain/usecase/budget/CalculateBudgetProgressUseCase.kt`: spent/remaining/progress rules
- `feature/categories/CategoriesScreen.kt`: category management UI
- `feature/categories/CategoriesViewModel.kt`: category state and guarded deletion
- `feature/accounts/AccountsScreen.kt`: account management and balance cards
- `feature/accounts/AccountsViewModel.kt`: account state and guarded deletion
- `domain/usecase/account/CalculateAccountBalanceUseCase.kt`: account transaction aggregation

## Important Classes

- `BudgetProgress`: domain result for limit, spent, remaining, progress, and warning state
- `BudgetsViewModel`: derives monthly budget cards from multiple flows
- `CategoriesViewModel`: validates and manages category operations
- `AccountsViewModel`: manages account operations and calculated balances
- `AccountBalance`: account-level calculated summary

## Interview Notes

**Why calculate budget progress from transactions?**

Transactions are the spending source of truth. Deriving spent amounts avoids trusting a separately edited total that could drift out of sync.

**Why block deletion of referenced records?**

Allowing deletion would break transaction and budget relationships. Guardrails in feature logic provide friendly feedback, while Room foreign keys provide final integrity protection.

## Learning Checklist

- [x] Calculate budget progress for a selected month
- [x] Explain an over-budget state
- [x] Trace account balance aggregation
- [x] Identify category/account relationship checks
- [x] Run Phase 5 use case tests

## Future Improvements

- Add category icon and color editing
- Add account transfers and reconciliation
- Add rollover budgets and multiple budget periods
- Add accessibility semantics for progress indicators
- Add ViewModel and Compose CRUD workflow tests
