package com.mercadoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.mercadoapp.ui.navigation.AppNavigation
import com.mercadoapp.ui.theme.MercadoAppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Activity principal e ponto de entrada da UI.
 * A anotação @AndroidEntryPoint permite a injeção de dependências pelo Hilt.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MercadoAppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // Inicializa o sistema de navegação do aplicativo
                    AppNavigation()
                }
            }
        }
    }
}
