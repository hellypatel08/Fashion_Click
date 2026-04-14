package com.example.fashionclick.model

data class CartItem(
    val product: Product = Product(),
    val quantity: Int = 1,
    val selectedSize: String = "",
    val selectedColorHex: String = ""
) {
    val totalItemPrice: Double
        get() = product.finalPrice * quantity
}
