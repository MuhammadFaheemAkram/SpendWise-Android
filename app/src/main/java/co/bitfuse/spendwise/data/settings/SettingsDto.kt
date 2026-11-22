package co.bitfuse.spendwise.data.settings

import kotlinx.serialization.Serializable

/** GET /settings (Phase 8B): the settings the SERVER needs. Dark mode stays on the phone. */
@Serializable
data class SettingsDto(
    val timeZone: String,
    val currency: String,
    val budgetStartDay: Int,
    val notificationsEnabled: Boolean,
)

/** PATCH /settings. null = "don't change" (the server ignores explicit nulls). */
@Serializable
data class SettingsUpdateDto(
    val timeZone: String? = null,
    val currency: String? = null,
    val budgetStartDay: Int? = null,
    val notificationsEnabled: Boolean? = null,
)
