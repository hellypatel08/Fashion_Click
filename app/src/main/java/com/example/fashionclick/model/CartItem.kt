package com.example.fashionclick.model

data class CartItem(
    val product: Product = Product(),
    val quantity: Int = 1,
    val size: String = "",
    val colorHex: String = ""
) {
    val totalItemPrice: Double
        get() = product.finalPrice * quantity
}
