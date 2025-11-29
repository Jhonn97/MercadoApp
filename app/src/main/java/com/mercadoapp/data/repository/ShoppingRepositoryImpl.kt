package com.mercadoapp.data.repository

import com.mercadoapp.data.model.toData
import com.mercadoapp.data.model.toDomain
import com.mercadoapp.data.source.local.ProductDao
import com.mercadoapp.data.source.local.ShoppingSessionDao
import com.mercadoapp.domain.model.Product
import com.mercadoapp.domain.model.ShoppingSession
import com.mercadoapp.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ShoppingRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val sessionDao: ShoppingSessionDao
) : ShoppingRepository {

    // ========== SESSION OPERATIONS ==========

    override suspend fun createSession(session: ShoppingSession): Long {
        return sessionDao.insert(session.toData())
    }

    override suspend fun getCurrentSession(): ShoppingSession? {
        return sessionDao.getCurrentSession()?.toDomain()
    }

    override suspend fun getAllActiveSessions(): List<ShoppingSession> {
        return sessionDao.getAllActiveSessions().map { it.toDomain() }
    }

    override suspend fun getSessionById(sessionId: Long): ShoppingSession? {
        return sessionDao.getSessionById(sessionId)?.toDomain()
    }

    override fun getSessionFlow(sessionId: Long): Flow<ShoppingSession?> {
        return sessionDao.getSessionFlow(sessionId).map { it?.toDomain() }
    }

    override suspend fun completeSession(sessionId: Long) {
        sessionDao.completeSession(sessionId)
    }

    override suspend fun deleteSession(sessionId: Long) {
        // Primeiro exclui os produtos da sessão
        productDao.deleteProductsBySessionId(sessionId)
        // Depois exclui a sessão
        sessionDao.deleteSession(sessionId)
    }

    override suspend fun deleteAllCompletedSessions() {
        val completedSessionIds = sessionDao.getCompletedSessionIds()
        completedSessionIds.forEach { sessionId ->
            productDao.deleteProductsBySessionId(sessionId)
        }
        sessionDao.deleteAllCompletedSessions()
    }

    override suspend fun renameSession(sessionId: Long, newName: String) {
        sessionDao.renameSession(sessionId, newName)
    }

    override fun getCompletedSessions(): Flow<List<ShoppingSession>> {
        return sessionDao.getCompletedSessions().map { sessions ->
            sessions.map { it.toDomain() }
        }
    }

    // ========== PRODUCT OPERATIONS ==========

    override suspend fun addProduct(product: Product, sessionId: Long): Long {
        return productDao.insert(product.toData(sessionId))
    }

    override suspend fun updateProduct(product: Product, sessionId: Long) {
        productDao.update(product.toData(sessionId))
    }

    override suspend fun removeProduct(productId: Long) {
        productDao.delete(productId)
    }

    override fun getSessionProducts(sessionId: Long): Flow<List<Product>> {
        return productDao.getSessionProducts(sessionId).map { products ->
            products.map { it.toDomain() }
        }
    }

    override fun getAllSessionProducts(sessionId: Long): Flow<List<Product>> {
        return productDao.getAllSessionProducts(sessionId).map { products ->
            products.map { it.toDomain() }
        }
    }

    override fun getTotalSpent(sessionId: Long): Flow<Double> {
        return productDao.getTotalSpent(sessionId)
    }

    // ========== HISTORY ==========

    override suspend fun getSessionWithProducts(sessionId: Long): Pair<ShoppingSession?, List<Product>> {
        val sessionWithProducts = sessionDao.getSessionWithProducts(sessionId)
        return if (sessionWithProducts != null) {
            val domainSession = sessionWithProducts.session.toDomain()
            val domainProducts = sessionWithProducts.products.map { it.toDomain() }
            Pair(domainSession, domainProducts)
        } else {
            Pair(null, emptyList())
        }
    }

    override fun getDistinctProductNames(): Flow<List<String>> {
        return productDao.getDistinctProductNames()
    }
}