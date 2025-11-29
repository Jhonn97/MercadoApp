package com.mercadoapp.ui.camera

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognizer

/**
 * Analisador de imagem que usa o ML Kit para detectar texto em cada frame da câmera.
 */
class MlKitTextAnalyzer(
    private val recognizer: TextRecognizer,
    private val onTextFound: (String) -> Unit
) : ImageAnalysis.Analyzer {

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    // Se encontrar texto, passa o texto completo para o callback
                    if (visionText.text.isNotBlank()) {
                        onTextFound(visionText.text)
                    }
                }
                .addOnFailureListener { e ->
                    // Em caso de falha, podemos logar o erro
                    e.printStackTrace()
                }
                .addOnCompleteListener {
                    // Garante que a imagem seja fechada para que o próximo frame possa ser processado
                    imageProxy.close()
                }
        }
    }
}
