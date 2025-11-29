package com.mercadoapp.ui.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoapp.domain.model.Product
import com.mercadoapp.domain.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CameraUiState {
    object Scanning : CameraUiState()
    data class PriceFound(
        val price: Double,
        val suggestedName: String,
        val allNames: List<String>
    ) : CameraUiState()
}

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val repository: ShoppingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CameraUiState>(CameraUiState.Scanning)
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var isProcessing = false
    private var allProductNames = emptyList<String>()

    // Cache para evitar reconhecer o mesmo preço repetidamente
    private var lastRecognizedPrice: Double? = null
    private var lastRecognizedTime: Long = 0
    private val recognitionCooldown = 2000L // 2 segundos

    init {
        loadProductNames()
    }

    private fun loadProductNames() {
        viewModelScope.launch {
            repository.getDistinctProductNames().collect { names ->
                allProductNames = names
            }
        }
    }

    fun processText(rawText: String) {
        if (isProcessing) return

        // Verifica cooldown
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastRecognizedTime < recognitionCooldown) return

        // Limpa e divide o texto em linhas
        val lines = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        // Primeiro, tenta encontrar preços em linhas que parecem etiquetas de preço
        // (linhas curtas com formato de preço claro)
        val priceCandidate = findBestPriceCandidate(lines)

        if (priceCandidate != null) {
            // Evita reconhecer o mesmo preço muito rapidamente
            if (priceCandidate.price == lastRecognizedPrice &&
                currentTime - lastRecognizedTime < 5000) {
                return
            }

            isProcessing = true
            lastRecognizedPrice = priceCandidate.price
            lastRecognizedTime = currentTime

            // Tenta encontrar nome do produto próximo ao preço
            val suggestedName = findProductName(lines, priceCandidate.originalLine)

            _uiState.value = CameraUiState.PriceFound(
                price = priceCandidate.price,
                suggestedName = suggestedName,
                allNames = allProductNames
            )
        }
    }

    data class PriceCandidate(
        val price: Double,
        val confidence: Int, // Maior = mais confiável
        val originalLine: String
    )

    /**
     * Encontra o melhor candidato a preço analisando todas as linhas.
     * Prioriza linhas que parecem etiquetas de preço de supermercado.
     */
    private fun findBestPriceCandidate(lines: List<String>): PriceCandidate? {
        val candidates = mutableListOf<PriceCandidate>()

        for (line in lines) {
            val result = extractPriceWithConfidence(line)
            if (result != null) {
                candidates.add(PriceCandidate(result.first, result.second, line))
            }
        }

        if (candidates.isEmpty()) return null

        // Ordena por confiança (maior primeiro) e retorna o melhor
        return candidates.maxByOrNull { it.confidence }
    }

    /**
     * Extrai preço de uma linha de texto com nível de confiança.
     * Retorna par (preço, confiança) ou null se não encontrar.
     *
     * Confiança:
     * - 100: Preço com R$ explícito
     * - 80: Preço em linha curta (provável etiqueta)
     * - 60: Preço com formato brasileiro claro (X,XX)
     * - 40: Preço genérico
     * - 20: Números que podem ser preço
     */
    private fun extractPriceWithConfidence(text: String): Pair<Double, Int>? {
        val originalText = text.trim()

        // Ignora linhas muito longas (provavelmente não são preços)
        if (originalText.length > 30) return null

        // Ignora linhas que parecem códigos de barras
        if (originalText.matches(Regex("^\\d{8,}$"))) return null

        // Ignora datas
        if (originalText.matches(Regex(".*\\d{2}[/.-]\\d{2}[/.-]\\d{2,4}.*"))) return null

        // Normaliza o texto
        var cleaned = originalText
            .replace("\\s+".toRegex(), " ")
            // Normaliza caracteres subscrito/sobrescrito
            .replace("₀", "0").replace("⁰", "0")
            .replace("₁", "1").replace("¹", "1")
            .replace("₂", "2").replace("²", "2")
            .replace("₃", "3").replace("³", "3")
            .replace("₄", "4").replace("⁴", "4")
            .replace("₅", "5").replace("⁵", "5")
            .replace("₆", "6").replace("⁶", "6")
            .replace("₇", "7").replace("⁷", "7")
            .replace("₈", "8").replace("⁸", "8")
            .replace("₉", "9").replace("⁹", "9")
            // Normaliza separadores
            .replace("·", ".")
            .replace("•", ".")

        // ALTA CONFIANÇA: Preço com R$ explícito
        val rsPattern = Regex("""R\s*\$\s*(\d{1,4})[,.](\d{2})""", RegexOption.IGNORE_CASE)
        rsPattern.find(cleaned)?.let { match ->
            val price = "${match.groupValues[1]}.${match.groupValues[2]}".toDoubleOrNull()
            if (price != null && price in 0.50..999.99) {
                return Pair(price, 100)
            }
        }

        // ALTA CONFIANÇA: Linha curta com só número e separador (etiqueta de preço)
        // Ex: "5,49" ou "12.99" sozinho na linha
        if (originalText.length <= 8) {
            val shortPricePattern = Regex("""^(\d{1,3})[,.](\d{2})$""")
            shortPricePattern.find(cleaned)?.let { match ->
                val price = "${match.groupValues[1]}.${match.groupValues[2]}".toDoubleOrNull()
                if (price != null && price in 0.50..999.99) {
                    return Pair(price, 90)
                }
            }
        }

        // MÉDIA CONFIANÇA: Preço com formato brasileiro claro
        val brazilianPattern = Regex("""(?<!\d)(\d{1,3})[,](\d{2})(?!\d)""")
        brazilianPattern.find(cleaned)?.let { match ->
            val price = "${match.groupValues[1]}.${match.groupValues[2]}".toDoubleOrNull()
            // Ignora preços muito baixos (provavelmente códigos) ou muito altos
            if (price != null && price in 0.50..500.00) {
                // Mais confiança se a linha for curta
                val confidence = if (originalText.length <= 15) 70 else 50
                return Pair(price, confidence)
            }
        }

        // MÉDIA CONFIANÇA: Padrão supermercado com espaço (5 49)
        val supermarketPattern = Regex("""(?<!\d)(\d{1,2})\s+(\d{2})(?!\d)""")
        supermarketPattern.find(cleaned)?.let { match ->
            val price = "${match.groupValues[1]}.${match.groupValues[2]}".toDoubleOrNull()
            if (price != null && price in 0.50..200.00) {
                return Pair(price, 60)
            }
        }

        // BAIXA CONFIANÇA: Padrão com ponto
        val dotPattern = Regex("""(?<!\d)(\d{1,3})[.](\d{2})(?!\d)""")
        dotPattern.find(cleaned)?.let { match ->
            val price = "${match.groupValues[1]}.${match.groupValues[2]}".toDoubleOrNull()
            if (price != null && price in 0.50..500.00) {
                return Pair(price, 40)
            }
        }

        return null
    }

    /**
     * Extrai preço de uma linha de texto (método legado para compatibilidade).
     */
    private fun extractPrice(text: String): Double? {
        return extractPriceWithConfidence(text)?.first
    }

    /**
     * Tenta encontrar o nome do produto nas linhas próximas ao preço.
     * Usa heurísticas para filtrar códigos de barras e texto inválido.
     */
    private fun findProductName(lines: List<String>, priceLine: String): String {
        val priceIndex = lines.indexOf(priceLine)

        // Procura nas linhas anteriores primeiro (mais provável ter o nome)
        // Depois nas linhas posteriores
        val searchOrder = mutableListOf<Int>()

        // Adiciona linhas anteriores (de perto para longe)
        for (i in 1..3) {
            if (priceIndex - i >= 0) searchOrder.add(priceIndex - i)
        }
        // Adiciona linhas posteriores
        for (i in 1..2) {
            if (priceIndex + i < lines.size) searchOrder.add(priceIndex + i)
        }

        for (i in searchOrder) {
            val line = lines[i]
            if (isValidProductName(line)) {
                return cleanProductName(line)
            }
        }

        return "" // Retorna vazio se não encontrar nome válido
    }

    /**
     * Verifica se uma linha parece ser um nome de produto válido.
     */
    private fun isValidProductName(text: String): Boolean {
        val cleaned = text.trim()

        // Rejeita se for muito curto (menos de 3 caracteres)
        if (cleaned.length < 3) return false

        // Rejeita se for muito longo
        if (cleaned.length > 60) return false

        // Rejeita códigos de barras (sequências longas de números)
        if (cleaned.matches(Regex("^\\d{4,}$"))) return false

        // Rejeita se for só números e pontuação
        if (cleaned.matches(Regex("^[\\d\\s.,;:/-]+$"))) return false

        // Rejeita se tiver símbolo de moeda
        if (cleaned.contains("R$", ignoreCase = true)) return false
        if (cleaned.contains("$")) return false

        // Rejeita datas
        if (cleaned.matches(Regex(".*\\d{2}[/.-]\\d{2}[/.-]\\d{2,4}.*"))) return false

        // Rejeita se tiver muitos números consecutivos (códigos)
        if (Regex("\\d{4,}").containsMatchIn(cleaned)) return false

        // Rejeita nomes que são só letras e números curtos (como "B9", "A1")
        if (cleaned.matches(Regex("^[A-Za-z]\\d+$"))) return false
        if (cleaned.matches(Regex("^\\d+[A-Za-z]$"))) return false

        // Rejeita se parecer código alfanumérico (ex: "ABC123", "12ABC")
        if (cleaned.matches(Regex("^[A-Za-z]{1,3}\\d{1,4}$"))) return false
        if (cleaned.matches(Regex("^\\d{1,4}[A-Za-z]{1,3}$"))) return false

        // Rejeita palavras comuns de etiquetas que não são nomes de produtos
        val blacklist = listOf(
            "codigo", "cod", "barras", "validade", "val", "venc",
            "fabricacao", "fab", "lote", "unidade", "total",
            "peso", "liquido", "bruto", "qtd", "quantidade",
            "cnpj", "cpf", "nfe", "nota", "fiscal", "cupom",
            "troco", "dinheiro", "cartao", "credito", "debito",
            "subtotal", "desconto", "acrescimo", "preco", "price",
            "zero", "lactose", "lacto", "alto", "baixo", "super",
            "crocante", "branco", "preto", "azul", "vermelho",
            "100%", "100g", "200g", "500g", "1kg", "2kg"
        )
        val lowerText = cleaned.lowercase()

        // Rejeita se a linha inteira for só uma palavra da blacklist
        if (blacklist.any { lowerText == it }) {
            return false
        }

        // Aceita se tiver pelo menos 50% de letras
        val letterCount = cleaned.count { it.isLetter() }
        val letterPercentage = if (cleaned.isNotEmpty()) letterCount.toFloat() / cleaned.length else 0f

        // Precisa ter pelo menos 3 letras
        if (letterCount < 3) return false

        return letterPercentage >= 0.5
    }

    /**
     * Limpa e formata o nome do produto.
     */
    private fun cleanProductName(text: String): String {
        return text
            .trim()
            .replace(Regex("\\s{2,}"), " ") // Remove espaços múltiplos
            .replace(Regex("[^a-zA-ZÀ-ÿ0-9\\s\\-]"), "") // Remove caracteres especiais
            .take(50) // Limita tamanho
            .trim()
            .lowercase()
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar { it.uppercase() }
            }
    }

    fun addProduct(name: String, price: Double, quantity: Int = 1) {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            session?.let {
                val product = Product(
                    name = name,
                    price = price,
                    quantity = quantity
                )
                repository.addProduct(product, it.id)
            }
        }
    }

    fun resumeScanning() {
        isProcessing = false
        _uiState.value = CameraUiState.Scanning
    }
}