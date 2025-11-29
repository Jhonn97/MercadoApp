package com.mercadoapp.domain.repository

import com.mercadoapp.domain.model.Product
import com.mercadoapp.domain.model.ShoppingSession
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {

    // Session operations
    suspend fun createSession(session: ShoppingSession): Long
    suspend fun getCurrentSession(): ShoppingSession?
    suspend fun getAllActiveSessions(): List<ShoppingSession>
    suspend fun getSessionById(sessionId: Long): ShoppingSession?
    fun getSessionFlow(sessionId: Long): Flow<ShoppingSession?>
    suspend fun completeSession(sessionId: Long)
    suspend fun deleteSession(sessionId: Long)
    suspend fun deleteAllCompletedSessions()
    suspend fun renameSession(sessionId: Long, newName: String)
    fun getCompletedSessions(): Flow<List<ShoppingSession>>

    // Product operations
    suspend fun addProduct(product: Product, sessionId: Long): Long
    suspend fun updateProduct(product: Product, sessionId: Long)
    suspend fun removeProduct(productId: Long)
    fun getSessionProducts(sessionId: Long): Flow<List<Product>>
    fun getAllSessionProducts(sessionId: Long): Flow<List<Product>>
    fun getTotalSpent(sessionId: Long): Flow<Double>

    // History
    suspend fun getSessionWithProducts(sessionId: Long): Pair<ShoppingSession?, List<Product>>

    // Product names for suggestions
    fun getDistinctProductNames(): Flow<List<String>>
}