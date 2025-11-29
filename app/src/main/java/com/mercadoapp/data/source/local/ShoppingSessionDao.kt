package com.mercadoapp.data.source.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.mercadoapp.data.model.SessionWithProducts
import com.mercadoapp.data.model.ShoppingSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ShoppingSession): Long

    @Query("SELECT * FROM shopping_sessions WHERE isCompleted = 0 ORDER BY startedAt DESC LIMIT 1")
    suspend fun getCurrentSession(): ShoppingSession?

    @Query("SELECT * FROM shopping_sessions WHERE isCompleted = 0 ORDER BY startedAt DESC")
    suspend fun getAllActiveSessions(): List<ShoppingSession>

    @Query("SELECT * FROM shopping_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): ShoppingSession?

    @Query("SELECT * FROM shopping_sessions WHERE id = :sessionId")
    fun getSessionFlow(sessionId: Long): Flow<ShoppingSession?>

    @Query("""
        UPDATE shopping_sessions 
        SET isCompleted = 1, 
            completedAt = :completedAt,
            totalSpent = (
                SELECT COALESCE(SUM(price * quantity), 0.0) 
                FROM products 
                WHERE sessionId = :sessionId AND isRemoved = 0
            )
        WHERE id = :sessionId
    """)
    suspend fun completeSession(sessionId: Long, completedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM shopping_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("SELECT id FROM shopping_sessions WHERE isCompleted = 1")
    suspend fun getCompletedSessionIds(): List<Long>

    @Query("DELETE FROM shopping_sessions WHERE isCompleted = 1")
    suspend fun deleteAllCompletedSessions()

    @Query("UPDATE shopping_sessions SET name = :newName WHERE id = :sessionId")
    suspend fun renameSession(sessionId: Long, newName: String)

    @Query("SELECT * FROM shopping_sessions WHERE isCompleted = 1 ORDER BY completedAt DESC")
    fun getCompletedSessions(): Flow<List<ShoppingSession>>

    @Transaction
    @Query("SELECT * FROM shopping_sessions WHERE id = :sessionId")
    suspend fun getSessionWithProducts(sessionId: Long): SessionWithProducts?
}