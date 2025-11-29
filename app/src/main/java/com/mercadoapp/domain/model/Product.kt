package com.mercadoapp.domain.model

data class Product(
    val id: Long = 0,
    val name: String,
    val price: Double,
    val quantity: Int = 1,
    val isRemoved: Boolean = false,
    val isEdited: Boolean = false,
    val originalPrice: Double? = null,
    val originalName: String? = null
) {
    val totalPrice: Double
        get() = price * quantity
}