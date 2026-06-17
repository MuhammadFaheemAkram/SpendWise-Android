package com.example.spendwise.data.repository

import com.example.spendwise.core.database.dao.CategoryDao
import com.example.spendwise.core.network.FinanceApiService
import com.example.spendwise.data.mapper.toDomain
import com.example.spendwise.data.mapper.toEntity
import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.TransactionType
import com.example.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val apiService: FinanceApiService,
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeCategories().map { entities -> entities.map { it.toDomain() } }

    override fun observeCategoriesByType(type: TransactionType): Flow<List<Category>> =
        categoryDao.observeCategoriesByType(type.name).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getCategory(id: String): Category? =
        categoryDao.getCategory(id)?.toDomain()

    override suspend fun addCategory(category: Category) {
        categoryDao.insertCategory(category.toEntity())
    }

    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category.toEntity())
    }

    override suspend fun deleteCategory(id: String) {
        val usageCount = categoryDao.getTransactionUsageCount(id) +
            categoryDao.getBudgetUsageCount(id) +
            categoryDao.getRecurringUsageCount(id)
        require(usageCount == 0) {
            "Category cannot be deleted while it is in use."
        }
        categoryDao.deleteCategoryById(id)
    }

    override suspend fun refreshCategories() {
        categoryDao.insertCategories(apiService.getCategories().map { it.toEntity() })
    }
}
