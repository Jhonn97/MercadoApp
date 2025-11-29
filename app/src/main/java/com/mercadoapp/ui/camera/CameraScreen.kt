package com.mercadoapp.ui.camera

import android.Manifest
import android.view.ViewGroup
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    navController: NavController,
    viewModel: CameraViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear Preços") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("shopping") }) {
                        Icon(Icons.Default.List, "Ver Lista")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (cameraPermissionState.status.isGranted) {
                CameraContent(viewModel = viewModel, uiState = uiState)
            } else {
                PermissionRequestScreen(permissionState = cameraPermissionState)
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun PermissionRequestScreen(
    permissionState: com.google.accompanist.permissions.PermissionState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Permissão de Câmera Necessária",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (permissionState.status.shouldShowRationale) {
                "A câmera é necessária para escanear os preços dos produtos. Por favor, conceda a permissão nas configurações."
            } else {
                "Precisamos de acesso à câmera para escanear preços automaticamente."
            },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { permissionState.launchPermissionRequest() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Conceder Permissão")
        }
    }
}

@Composable
private fun CameraContent(viewModel: CameraViewModel, uiState: CameraUiState) {
    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreview(onTextRecognized = viewModel::processText)

        // Indicador de scanning
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                )
            ) {
                Text(
                    text = "Aponte a câmera para um preço",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        if (uiState is CameraUiState.PriceFound) {
            AddProductDialog(
                price = uiState.price,
                suggestedName = uiState.suggestedName,
                allProductNames = uiState.allNames,
                onConfirm = { name, finalPrice, quantity ->
                    viewModel.addProduct(name, finalPrice, quantity)
                    viewModel.resumeScanning()
                },
                onDismiss = { viewModel.resumeScanning() }
            )
        }
    }
}

@Composable
private fun AddProductDialog(
    price: Double,
    suggestedName: String,
    allProductNames: List<String>,
    onConfirm: (String, Double, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var productName by remember(suggestedName) { mutableStateOf(suggestedName) }
    var priceText by remember(price) {
        mutableStateOf(String.format(Locale("pt", "BR"), "%.2f", price))
    }
    var quantityText by remember { mutableStateOf("1") }
    var showError by remember { mutableStateOf(false) }

    val suggestions = remember(productName, allProductNames) {
        if (productName.isBlank()) {
            emptyList()
        } else {
            allProductNames.filter { it.contains(productName, ignoreCase = true) }.take(5)
        }
    }

    // Calcula o total
    val currentPrice = priceText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val currentQuantity = quantityText.toIntOrNull() ?: 1
    val total = currentPrice * currentQuantity

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Produto") },
        text = {
            Column {
                // Campo de preço editável
                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        if (it.isEmpty() || it.matches(Regex("^\\d*,?\\d{0,2}$"))) {
                            priceText = it
                            showError = false
                        }
                    },
                    label = { Text("Preço (R$)") },
                    isError = showError && priceText.isEmpty(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    supportingText = { Text("Edite o preço se necessário") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Campo de nome
                OutlinedTextField(
                    value = productName,
                    onValueChange = {
                        productName = it
                        showError = false
                    },
                    label = { Text("Nome do Produto") },
                    singleLine = true,
                    isError = showError && productName.isBlank(),
                    modifier = Modifier.fillMaxWidth()
                )

                // Sugestões
                if (suggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Sugestões:", style = MaterialTheme.typography.labelMedium)
                    LazyColumn(modifier = Modifier.heightIn(max = 100.dp)) {
                        items(suggestions) { suggestion ->
                            Text(
                                text = suggestion,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { productName = suggestion }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Divider()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Campo de quantidade
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Quantidade:",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d+$"))) {
                                quantityText = it
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.width(80.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                // Mostrar total
                if (currentQuantity > 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Total: R$ ${String.format(Locale("pt", "BR"), "%.2f", total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalPrice = priceText.replace(",", ".").toDoubleOrNull()
                    val quantity = quantityText.toIntOrNull() ?: 1
                    if (productName.isNotBlank() && finalPrice != null && finalPrice > 0) {
                        onConfirm(productName, finalPrice, quantity)
                    } else {
                        showError = true
                    }
                },
                enabled = productName.isNotBlank()
            ) {
                Text("Adicionar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun CameraPreview(
    onTextRecognized: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraController = remember { LifecycleCameraController(context) }

    LaunchedEffect(cameraController) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        cameraController.setImageAnalysisAnalyzer(
            ContextCompat.getMainExecutor(context),
            MlKitTextAnalyzer(
                recognizer = recognizer,
                onTextFound = onTextRecognized
            )
        )
    }

    DisposableEffect(lifecycleOwner) {
        cameraController.bindToLifecycle(lifecycleOwner)
        onDispose {
            cameraController.unbind()
        }
    }

    AndroidView(
        factory = {
            PreviewView(it).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                controller = cameraController
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}