package com.mercadoapp.ui.shopping

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mercadoapp.domain.model.Product
import java.util.Locale

// Função segura para vibrar o dispositivo
private fun vibrateDevice(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(300)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(
    navController: NavController,
    sessionId: Long? = null,
    viewModel: ShoppingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Product?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf<Product?>(null) }
    var budgetExceededShown by remember { mutableStateOf(false) }
    var hasVibratedForExceed by remember { mutableStateOf(false) }

    // Verifica se passou o orçamento
    LaunchedEffect(uiState) {
        val currentState = uiState
        if (currentState is ShoppingUiState.Active) {
            val budget = currentState.session.budgetAmount
            val totalSpent = currentState.totalSpent

            if (budget != null && totalSpent > budget) {
                if (!budgetExceededShown) {
                    budgetExceededShown = true
                }
                if (!hasVibratedForExceed) {
                    hasVibratedForExceed = true
                    vibrateDevice(context)
                }
            } else {
                if (budget != null && totalSpent <= budget) {
                    budgetExceededShown = false
                    hasVibratedForExceed = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Compras") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
                    }
                },
                actions = {
                    if (uiState is ShoppingUiState.Active) {
                        IconButton(onClick = { navController.navigate("camera") }) {
                            Icon(Icons.Default.CameraAlt, "Escanear")
                        }
                        TextButton(
                            onClick = {
                                viewModel.completeCurrentSession()
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        ) {
                            Text("Finalizar")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState is ShoppingUiState.Active) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, "Adicionar")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = uiState) {
                is ShoppingUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is ShoppingUiState.Active -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        TotalCard(
                            totalSpent = state.totalSpent,
                            budgetAmount = state.session.budgetAmount,
                            budgetExceeded = budgetExceededShown
                        )

                        if (budgetExceededShown && state.session.budgetAmount != null) {
                            val exceeded = state.totalSpent - state.session.budgetAmount
                            BudgetExceededBanner(exceededAmount = exceeded)
                        }

                        ProductList(
                            modifier = Modifier.weight(1f),
                            products = state.products,
                            onRemove = { showDeleteConfirmDialog = it },
                            onEdit = { showEditDialog = it },
                            onUpdateQuantity = { product, newQuantity ->
                                viewModel.updateProductQuantity(product, newQuantity)
                            }
                        )
                    }
                }
                is ShoppingUiState.Inactive -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Nenhuma compra ativa.")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { navController.navigate("home") }) {
                            Text("Voltar ao Menu")
                        }
                    }
                }
                is ShoppingUiState.PurchaseComplete -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Compra finalizada!",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(onClick = { navController.navigate("home") }) {
                            Text("Voltar ao Menu")
                        }
                    }
                }
            }
        }
    }

    // Diálogo de confirmação de exclusão
    showDeleteConfirmDialog?.let { product ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Excluir Produto") },
            text = {
                Text("Deseja realmente excluir \"${product.name}\" da lista?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onRemoveProduct(product)
                        showDeleteConfirmDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo: Adicionar produto
    if (showAddDialog) {
        AddProductDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, price, quantity ->
                viewModel.addProduct(name, price, quantity)
                showAddDialog = false
            }
        )
    }

    // Diálogo: Editar produto
    showEditDialog?.let { product ->
        EditProductDialog(
            product = product,
            onDismiss = { showEditDialog = null },
            onConfirm = { name, price, quantity ->
                viewModel.updateProduct(product, name, price, quantity)
                showEditDialog = null
            }
        )
    }
}

