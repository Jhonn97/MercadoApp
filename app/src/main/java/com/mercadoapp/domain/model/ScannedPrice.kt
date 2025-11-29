package com.mercadoapp.domain.model

data class ScannedPrice(
    val productName: String,
    val price: Double,
    val confidence: Float = 0.0f,
    val rawText: String = ""
)