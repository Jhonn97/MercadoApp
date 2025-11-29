package com.mercadoapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_sessions")
data class ShoppingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String? = null,
    val mode: String = "ACCUMULATE",
    val budgetAmount: Double? = null,
    val totalSpent: Double = 0.0,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val isCompleted: Boolean = false
)

// Função de extensão para converter de data.model para domain.model
fun ShoppingSession.toDomain() = com.mercadoapp.domain.model.ShoppingSession(
    id = this.id,
    name = this.name,
    mode = com.mercadoapp.domain.model.ShoppingMode.fromString(this.mode),
    budgetAmount = this.budgetAmount,
    totalSpent = this.totalSpent,
    startedAt = this.startedAt,
    completedAt = this.completedAt,
    isCompleted = this.isCompleted
)

// Função de extensão para converter de domain.model para data.model
fun com.mercadoapp.domain.model.ShoppingSession.toData() = ShoppingSession(
    id = this.id,
    name = this.name,
    mode = this.mode.name,
    budgetAmount = this.budgetAmount,
    totalSpent = this.totalSpent,
    startedAt = this.startedAt,
    completedAt = this.completedAt,
    isCompleted = this.isCompleted
)