package co.bitfuse.spendwise.domain.usecase.budget

import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.model.BudgetProgress
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.shareOf
import javax.inject.Inject

/**
 * Phase 8B: `budget.spent` now comes from the SERVER, which adds up the
 * month's transactions (in the user's time zone, from their budget start
 * day, in the budget's currency). This use case no longer loads or filters
 * transactions; it only derives the display values from spent and limit,
 * most-used budget first.
 */
class CalculateBudgetProgressUseCase @Inject constructor() {
    operator fun invoke(
        budgets: List<Budget>,
        categories: List<Category>,
    ): List<BudgetProgress> {
        val categoriesById = categories.associateBy { it.id }
        return budgets.map { budget ->
            BudgetProgress(
                budget = budget,
                categoryName = categoriesById[budget.categoryId]?.name ?: "Uncategorized",
                spent = budget.spent,
                remaining = budget.limit - budget.spent,
                progress = budget.spent.amount.shareOf(budget.limit.amount),
                isOverBudget = budget.spent.amount > budget.limit.amount,
            )
        }.sortedByDescending { it.progress }
    }
}
