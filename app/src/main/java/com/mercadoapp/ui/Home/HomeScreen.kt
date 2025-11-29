package com.mercadoapp.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.mercadoapp.domain.model.ShoppingMode
import com.mercadoapp.domain.model.ShoppingSession
import com.mercadoapp.domain.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    var showModeDialog by remember { mutableStateOf(false) }
    var showManualAddDialog by remember { mutableStateOf(false) }
    var showFinalizeDialog by remember { mutableStateOf(false) }
    var showActiveListsDialog by remember { mutableStateOf(false) }
    val hasActiveSession by viewModel.hasActiveSession.collectAsStateWithLifecycle()
    val activeSessionsCount by viewModel.activeSessionsCount.collectAsStateWithLifecycle()

    // Animação de pulsação para o botão principal
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "MercadoApp",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header com logo e saudação
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(60.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Logo",
                            modifier = Modifier.size(70.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Bem-vindo!",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Economize nas suas compras",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Botões principais
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Botão: Continuar lista atual (se existir)
                    AnimatedVisibility(
                        visible = hasActiveSession,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GradientButton(
                                text = "Continuar Lista Atual",
                                icon = Icons.Default.PlayArrow,
                                gradientColors = listOf(
                                    MaterialTheme.colorScheme.tertiary,
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f)
                                ),
                                onClick = { navController.navigate("shopping") }
                            )

                            // Se houver mais de uma lista, mostrar opção de ver todas
                            if (activeSessionsCount > 1) {
                                GradientButton(
                                    text = "Ver todas as listas ativas ($activeSessionsCount)",
                                    icon = Icons.Default.List,
                                    gradientColors = listOf(
                                        MaterialTheme.colorScheme.secondary,
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                                    ),
                                    onClick = { showActiveListsDialog = true }
                                )
                            }
                        }
                    }

                    // Botão principal: Iniciar com câmera (animado)
                    GradientButton(
                        text = if (hasActiveSession) "Nova Lista com Câmera" else "Iniciar Nova Lista",
                        icon = Icons.Default.CameraAlt,
                        gradientColors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                        ),
                        onClick = {
                            if (hasActiveSession) {
                                showFinalizeDialog = true
                            } else {
                                showModeDialog = true
                            }
                        },
                        modifier = Modifier.scale(if (!hasActiveSession) scale else 1f),
                        hasShadow = true
                    )

                    // Botão: Adicionar manualmente
                    OutlinedGradientButton(
                        text = "Adicionar Manualmente",
                        icon = Icons.Default.Edit,
                        onClick = { showManualAddDialog = true }
                    )

                    // Botão: Ver histórico
                    OutlinedGradientButton(
                        text = "Ver Histórico",
                        icon = Icons.Default.History,
                        onClick = { navController.navigate("history") },
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Footer com dica
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Dica: Use a câmera para escanear preços rapidamente!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Diálogo: Listas ativas
    if (showActiveListsDialog) {
        ActiveListsDialog(
            viewModel = viewModel,
            onDismiss = { showActiveListsDialog = false },
            onSelectSession = { sessionId ->
                showActiveListsDialog = false
                navController.navigate("shopping/$sessionId")
            }
        )
    }

    // Diálogo: Finalizar lista anterior
    if (showFinalizeDialog) {
        AlertDialog(
            onDismissRequest = { showFinalizeDialog = false },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Lista Ativa em Andamento") },
            text = {
                Text(
                    "Você já tem uma lista de compras em andamento. " +
                            "O que deseja fazer?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinalizeDialog = false
                        showModeDialog = true
                    }
                ) {
                    Text("Criar Nova Lista")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.finalizePreviousSession()
                        showFinalizeDialog = false
                        showModeDialog = true
                    }
                ) {
                    Text("Finalizar Anterior")
                }
            }
        )
    }

    if (showModeDialog) {
        SessionModeDialog(
            onDismiss = { showModeDialog = false },
            onModeSelected = { mode, budget ->
                viewModel.createSession(mode, budget) { sessionId ->
                    showModeDialog = false
                    navController.navigate("camera")
                }
            }
        )
    }

    if (showManualAddDialog) {
        ManualAddDialogWithBudget(
            onDismiss = { showManualAddDialog = false },
            onConfirm = { name, price, quantity, mode, budget ->
                viewModel.addProductManually(name, price, quantity, mode, budget) {
                    showManualAddDialog = false
                    navController.navigate("shopping")
                }
            }
        )
    }
}

