package co.bitfuse.spendwise.data.budget

import kotlinx.serialization.Serializable

/**
 * Phase 8B: the API's JSON for a budget (GET /budgets?month=2026-11).
 * `spent`, `remaining`, `progress`, `isOverBudget` are CALCULATED by the
 * server from the transactions on every request; they replace the Android
 * app's stored `spentAmount`, which nothing ever updated.
 */
@Serializable
data class BudgetDto(
    val id: String,
    val categoryId: String,
    val month: String,
    val limitAmount: String,
    val currency: String,
    val spent: String,
    val remaining: String,
    val progress: Float,
    val isOverBudget: Boolean,
)

/**
 * POST /budgets and PATCH /budgets/{id}.
 * `currency` null = "use my currency setting" (the server fills it in).
 */
@Serializable
data class BudgetRequestDto(
    val categoryId: String,
    val month: String,
    val limitAmount: String,
    val currency: String? = null,
)
