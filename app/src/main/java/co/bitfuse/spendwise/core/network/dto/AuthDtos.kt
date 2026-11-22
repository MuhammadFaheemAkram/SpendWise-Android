package co.bitfuse.spendwise.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Login / refresh response. snake_case on purpose: these are the OAuth2
 * standard names, so @SerialName maps them to Kotlin camelCase.
 */
@Serializable
data class TokenResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String,
    @SerialName("expires_in") val expiresIn: Long,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("refresh_expires_in") val refreshExpiresIn: Long,
)

/** POST /auth/refresh and POST /auth/logout */
@Serializable
data class RefreshRequestDto(
    @SerialName("refresh_token") val refreshToken: String,
)

/** POST /auth/register */
@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
    val fullName: String,
    val timeZone: String,
)

/** The user returned by register (other fields are ignored). */
@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val fullName: String,
)
