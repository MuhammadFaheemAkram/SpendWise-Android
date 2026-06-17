package com.example.spendwise.data.category

data class CategoryDto(
    val id: String,
    val name: String,
    val type: String,
    val iconName: String,
    val colorHex: String,
    val isDefault: Boolean,
)
