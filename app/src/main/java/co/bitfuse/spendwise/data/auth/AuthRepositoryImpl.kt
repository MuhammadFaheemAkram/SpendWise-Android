package co.bitfuse.spendwise.data.auth

import co.bitfuse.spendwise.core.auth.AuthTokens
import co.bitfuse.spendwise.core.auth.SessionState
import co.bitfuse.spendwise.core.auth.TokenStore
import co.bitfuse.spendwise.core.database.SpendWiseDatabase
import co.bitfuse.spendwise.core.network.AuthApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.core.network.dto.RefreshRequestDto
import co.bitfuse.spendwise.core.network.dto.RegisterRequestDto
import co.bitfuse.spendwise.domain.repository.AuthRepository
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Phase 8A: login, registration and logout.
 *
 * PRIVACY RULE: the local cache belongs to ONE user. It's wiped on logout,
 * and again on every login (the previous session may have ended by token
 * expiry, without a logout), so a second person on the same phone never
 * sees the first person's transactions.
 */
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore,
    private val database: SpendWiseDatabase,
    private val json: Json,
) : AuthRepository {

    override fun observeIsLoggedIn(): Flow<Boolean?> = tokenStore.session.map { state ->
        when (state) {
            SessionState.Loading -> null
            SessionState.LoggedOut -> false
            is SessionState.LoggedIn -> true
        }
    }

    override suspend fun login(email: String, password: String) {
        val response = apiCall(json) { authApi.login(email.trim().lowercase(), password) }
        clearLocalCache()
        tokenStore.save(AuthTokens(response.accessToken, response.refreshToken))
    }

    override suspend fun register(fullName: String, email: String, password: String) {
        apiCall(json) {
            authApi.register(
                RegisterRequestDto(
                    email = email.trim().lowercase(),
                    password = password,
                    fullName = fullName.trim(),
                    // The phone's IANA zone ("Asia/Karachi"): the server uses it
                    // to decide where days and months start for this user.
                    timeZone = ZoneId.systemDefault().id,
                ),
            )
        }
        login(email, password)
    }

    override suspend fun logout() {
        val tokens = withContext(Dispatchers.IO) { tokenStore.currentTokensBlocking() }
        if (tokens != null) {
            try {
                // Tell the server, so this refresh token can never be used again.
                apiCall(json) { authApi.logout(RefreshRequestDto(tokens.refreshToken)) }
            } catch (offlineOrServerError: Exception) {
                // Log out locally anyway: the user asked to leave. The token
                // would expire on its own (30 days).
            }
        }
        tokenStore.clear()
        clearLocalCache()
    }

    private suspend fun clearLocalCache() = withContext(Dispatchers.IO) {
        database.clearAllTables()
    }
}
