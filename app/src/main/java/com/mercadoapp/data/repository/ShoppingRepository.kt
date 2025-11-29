package com.mercadoapp.data.repository

import com.mercadoapp.data.model.Product
import com.mercadoapp.data.model.SessionWithProducts
import com.mercadoapp.data.model.ShoppingSession
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {

    // ... (outras funções)

    // History
    suspend fun getSessionWithProducts(sessionId: Long): SessionWithProducts? // Assinatura atualizada
    suspend fun getLastPriceForProduct(productName: String): Product?

    // Autocomplete
    fun getDistinctProductNames(): Flow<List<String>>
}