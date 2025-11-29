package com.mercadoapp.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoapp.domain.model.Product
import com.mercadoapp.domain.model.ShoppingSession
import com.mercadoapp.domain.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Data class que representa os detalhes de uma sessão com seus produtos.
 * Usa os tipos da camada domain.
 */
data class SessionDetails(
    val session: ShoppingSession?,
    val products: List<Product>
)

@HiltViewModel
class HistoryDetailViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _sessionDetails = MutableStateFlow<SessionDetails?>(null)
    val sessionDetails: StateFlow<SessionDetails?> = _sessionDetails.asStateFlow()

    init {
        // Pega o ID da sessão que foi passado como argumento na navegação
        val sessionId = savedStateHandle.get<Long>("sessionId")
        if (sessionId != null) {
            loadSessionDetails(sessionId)
        }
    }

    private fun loadSessionDetails(sessionId: Long) {
        viewModelScope.launch {
            val (session, products) = repository.getSessionWithProducts(sessionId)
            _sessionDetails.value = SessionDetails(
                session = session,
                products = products
            )
        }
    }
}