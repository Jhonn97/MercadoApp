package com.mercadoapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cores inspiradas em supermercados - Psicologia das Cores
// Verde: Frescor, economia, saúde (cor principal de mercados)
// Laranja: Energia, promoções, chamadas para ação
// Vermelho: Urgência, ofertas especiais
// Azul: Confiança, profissionalismo

private val SupermarketGreen = Color(0xFF2E7D32) // Verde escuro (fresco, natural)
private val SupermarketGreenLight = Color(0xFF4CAF50) // Verde médio
private val SupermarketGreenVeryLight = Color(0xFFE8F5E9) // Verde clarinho

private val OfferOrange = Color(0xFFFF6F00) // Laranja promoção
private val OfferOrangeLight = Color(0xFFFF9800) // Laranja claro
private val OfferOrangeVeryLight = Color(0xFFFFF3E0) // Laranja clarinho

private val AlertRed = Color(0xFFD32F2F) // Vermelho alerta
private val AlertRedLight = Color(0xFFEF5350) // Vermelho claro
private val AlertRedVeryLight = Color(0xFFFFEBEE) // Vermelho clarinho

private val TrustBlue = Color(0xFF1976D2) // Azul confiança
private val TrustBlueLight = Color(0xFF42A5F5) // Azul claro

private val NeutralGray = Color(0xFF757575)
private val LightGray = Color(0xFFF5F5F5)
private val DarkGray = Color(0xFF424242)

// Tema Claro - Principal
private val LightColorScheme = lightColorScheme(
    // Cores principais - Verde Supermercado
    primary = SupermarketGreen,
    onPrimary = Color.White,
    primaryContainer = SupermarketGreenVeryLight,
    onPrimaryContainer = SupermarketGreen,

    // Cores secundárias - Laranja Promoção
    secondary = OfferOrange,
    onSecondary = Color.White,
    secondaryContainer = OfferOrangeVeryLight,
    onSecondaryContainer = OfferOrange,

    // Cores terciárias - Azul Confiança
    tertiary = TrustBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE3F2FD),
    onTertiaryContainer = TrustBlue,

    // Erro - Vermelho
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedVeryLight,
    onErrorContainer = AlertRed,

    // Background
    background = Color.White,
    onBackground = Color(0xFF1C1B1F),

    // Surface
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = LightGray,
    onSurfaceVariant = NeutralGray,

    // Outline
    outline = Color(0xFFCAC4D0),
    outlineVariant = Color(0xFFE0E0E0)
)

// Tema Escuro - Opcional
private val DarkColorScheme = darkColorScheme(
    primary = SupermarketGreenLight,
    onPrimary = Color(0xFF003910),
    primaryContainer = Color(0xFF005319),
    onPrimaryContainer = Color(0xFF7FDB86),

    secondary = OfferOrangeLight,
    onSecondary = Color(0xFF4D2800),
    secondaryContainer = Color(0xFF6F3900),
    onSecondaryContainer = Color(0xFFFFDCC1),

    tertiary = TrustBlueLight,
    onTertiary = Color(0xFF003258),
    tertiaryContainer = Color(0xFF00497D),
    onTertiaryContainer = Color(0xFFD0E4FF),

    error = AlertRedLight,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),

    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0)
)

@Composable
fun MercadoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}