@Composable
fun TotalCard(
    totalSpent: Double,
    budgetAmount: Double?,
    budgetExceeded: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (budgetExceeded && budgetAmount != null) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "R$ ${String.format(Locale("pt", "BR"), "%.2f", totalSpent)}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (budgetExceeded && budgetAmount != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }

                if (budgetAmount != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Orçamento:",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "R$ ${String.format(Locale("pt", "BR"), "%.2f", budgetAmount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val percentage = (totalSpent / budgetAmount * 100).toInt()
                        Text(
                            text = "$percentage% usado",
                            style = MaterialTheme.typography.bodySmall,
                            color = when {
                                percentage > 100 -> MaterialTheme.colorScheme.error
                                percentage > 80 -> Color(0xFFFF6F00)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
            }

            if (budgetAmount != null) {
                Spacer(modifier = Modifier.height(8.dp))
                @Suppress("DEPRECATION")
                LinearProgressIndicator(
                    progress = (totalSpent / budgetAmount).coerceIn(0.0, 1.0).toFloat(),
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = when {
                        totalSpent > budgetAmount -> MaterialTheme.colorScheme.error
                        totalSpent > budgetAmount * 0.8 -> Color(0xFFFF6F00)
                        else -> MaterialTheme.colorScheme.primary
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
fun BudgetExceededBanner(exceededAmount: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    "Orçamento Excedido!",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    "Você está gastando R$ ${String.format(Locale("pt", "BR"), "%.2f", exceededAmount)} a mais",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductList(
    modifier: Modifier = Modifier,
    products: List<Product>,
    onRemove: (Product) -> Unit,
    onEdit: (Product) -> Unit,
    onUpdateQuantity: (Product, Int) -> Unit
) {
    if (products.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Sua lista está vazia!", color = Color.Gray)
            Text("Adicione produtos usando o botão +", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(products, key = { it.id }) { product ->
                val dismissState = rememberDismissState(
                    confirmValueChange = {
                        if (it == DismissValue.DismissedToStart) {
                            onRemove(product)
                            false
                        } else false
                    }
                )

                SwipeToDismiss(
                    state = dismissState,
                    background = {
                        val color by animateColorAsState(
                            when (dismissState.targetValue) {
                                DismissValue.DismissedToStart -> MaterialTheme.colorScheme.error
                                else -> Color.Transparent
                            },
                            label = "swipe_color"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color, RoundedCornerShape(12.dp))
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Icon(Icons.Default.Delete, "Excluir", tint = Color.White)
                        }
                    },
                    dismissContent = {
                        ProductItemCard(
                            product = product,
                            onEdit = { onEdit(product) },
                            onUpdateQuantity = { newQty -> onUpdateQuantity(product, newQty) }
                        )
                    },
                    directions = setOf(DismissDirection.EndToStart)
                )
            }
        }
    }
}

@Composable
fun ProductItemCard(
    product: Product,
    onEdit: () -> Unit,
    onUpdateQuantity: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "R$ ${String.format(Locale("pt", "BR"), "%.2f", product.price)} /un",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (product.isEdited) {
                    Text(
                        text = "Editado",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        if (product.quantity > 1) {
                            onUpdateQuantity(product.quantity - 1)
                        }
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Remove,
                        contentDescription = "Diminuir",
                        modifier = Modifier.size(18.dp),
                        tint = if (product.quantity > 1) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }

                Text(
                    text = "${product.quantity}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                IconButton(
                    onClick = { onUpdateQuantity(product.quantity + 1) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Aumentar",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "R$ ${String.format(Locale("pt", "BR"), "%.2f", product.totalPrice)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        "Editar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int) -> Unit
) {
    var productName by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("1") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Produto") },
        text = {
            Column {
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it; showError = false },
                    label = { Text("Nome") },
                    isError = showError && productName.isBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d*,?\\d{0,2}$"))) {
                                priceText = it
                                showError = false
                            }
                        },
                        label = { Text("Preço") },
                        placeholder = { Text("10,50") },
                        isError = showError && priceText.isEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d+$"))) {
                                quantityText = it
                            }
                        },
                        label = { Text("Qtd") },
                        modifier = Modifier.width(80.dp)
                    )
                }
                Text(
                    "Use vírgula para centavos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val price = priceText.replace(",", ".").toDoubleOrNull()
                val quantity = quantityText.toIntOrNull() ?: 1
                if (productName.isNotBlank() && price != null && price > 0) {
                    onConfirm(productName, price, quantity)
                } else {
                    showError = true
                }
            }) {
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
fun EditProductDialog(
    product: Product,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int) -> Unit
) {
    var productName by remember { mutableStateOf(product.name) }
    var priceText by remember { mutableStateOf(String.format(Locale("pt", "BR"), "%.2f", product.price)) }
    var quantityText by remember { mutableStateOf(product.quantity.toString()) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Produto") },
        text = {
            Column {
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it; showError = false },
                    label = { Text("Nome") },
                    isError = showError && productName.isBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d*,?\\d{0,2}$"))) {
                                priceText = it
                                showError = false
                            }
                        },
                        label = { Text("Preço") },
                        placeholder = { Text("10,50") },
                        isError = showError && priceText.isEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d+$"))) {
                                quantityText = it
                            }
                        },
                        label = { Text("Qtd") },
                        modifier = Modifier.width(80.dp)
                    )
                }
                Text(
                    "Use vírgula para centavos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val price = priceText.replace(",", ".").toDoubleOrNull()
                val quantity = quantityText.toIntOrNull() ?: 1
                if (productName.isNotBlank() && price != null && price > 0) {
                    onConfirm(productName, price, quantity)
                } else {
                    showError = true
                }
            }) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}