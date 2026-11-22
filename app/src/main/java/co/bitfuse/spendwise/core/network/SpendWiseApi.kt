package co.bitfuse.spendwise.core.network

import co.bitfuse.spendwise.data.account.AccountDto
import co.bitfuse.spendwise.data.account.AccountRequestDto
import co.bitfuse.spendwise.data.budget.BudgetDto
import co.bitfuse.spendwise.data.budget.BudgetRequestDto
import co.bitfuse.spendwise.data.category.CategoryDto
import co.bitfuse.spendwise.data.category.CreateCategoryRequestDto
import co.bitfuse.spendwise.data.category.UpdateCategoryRequestDto
import co.bitfuse.spendwise.data.report.DashboardDto
import co.bitfuse.spendwise.data.report.MonthlyReportDto
import co.bitfuse.spendwise.data.settings.SettingsDto
import co.bitfuse.spendwise.data.settings.SettingsUpdateDto
import co.bitfuse.spendwise.data.transaction.RecurringCreateRequestDto
import co.bitfuse.spendwise.data.transaction.RecurringTransactionDto
import co.bitfuse.spendwise.data.transaction.RecurringUpdateRequestDto
import co.bitfuse.spendwise.data.transaction.TransactionDto
import co.bitfuse.spendwise.data.transaction.TransactionPageDto
import co.bitfuse.spendwise.data.transaction.TransactionRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * The SpendWise API endpoints that need a logged-in user (Phase 8A).
 *
 * Paths are relative to BuildConfig.API_BASE_URL (".../api/v1/"), so they
 * must NOT start with "/" (a leading "/" would drop the "/api/v1" part).
 *
 * Every call goes through the AUTHENTICATED OkHttp client: AuthInterceptor
 * adds "Authorization: Bearer <access token>", and TokenAuthenticator
 * refreshes the token and retries once if the server answers 401.
 *
 * Phase 8B added budgets, recurring transactions, dashboard, reports and settings.
 */
interface SpendWiseApi {
    // ----------------------------------------------------------- categories
    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>

    @POST("categories")
    suspend fun createCategory(@Body request: CreateCategoryRequestDto): CategoryDto

    @PATCH("categories/{id}")
    suspend fun updateCategory(@Path("id") id: String, @Body request: UpdateCategoryRequestDto): CategoryDto

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String)

    // ------------------------------------------------------------- accounts
    @GET("accounts")
    suspend fun getAccounts(): List<AccountDto>

    @POST("accounts")
    suspend fun createAccount(@Body request: AccountRequestDto): AccountDto

    @PATCH("accounts/{id}")
    suspend fun updateAccount(@Path("id") id: String, @Body request: AccountRequestDto): AccountDto

    @DELETE("accounts/{id}")
    suspend fun deleteAccount(@Path("id") id: String)

    // --------------------------------------------------------- transactions
    /** One page. The repository loops over pages to fill the local cache. */
    @GET("transactions")
    suspend fun getTransactions(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("sort") sort: String = "NEWEST",
    ): TransactionPageDto

    @POST("transactions")
    suspend fun createTransaction(@Body request: TransactionRequestDto): TransactionDto

    @PATCH("transactions/{id}")
    suspend fun updateTransaction(@Path("id") id: String, @Body request: TransactionRequestDto): TransactionDto

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: String)

    // ------------------------------------------------------ budgets (8B)
    @GET("budgets")
    suspend fun getBudgets(@Query("month") month: String): List<BudgetDto>

    @POST("budgets")
    suspend fun createBudget(@Body request: BudgetRequestDto): BudgetDto

    @PATCH("budgets/{id}")
    suspend fun updateBudget(@Path("id") id: String, @Body request: BudgetRequestDto): BudgetDto

    @DELETE("budgets/{id}")
    suspend fun deleteBudget(@Path("id") id: String)

    // ---------------------------------------- recurring transactions (8B)
    @GET("recurring-transactions")
    suspend fun getRecurringTransactions(): List<RecurringTransactionDto>

    @POST("recurring-transactions")
    suspend fun createRecurringTransaction(@Body request: RecurringCreateRequestDto): RecurringTransactionDto

    @PATCH("recurring-transactions/{id}")
    suspend fun updateRecurringTransaction(
        @Path("id") id: String,
        @Body request: RecurringUpdateRequestDto,
    ): RecurringTransactionDto

    @DELETE("recurring-transactions/{id}")
    suspend fun deleteRecurringTransaction(@Path("id") id: String)

    // ------------------------------------------- dashboard + reports (8B)
    @GET("dashboard")
    suspend fun getDashboard(@Query("month") month: String): DashboardDto

    @GET("reports/monthly")
    suspend fun getMonthlyReport(@Query("month") month: String): MonthlyReportDto

    // ----------------------------------------------------- settings (8B)
    @GET("settings")
    suspend fun getSettings(): SettingsDto

    @PATCH("settings")
    suspend fun updateSettings(@Body request: SettingsUpdateDto): SettingsDto
}
