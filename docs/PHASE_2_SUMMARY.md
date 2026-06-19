# Phase 2 Summary: Models, Room, And Demo Data

## Phase Goal

Create the data foundation: domain contracts, fake remote models, Room persistence, mapping boundaries, demo data, repository implementations, and dependency injection.

## What Was Implemented

- Domain models for transactions, money, categories, accounts, budgets, dashboard data, reports, recurring items, and settings
- DTOs for the fake finance API
- Room entities and five DAOs
- Room database with foreign keys and indices
- DTO/entity/domain mapper functions
- Retrofit-style `FinanceApiService` interface and fake implementation
- Artificial network delay and optional error simulation
- Demo data provider and seeder
- Domain repository interfaces and data implementations
- Hilt database, network, and repository modules
- In-memory Room DAO instrumentation tests

## Android Concepts Demonstrated

- Room entities, DAOs, indices, and foreign keys
- Observable DAO queries with Flow
- Repository abstraction
- DTO/entity/domain model separation
- Hilt modules and interface bindings
- Offline-first local source of truth
- Fake network services for deterministic demos

## Data Flow

```text
FakeFinanceApiService
   -> DTO
   -> mapper
   -> Room entity
   -> DAO insert/update
   -> Room Flow
   -> repository mapping
   -> domain model
```

## Important Files

- `core/database/SpendWiseDatabase.kt`: Room database definition
- `core/database/entity/*`: persisted table models
- `core/database/dao/*`: CRUD and observable queries
- `core/network/FinanceApiService.kt`: remote-style contract
- `core/network/FakeFinanceApiService.kt`: hard-coded delayed implementation
- `data/mapper/*`: boundary conversions
- `data/repository/DemoDataProvider.kt`: demo records
- `data/repository/DemoDataSeeder.kt`: initial/reset seeding
- `di/DatabaseModule.kt`: Room and DAO providers
- `di/NetworkModule.kt`: fake API provider
- `di/RepositoryModule.kt`: domain-to-data bindings

## Important Classes

- `SpendWiseDatabase`: owns all finance tables
- `FakeFinanceApiService`: simulates backend behavior
- `DemoDataSeeder`: populates related tables in a valid order
- Repository implementations: hide DAO/API details from domain consumers

## Interview Notes

**Why not use Room entities directly in the UI?**

Entities model persistence constraints. Keeping domain and UI models separate prevents schema details from leaking upward and allows each layer to evolve independently.

**Why use foreign-key restrictions?**

Transactions, budgets, and recurring items must not reference missing categories or accounts. Restricted deletion preserves relational integrity.

## Learning Checklist

- [x] Trace one transaction from DTO to entity to domain model
- [x] Explain why Room is the local source of truth
- [x] Identify all five DAOs
- [x] Understand Hilt repository bindings
- [x] Run the in-memory DAO tests

## Future Improvements

- Add database migrations for future schema versions
- Replace `Double` money storage with integer minor units or decimal values
- Add Retrofit and real serialization
- Add fake API error and mapper unit tests
- Add explicit sync metadata and conflict handling
