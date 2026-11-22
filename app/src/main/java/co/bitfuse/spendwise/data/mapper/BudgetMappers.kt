package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.BudgetEntity
import co.bitfuse.spendwise.data.budget.BudgetDto
import co.bitfuse.spendwise.data.budget.BudgetRequestDto
import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.model.Money
import java.math.BigDecimal

/** Phase 8B: `spentAmount` is the SERVER's live value now, not a stored guess. */
fun BudgetDto.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    month = month,
    limitAmount = BigDecimal(limitAmount),
    spentAmount = BigDecimal(spent),
    currency = currency,
)

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    categoryId = categoryId,
    month = month,
    limit = Money(limitAmount, currency),
    spent = Money(spentAmount, currency),
)

/** No currency: the server uses the user's currency setting for a new budget. */
fun Budget.toRequest(): BudgetRequestDto = BudgetRequestDto(
    categoryId = categoryId,
    month = month,
    limitAmount = limit.toApiString(),
)
