# API Simulation

> **Historical.** The fake API was replaced by the real SpendWise API in backend-integration step 8A. See [BACKEND_INTEGRATION.md](BACKEND_INTEGRATION.md).

SpendWise does not require a backend. The fake API exists to demonstrate how the app would be structured if a real network layer were added later.

## Why The Fake API Exists

The app is offline-first, but repositories still expose refresh operations. The fake API lets the data layer demonstrate:

- Retrofit-style service contracts
- DTO models separate from Room entities and domain models
- Network delay handling
- Repository sync boundaries
- Optional failure paths

## Service Contract

`FinanceApiService` exposes suspend functions:

```kotlin
suspend fun getTransactions(): List<TransactionDto>
suspend fun createTransaction(request: CreateTransactionRequestDto): TransactionDto
suspend fun updateTransaction(id: String, request: UpdateTransactionRequestDto): TransactionDto
suspend fun deleteTransaction(id: String)
suspend fun getCategories(): List<CategoryDto>
suspend fun getAccounts(): List<AccountDto>
suspend fun getBudgets(): List<BudgetDto>
suspend fun getRecurringTransactions(): List<RecurringTransactionDto>
```

## Fake Network Delay

`FakeFinanceApiService` wraps every response with a `delay`. This keeps loading and refresh states realistic without making tests depend on a real server.

## Error Simulation

`FakeFinanceApiService` includes a `simulateErrors` flag. It is disabled by default. When enabled, fake calls throw a simulated API error so ViewModels and screens can exercise error states.

## Replacing With Retrofit

To replace the fake service:

1. Add Retrofit and a JSON converter.
2. Implement or annotate a real `FinanceApiService`.
3. Update `NetworkModule` to provide the Retrofit implementation.
4. Keep repository interfaces and use cases unchanged.
5. Keep Room as the source of truth unless the product requirements change.

The DTO, mapper, repository, and domain boundaries are already shaped for that swap.
