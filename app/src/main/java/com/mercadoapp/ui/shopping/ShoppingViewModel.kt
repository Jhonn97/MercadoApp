package com.mercadoapp.ui.shopping

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoapp.domain.model.Product
import com.mercadoapp.domain.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShoppingUiState>(ShoppingUiState.Loading)
    val uiState: StateFlow<ShoppingUiState> = _uiState.asStateFlow()

    private var currentSessionId: Long? = null
    private var isInitialized = false

    // Obtém o sessionId da navegação se existir
    private val navSessionId: Long? = savedStateHandle.get<Long>("sessionId")

    init {
        // Carrega a sessão baseado no parâmetro de navegação
        if (navSessionId != null && navSessionId > 0) {
            loadSession(navSessionId)
        } else {
            loadCurrentSession()
        }
    }

    private fun loadCurrentSession() {
        if (isInitialized) return
        isInitialized = true

        viewModelScope.launch {
            val currentSession = repository.getCurrentSession()
            if (currentSession == null) {
                _uiState.value = ShoppingUiState.Inactive
            } else {
                currentSessionId = currentSession.id
                observeSession(currentSession.id)
            }
        }
    }

    fun loadSession(sessionId: Long) {
        if (currentSessionId == sessionId) return // Evita recarregar a mesma sessão

        isInitialized = true
        currentSessionId = sessionId

        viewModelScope.launch {
            observeSession(sessionId)
        }
    }

    private fun observeSession(sessionId: Long) {
        viewModelScope.launch {
            combine(
                repository.getSessionFlow(sessionId),
                repository.getSessionProducts(sessionId),
                repository.getTotalSpent(sessionId)
            ) { session, products, total ->
                if (session == null || session.isCompleted) {
                    ShoppingUiState.Inactive
                } else {
                    ShoppingUiState.Active(
                        session = session,
                        products = products,
                        totalSpent = total,
                        priceVariations = emptyMap()
                    )
                }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onRemoveProduct(product: Product) {
        viewModelScope.launch {
            repository.removeProduct(product.id)
        }
    }

    fun updateProduct(productToUpdate: Product, newName: String, newPrice: Double, newQuantity: Int) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ShoppingUiState.Active) {
                val updatedProduct = productToUpdate.copy(
                    name = newName,
                    price = newPrice,
                    quantity = newQuantity,
                    isEdited = true,
                    originalName = productToUpdate.originalName ?: productToUpdate.name,
                    originalPrice = productToUpdate.originalPrice ?: productToUpdate.price
                )
                repository.updateProduct(updatedProduct, currentState.session.id)
            }
        }
    }

    fun updateProductQuantity(product: Product, newQuantity: Int) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ShoppingUiState.Active && newQuantity > 0) {
                val updatedProduct = product.copy(quantity = newQuantity)
                repository.updateProduct(updatedProduct, currentState.session.id)
            }
        }
    }

    fun addProduct(name: String, price: Double, quantity: Int = 1) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ShoppingUiState.Active) {
                val newProduct = Product(
                    name = name,
                    price = price,
                    quantity = quantity
                )
                repository.addProduct(newProduct, currentState.session.id)
            }
        }
    }

    fun completeCurrentSession() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ShoppingUiState.Active) {
                repository.completeSession(currentState.session.id)
                _uiState.value = ShoppingUiState.PurchaseComplete(currentState.totalSpent)
            }
        }
    }
}