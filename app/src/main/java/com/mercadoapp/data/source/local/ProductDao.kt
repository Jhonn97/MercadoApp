package com.mercadoapp.data.source.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mercadoapp.data.model.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun delete(productId: Long)

    @Query("DELETE FROM products WHERE sessionId = :sessionId")
    suspend fun deleteProductsBySessionId(sessionId: Long)

    @Query("SELECT * FROM products WHERE sessionId = :sessionId AND isRemoved = 0 ORDER BY id DESC")
    fun getSessionProducts(sessionId: Long): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE sessionId = :sessionId ORDER BY id DESC")
    fun getAllSessionProducts(sessionId: Long): Flow<List<Product>>

    @Query("SELECT COALESCE(SUM(price * quantity), 0.0) FROM products WHERE sessionId = :sessionId AND isRemoved = 0")
    fun getTotalSpent(sessionId: Long): Flow<Double>

    @Query("SELECT DISTINCT name FROM products WHERE isRemoved = 0 ORDER BY name ASC")
    fun getDistinctProductNames(): Flow<List<String>>
}