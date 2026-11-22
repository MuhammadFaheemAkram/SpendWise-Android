package co.bitfuse.spendwise.feature.addtransaction

import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.Transaction
import java.math.BigDecimal

fun Category.toFormOption(): TransactionFormOptionUiModel =
    TransactionFormOptionUiModel(
        id = id,
        label = name,
        type = type,
    )

fun Account.toFormOption(): TransactionFormOptionUiModel =
    TransactionFormOptionUiModel(
        id = id,
        label = name,
    )

fun Transaction.toFormState(
    categories: List<TransactionFormOptionUiModel>,
    accounts: List<TransactionFormOptionUiModel>,
): AddTransactionUiState = AddTransactionUiState(
    title = title,
    amount = amount.amount.toPlainAmountText(),
    selectedType = type,
    selectedCategoryId = categoryId,
    selectedAccountId = accountId,
    selectedDate = date,
    note = note.orEmpty(),
    categories = categories,
    accounts = accounts,
)

/** For a form field: 100.00 -> "100", 84.20 -> "84.20" (exact, no "8.42E+1"). */
fun BigDecimal.toPlainAmountText(): String {
    val stripped = stripTrailingZeros()
    return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else toPlainString()
}
