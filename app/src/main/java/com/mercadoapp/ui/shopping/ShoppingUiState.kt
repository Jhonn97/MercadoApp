package com.mercadoapp.ui.shopping

import com.mercadoapp.domain.model.Product
import com.mercadoapp.domain.model.ShoppingSession

/**
 * Representa os diferentes estados possíveis da tela de compras.
 */
sealed class ShoppingUiState {
    /**
     * Estado inicial, esperando que o usuário escolha o modo da sessão.
     */
    object Loading : ShoppingUiState()

    /**
     * Estado em que não há uma sessão de compras ativa.
     */
    object Inactive : ShoppingUiState()

    /**
     * Estado principal, mostrando a sessão de compras ativa.
     */
    data class Active(
        val session: ShoppingSession,
        val products: List<Product>,
        val totalSpent: Double,
        val priceVariations: Map<Long, Double>
    ) : ShoppingUiState()

    /**
     * Estado para mostrar o resumo da compra finalizada.
     */
    data class PurchaseComplete(val total: Double) : ShoppingUiState()
}