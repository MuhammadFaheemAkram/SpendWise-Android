# Data Model

SpendWise separates persisted entities from domain models. Room entities model tables, while domain models represent business concepts used by use cases and ViewModels.

## Transaction

Domain model: `Transaction`

Important fields:

- `id`
- `title`
- `amount: Money`
- `type: TransactionType`
- `categoryId`
- `accountId`
- `date`
- `note`
- `createdAt`
- `updatedAt`

Room table: `transactions`

Relationships:

- References `categories.id`
- References `accounts.id`
- Indexed by category, account, type, and date

Business rules:

- Amount must be greater than zero.
- Expense and income totals are calculated from `TransactionType`.
- Deleting a referenced category or account is restricted.

## Category

Domain model: `Category`

Important fields:

- `id`
- `name`
- `type`
- `iconName`
- `colorHex`
- `isDefault`

Room table: `categories`

Business rules:

- Default categories seed the demo app.
- Categories can be deleted only when no transaction, budget, or recurring item depends on them.
- Category type controls which categories appear for income or expense transaction forms.

## Account

Domain model: `Account`

Important fields:

- `id`
- `name`
- `type`
- `balance: Money`

Room table: `accounts`

Business rules:

- Accounts can be deleted only when unused.
- Account balance summaries combine the stored starting balance with income and expense transactions.

## Budget

Domain model: `Budget`

Important fields:

- `id`
- `categoryId`
- `month`
- `limit: Money`
- `spent: Money`

Room table: `budgets`

Relationships:

- References `categories.id`
- Unique index on category and month

Business rules:

- Budget progress is calculated from expense transactions for the selected month.
- Over-budget state is true when spent exceeds the limit.

## Recurring Transaction

Domain model: `RecurringTransaction`

Important fields:

- `id`
- `title`
- `amount`
- `type`
- `categoryId`
- `accountId`
- `frequency`
- `nextRunDate`
- `isEnabled`

Room table: `recurring_transactions`

Business rules:

- Enabled recurring items are scheduled through the WorkManager simulation.
- Disabled recurring items cancel scheduled work.
- Weekly and monthly frequencies generate upcoming dates.

## Settings

Domain model: `AppSettings`

Stored in DataStore Preferences:

- Currency code
- Dark mode enabled
- Notifications enabled
- Monthly budget start day
- First launch flag
- Demo data initialized flag
