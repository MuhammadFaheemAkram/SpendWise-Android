package com.example.spendwise.domain.repository

import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeCategoriesByType(type: TransactionType): Flow<List<Category>>
    suspend fun getCategory(id: String): Category?
    suspend fun addCategory(category: Category)
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(id: String)
    suspend fun refreshCategories()
}
