package com.mercadoapp.data.model

import androidx.room.TypeConverter

/**
 * Conversor de tipos para o Room Database.
 * Na verdade, não precisamos deste conversor pois já salvamos como String.
 * Deixo vazio para evitar erros de compilação, mas pode ser removido.
 */
class ShoppingModeConverter {
    // Não é necessário conversores pois já trabalhamos com String no banco
}