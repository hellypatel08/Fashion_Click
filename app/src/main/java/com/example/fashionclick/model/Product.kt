package com.example.fashionclick.model

data class Product(
    val id: String = "",
    val title: String = "",
    val brand: String = "",
    val regularPrice: Double = 0.0,
    val discountPercentage: Int = 0,
    val imageUrl: String = "",
    val rating: Double = 0.0,
    val reviewsCount: Int = 0,
    val description: String = "",
    val categoryLabel: String = "",
    val subCategoryId: String? = null,
    val sizes: List<String> = emptyList(),
    val colors: List<String> = emptyList()
) {
    val finalPrice: Double
        get() = regularPrice - (regularPrice * (discountPercentage / 100.0))
}

data class Category(
    val id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val parentId: String? = null
)

data class Banner(
    val id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val targetLink: String? = null
)

data class Brand(
    val id: String = "",
    val name: String = "",
    val logoUrl: String = ""
)
