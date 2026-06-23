package co.bitfuse.spendwise.feature.addtransaction

import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.Transaction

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

fun Double.toPlainAmountText(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
