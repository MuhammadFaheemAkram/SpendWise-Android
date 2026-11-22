package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.CategoryDao
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.mapper.toCreateRequest
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.mapper.toEntity
import co.bitfuse.spendwise.data.mapper.toUpdateRequest
import co.bitfuse.spendwise.data.sync.DataChangesRepositoryImpl
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/**
 * Phase 8A: the SERVER is the source of truth; Room is the cache.
 *
 *   READ    always from Room (works offline, updates the UI via Flow)
 *   WRITE   server first; on success, put the SERVER'S answer in Room
 *           (it has the real id, normalized values, timestamps)
 *   REFRESH download everything, replace the cache in one DB transaction
 *
 * If the server says no (409 "in use", 422, no network), the exception's
 * message reaches the ViewModel's snackbar and Room is left untouched.
 * The old local "in use" check is gone: the server answers 409 with a
 * better message ("Category 'Food' is used by 3 transaction(s)...").
 */
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val api: SpendWiseApi,
    private val json: Json,
    private val dataChanges: DataChangesRepositoryImpl,
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeCategories().map { entities -> entities.map { it.toDomain() } }

    override fun observeCategoriesByType(type: TransactionType): Flow<List<Category>> =
        categoryDao.observeCategoriesByType(type.name).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getCategory(id: String): Category? =
        categoryDao.getCategory(id)?.toDomain()

    override suspend fun addCategory(category: Category) {
        // The id the app generated is ignored: the server creates the real one.
        val created = apiCall(json) { api.createCategory(category.toCreateRequest()) }
        categoryDao.insertCategory(created.toEntity())
        dataChanges.markChanged()
    }

    override suspend fun updateCategory(category: Category) {
        val updated = apiCall(json) { api.updateCategory(category.id, category.toUpdateRequest()) }
        categoryDao.insertCategory(updated.toEntity())
        dataChanges.markChanged() // a rename shows up in reports
    }

    override suspend fun deleteCategory(id: String) {
        apiCall(json) { api.deleteCategory(id) }
        categoryDao.deleteCategoryById(id)
        dataChanges.markChanged()
    }

    override suspend fun refreshCategories() {
        val categories = apiCall(json) { api.getCategories() }
        categoryDao.replaceAll(categories.map { it.toEntity() })
    }
}
