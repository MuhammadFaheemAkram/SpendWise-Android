package co.bitfuse.spendwise.domain.model

data class CategorySpending(
    val categoryId: String,
    val categoryName: String,
    val amount: Money,
    val colorHex: String,
)
