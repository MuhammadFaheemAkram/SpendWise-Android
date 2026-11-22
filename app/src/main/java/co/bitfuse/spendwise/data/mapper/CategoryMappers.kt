package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.CategoryEntity
import co.bitfuse.spendwise.data.category.CategoryDto
import co.bitfuse.spendwise.data.category.CreateCategoryRequestDto
import co.bitfuse.spendwise.data.category.UpdateCategoryRequestDto
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.TransactionType

fun CategoryDto.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    type = type,
    iconName = iconName,
    colorHex = colorHex,
    isDefault = isDefault,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    type = runCatching { TransactionType.valueOf(type.uppercase()) }.getOrDefault(TransactionType.EXPENSE),
    iconName = iconName,
    colorHex = colorHex,
    isDefault = isDefault,
)

fun Category.toCreateRequest(): CreateCategoryRequestDto = CreateCategoryRequestDto(
    name = name,
    type = type.name,
    iconName = iconName,
    colorHex = colorHex,
)

fun Category.toUpdateRequest(): UpdateCategoryRequestDto = UpdateCategoryRequestDto(
    name = name,
    iconName = iconName,
    colorHex = colorHex,
)