// Botão com gradiente (sem bug de sombra)
@Composable
fun GradientButton(
    text: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasShadow: Boolean = false
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .then(
                if (hasShadow) Modifier.shadow(4.dp, shape) else Modifier
            )
            .clip(shape)
            .background(Brush.horizontalGradient(gradientColors))
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxSize(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White
            ),
            shape = shape,
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

// Botão outlined
@Composable
fun OutlinedGradientButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.primary
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

// Diálogo de listas ativas com opção de editar nome
@Composable
fun ActiveListsDialog(
    viewModel: HomeViewModel,
    onDismiss: () -> Unit,
    onSelectSession: (Long) -> Unit
) {
    val activeSessions by viewModel.activeSessions.collectAsStateWithLifecycle()
    val dateFormat = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    var sessionToRename by remember { mutableStateOf<ShoppingSession?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Listas Ativas", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 400.dp)
            ) {
                if (activeSessions.isEmpty()) {
                    Text("Nenhuma lista ativa")
                } else {
                    activeSessions.forEach { session ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onSelectSession(session.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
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
                                        text = session.name ?: "Lista #${session.id}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = dateFormat.format(Date(session.startedAt)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (session.mode == ShoppingMode.BUDGET)
                                            "Orçamento: R$ ${String.format("%.2f", session.budgetAmount ?: 0.0)}"
                                        else "Modo Livre",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { sessionToRename = session },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Renomear",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = "Abrir",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )

    // Diálogo para renomear lista
    sessionToRename?.let { session ->
        RenameListDialog(
            currentName = session.name ?: "Lista #${session.id}",
            onDismiss = { sessionToRename = null },
            onConfirm = { newName ->
                viewModel.renameSession(session.id, newName)
                sessionToRename = null
            }
        )
    }
}

@Composable
fun RenameListDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renomear Lista") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome da Lista") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name)
                    }
                },
                enabled = name.isNotBlank()
            ) {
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

@Composable
fun SessionModeDialog(
    onDismiss: () -> Unit,
    onModeSelected: (ShoppingMode, Double?) -> Unit
) {
    var selectedMode by remember { mutableStateOf(ShoppingMode.ACCUMULATE) }
    var budgetText by remember { mutableStateOf("") }
    var showBudgetError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Escolha o Modo de Compra", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Como você quer fazer suas compras?")

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedMode == ShoppingMode.ACCUMULATE,
                        onClick = { selectedMode = ShoppingMode.ACCUMULATE }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Modo Livre", fontWeight = FontWeight.Bold)
                        Text(
                            "Adicione produtos sem limite",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedMode == ShoppingMode.BUDGET,
                        onClick = { selectedMode = ShoppingMode.BUDGET }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Com Orçamento", fontWeight = FontWeight.Bold)
                        Text(
                            "Defina um limite de gastos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (selectedMode == ShoppingMode.BUDGET) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d*,?\\d{0,2}$"))) {
                                budgetText = it
                                showBudgetError = false
                            }
                        },
                        label = { Text("Orçamento (R$)") },
                        placeholder = { Text("Ex: 200,00") },
                        isError = showBudgetError,
                        supportingText = if (showBudgetError) {
                            { Text("Digite um valor válido") }
                        } else {
                            { Text("Use vírgula para centavos") }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedMode == ShoppingMode.BUDGET) {
                        val budget = budgetText.replace(",", ".").toDoubleOrNull()
                        if (budget != null && budget > 0) {
                            onModeSelected(selectedMode, budget)
                        } else {
                            showBudgetError = true
                        }
                    } else {
                        onModeSelected(selectedMode, null)
                    }
                }
            ) {
                Text("Iniciar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

// Diálogo de adicionar manualmente COM orçamento e quantidade
@Composable
fun ManualAddDialogWithBudget(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int, ShoppingMode, Double?) -> Unit
) {
    var productName by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("1") }
    var showError by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf(ShoppingMode.ACCUMULATE) }
    var budgetText by remember { mutableStateOf("") }
    var showBudgetError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Produto", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = productName,
                    onValueChange = {
                        productName = it
                        showError = false
                    },
                    label = { Text("Nome do Produto") },
                    placeholder = { Text("Ex: Arroz") },
                    isError = showError && productName.isBlank(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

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
                        label = { Text("Preço (R$)") },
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
                        placeholder = { Text("1") },
                        modifier = Modifier.width(80.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Modo de compra:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedMode == ShoppingMode.ACCUMULATE,
                        onClick = { selectedMode = ShoppingMode.ACCUMULATE }
                    )
                    Text("Livre", modifier = Modifier.padding(end = 16.dp))

                    RadioButton(
                        selected = selectedMode == ShoppingMode.BUDGET,
                        onClick = { selectedMode = ShoppingMode.BUDGET }
                    )
                    Text("Com Orçamento")
                }

                if (selectedMode == ShoppingMode.BUDGET) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d*,?\\d{0,2}$"))) {
                                budgetText = it
                                showBudgetError = false
                            }
                        },
                        label = { Text("Orçamento (R$)") },
                        placeholder = { Text("200,00") },
                        isError = showBudgetError,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.replace(",", ".").toDoubleOrNull()
                    val quantity = quantityText.toIntOrNull() ?: 1
                    val budget = budgetText.replace(",", ".").toDoubleOrNull()

                    if (productName.isNotBlank() && price != null && price > 0) {
                        if (selectedMode == ShoppingMode.BUDGET && (budget == null || budget <= 0)) {
                            showBudgetError = true
                        } else {
                            onConfirm(productName, price, quantity, selectedMode, budget)
                        }
                    } else {
                        showError = true
                    }
                }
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

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ShoppingRepository
) : ViewModel() {

    private val _hasActiveSession = MutableStateFlow(false)
    val hasActiveSession: StateFlow<Boolean> = _hasActiveSession.asStateFlow()

    private val _activeSessionsCount = MutableStateFlow(0)
    val activeSessionsCount: StateFlow<Int> = _activeSessionsCount.asStateFlow()

    private val _activeSessions = MutableStateFlow<List<ShoppingSession>>(emptyList())
    val activeSessions: StateFlow<List<ShoppingSession>> = _activeSessions.asStateFlow()

    init {
        loadActiveSessions()
    }

    private fun loadActiveSessions() {
        viewModelScope.launch {
            val sessions = repository.getAllActiveSessions()
            _activeSessions.value = sessions
            _activeSessionsCount.value = sessions.size
            _hasActiveSession.value = sessions.isNotEmpty()
        }
    }

    fun finalizePreviousSession() {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            session?.let {
                repository.completeSession(it.id)
            }
            loadActiveSessions()
        }
    }

    fun createSession(mode: ShoppingMode, budgetAmount: Double?, onSuccess: (Long) -> Unit) {
        viewModelScope.launch {
            val session = ShoppingSession(
                mode = mode,
                budgetAmount = budgetAmount
            )
            val sessionId = repository.createSession(session)
            loadActiveSessions()
            onSuccess(sessionId)
        }
    }

    fun addProductManually(
        name: String,
        price: Double,
        quantity: Int,
        mode: ShoppingMode,
        budgetAmount: Double?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            var currentSession = repository.getCurrentSession()

            if (currentSession == null) {
                repository.createSession(
                    ShoppingSession(
                        mode = mode,
                        budgetAmount = budgetAmount
                    )
                )
                currentSession = repository.getCurrentSession()
            }

            currentSession?.let { session ->
                val product = com.mercadoapp.domain.model.Product(
                    name = name,
                    price = price,
                    quantity = quantity
                )
                repository.addProduct(product, session.id)
                loadActiveSessions()
                onSuccess()
            }
        }
    }

    fun renameSession(sessionId: Long, newName: String) {
        viewModelScope.launch {
            repository.renameSession(sessionId, newName)
            loadActiveSessions()
        }
    }
}