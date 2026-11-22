package co.bitfuse.spendwise.data.category

import kotlinx.serialization.Serializable

/**
 * Phase 8: the SpendWise API's JSON for a category (GET/POST/PATCH /categories).
 * Property names match the JSON keys (camelCase), so no @SerialName is needed.
 * Unknown keys (createdAt, updatedAt) are ignored by the Json config.
 */
@Serializable
data class CategoryDto(
    val id: String,
    val name: String,
    val type: String,
    val iconName: String,
    val colorHex: String,
    val isDefault: Boolean,
)

/** POST /categories */
@Serializable
data class CreateCategoryRequestDto(
    val name: String,
    val type: String,
    val iconName: String,
    val colorHex: String,
)

/**
 * PATCH /categories/{id}. No `type`: the API refuses to change a category's
 * type (every transaction must keep matching it), and rejects unknown fields.
 */
@Serializable
data class UpdateCategoryRequestDto(
    val name: String,
    val iconName: String,
    val colorHex: String,
)
