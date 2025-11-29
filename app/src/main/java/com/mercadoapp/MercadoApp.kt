package com.mercadoapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Classe Application customizada.
 * A anotação @HiltAndroidApp inicializa o Hilt para a injeção de dependência.
 */
@HiltAndroidApp
class MercadoApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // A inicialização de componentes agora pode ser feita via Hilt
    }
}
