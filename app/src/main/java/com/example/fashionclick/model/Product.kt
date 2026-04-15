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
    val colors: List<String> = emptyList(),
    val isFeatured: Boolean = false,
    val categoryId: String = "",
    val isNew: Boolean = false,
    val imageUrls: List<String> = emptyList()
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

// ── Address ───────────────────────────────────────────────────────
data class Address(
    val id: String = "",
    val fullName: String = "",
    val phone: String = "",
    val addressLine1: String = "",
    val addressLine2: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val type: String = "Home",       // Home | Work | Other
    val isDefault: Boolean = false
)

// ── Payment Method ──────────────────────────────────────────────────
data class PaymentMethod(
    val id: String = "",
    val cardHolderName: String = "",
    val cardNumberMasked: String = "",
    val expiryDate: String = "",
    val cardType: String = "Visa", // Visa | MasterCard | RuPay
    val isDefault: Boolean = false
)

// ── Order ─────────────────────────────────────────────────────────
data class OrderProduct(
    val productId: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val brand: String = "",
    val finalPrice: Double = 0.0,
    val quantity: Int = 1,
    val size: String = "",
    val colorHex: String = ""
)

data class Order(
    val id: String = "",
    val products: List<OrderProduct> = emptyList(),
    val total: Double = 0.0,
    val status: String = "Processing",  // Processing | Shipped | Out for Delivery | Delivered | Cancelled
    val orderDate: Long = System.currentTimeMillis(),
    val deliveryAddress: String = ""
)

// ── Notification ──────────────────────────────────────────────────
data class AppNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "offer",    // offer | order | system
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
