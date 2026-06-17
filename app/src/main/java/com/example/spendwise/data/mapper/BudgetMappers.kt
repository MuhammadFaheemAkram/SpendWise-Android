package com.example.spendwise.data.mapper

import com.example.spendwise.core.database.entity.BudgetEntity
import com.example.spendwise.data.budget.BudgetDto
import com.example.spendwise.domain.model.Budget
import com.example.spendwise.domain.model.Money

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
