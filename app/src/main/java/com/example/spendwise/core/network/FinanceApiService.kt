package com.example.spendwise.core.network

import com.example.spendwise.data.account.AccountDto
import com.example.spendwise.data.budget.BudgetDto
import com.example.spendwise.data.category.CategoryDto
import com.example.spendwise.data.transaction.CreateTransactionRequestDto
import com.example.spendwise.data.transaction.RecurringTransactionDto
import com.example.spendwise.data.transaction.TransactionDto
import com.example.spendwise.data.transaction.UpdateTransactionRequestDto

interface FinanceApiService {
    suspend fun getTransactions(): List<TransactionDto>
    suspend fun createTransaction(request: CreateTransactionRequestDto): TransactionDto
    suspend fun updateTransaction(id: String, request: UpdateTransactionRequestDto): TransactionDto
    suspend fun deleteTransaction(id: String)
    suspend fun getCategories(): List<CategoryDto>
    suspend fun getAccounts(): List<AccountDto>
    suspend fun getBudgets(): List<BudgetDto>
    suspend fun getRecurringTransactions(): List<RecurringTransactionDto>
}
