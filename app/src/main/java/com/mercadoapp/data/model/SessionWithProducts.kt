package com.mercadoapp.data.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Data class que representa a relação entre uma ShoppingSession e sua lista de Produtos.
 * O Room usará esta classe para buscar os dados relacionados em uma única query.
 */
data class SessionWithProducts(
    @Embedded val session: ShoppingSession,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val products: List<Product>
)
