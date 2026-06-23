package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.BudgetEntity
import co.bitfuse.spendwise.data.budget.BudgetDto
import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.model.Money

fun BudgetDto.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    month = month,
    limitAmount = limitAmount,
    spentAmount = spentAmount,
    currency = currency,
)

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    categoryId = categoryId,
    month = month,
    limit = Money(amount = limitAmount, currency = currency),
    spent = Money(amount = spentAmount, currency = currency),
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    month = month,
    limitAmount = limit.amount,
    spentAmount = spent.amount,
    currency = limit.currency,
)
