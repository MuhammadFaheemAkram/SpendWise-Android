package com.example.spendwise.domain.usecase.category

import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.TransactionType
import com.example.spendwise.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryUseCasesTest {
    @Test
    fun addUpdateDeleteCategory_delegateToRepository() = runTest {
        val repository = FakeCategoryRepository()
        val addUseCase = AddCategoryUseCase(repository)
        val updateUseCase = UpdateCategoryUseCase(repository)
        val deleteUseCase = DeleteCategoryUseCase(repository)

        addUseCase(testCategory("cat-custom", "Snacks"))
        updateUseCase(testCategory("cat-custom", "Coffee"))
        deleteUseCase("cat-custom")

        assertNull(repository.getCategory("cat-custom"))
        assertEquals(listOf("add:Snacks", "update:Coffee", "delete:cat-custom"), repository.events)
    }

    private fun testCategory(id: String, name: String): Category =
        Category(
            id = id,
            name = name,
            type = TransactionType.EXPENSE,
            iconName = "restaurant",
            colorHex = "#2F855A",
        )

    private class FakeCategoryRepository : CategoryRepository {
        val events = mutableListOf<String>()
        private val categories = mutableMapOf<String, Category>()
        private val flow = MutableStateFlow<List<Category>>(emptyList())

        override fun observeCategories(): Flow<List<Category>> = flow
        override fun observeCategoriesByType(type: TransactionType): Flow<List<Category>> = flow
        override suspend fun getCategory(id: String): Category? = categories[id]

        override suspend fun addCategory(category: Category) {
            events += "add:${category.name}"
            categories[category.id] = category
            flow.value = categories.values.toList()
        }

        override suspend fun updateCategory(category: Category) {
            events += "update:${category.name}"
            categories[category.id] = category
            flow.value = categories.values.toList()
        }

        override suspend fun deleteCategory(id: String) {
            events += "delete:$id"
            categories.remove(id)
            flow.value = categories.values.toList()
        }

        override suspend fun refreshCategories() = Unit
    }
}
