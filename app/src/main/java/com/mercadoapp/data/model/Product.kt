package com.mercadoapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [androidx.room.Index(value = ["sessionId"])]
)
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: Long = 0,
    val name: String,
    val price: Double,
    val quantity: Int = 1,
    val isRemoved: Boolean = false,
    val isEdited: Boolean = false,
    val originalPrice: Double? = null,
    val originalName: String? = null
) {
    @Ignore
    val totalPrice: Double = price * quantity
}

// Função de extensão para converter de data.model para domain.model
fun Product.toDomain() = com.mercadoapp.domain.model.Product(
    id = this.id,
    name = this.name,
    price = this.price,
    quantity = this.quantity,
    isRemoved = this.isRemoved,
    isEdited = this.isEdited,
    originalPrice = this.originalPrice,
    originalName = this.originalName
)

// Função de extensão para converter de domain.model para data.model
// Note: sessionId precisa ser fornecido separadamente
fun com.mercadoapp.domain.model.Product.toData(sessionId: Long) = Product(
    id = this.id,
    sessionId = sessionId,
    name = this.name,
    price = this.price,
    quantity = this.quantity,
    isRemoved = this.isRemoved,
    isEdited = this.isEdited,
    originalPrice = this.originalPrice,
    originalName = this.originalName
)