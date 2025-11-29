package com.mercadoapp.domain.model

data class ShoppingSession(
    val id: Long = 0,
    val name: String? = null,
    val mode: ShoppingMode,
    val budgetAmount: Double? = null,
    val totalSpent: Double = 0.0,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val isCompleted: Boolean = false
) {
    val remainingBudget: Double?
        get() = budgetAmount?.minus(totalSpent)

    val budgetPercentageUsed: Float?
        get() = budgetAmount?.let { (totalSpent / it * 100).toFloat() }

    val savedAmount: Double?
        get() = remainingBudget?.takeIf { it > 0 }

    val displayName: String
        get() = name ?: "Lista #$id"
}

enum class ShoppingMode {
    ACCUMULATE,
    BUDGET;

    companion object {
        fun fromString(value: String): ShoppingMode {
            return when (value) {
                "ACCUMULATE" -> ACCUMULATE
                "BUDGET" -> BUDGET
                else -> ACCUMULATE
            }
        }
    }
}