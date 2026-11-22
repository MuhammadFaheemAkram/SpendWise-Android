package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.BudgetEntity
import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.model.Money

// Phase 8A: budgets are still stored only on the phone (Phase 8B moves them to the API).

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    categoryId = categoryId,
    month = month,
    limit = Money(limitAmount, currency),
    spent = Money(spentAmount, currency),
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    month = month,
    limitAmount = limit.amount,
    spentAmount = spent.amount,
    currency = limit.currency,
)
