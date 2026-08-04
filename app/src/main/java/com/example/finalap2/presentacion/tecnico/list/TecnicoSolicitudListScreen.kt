package com.example.finalap2.presentacion.tecnico.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finalap2.domain.model.Solicitud

@Composable
fun TecnicoSolicitudListScreen(
    viewModel: TecnicoSolicitudListViewModel = hiltViewModel(),
    onNavigateToChat: (Int) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.navigateToChatId) {
        state.navigateToChatId?.let { id ->
            onNavigateToChat(id)
            viewModel.onEvent(TecnicoSolicitudListUiEvent.ClearNavigation)
        }
    }

    LaunchedEffect(state.navigateToDetailId) {
        state.navigateToDetailId?.let { id ->
            onNavigateToDetail(id)
            viewModel.onEvent(TecnicoSolicitudListUiEvent.ClearNavigation)
        }
    }

    TecnicoSolicitudBody(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoSolicitudBody(
    state: TecnicoSolicitudListState,
    onEvent: (TecnicoSolicitudListUiEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    var showOfferModal by remember { mutableStateOf(false) }
    var selectedSolicitudForOffer by remember { mutableStateOf<Solicitud?>(null) }
    var budgetInput by remember { mutableStateOf("") }

    LaunchedEffect(state.message) {
        state.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            onEvent(TecnicoSolicitudListUiEvent.ClearMessage)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Trabajos disponibles", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${state.solicitudes.size} abiertos cerca de ti",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            TecnicoBottomBar()
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("loading")
                )
            } else {
                if (state.solicitudes.isEmpty()) {
                    Text(
                        text = "No hay solicitudes disponibles",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("empty_message"),
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.solicitudes,
                            key = { it.solicitudId }
                        ) { solicitud ->
                            SolicitudTecnicoItem(
                                solicitud = solicitud,
                                onViewDetails = {
                                    onEvent(TecnicoSolicitudListUiEvent.ViewDetail(solicitud.solicitudId))
                                },
                                onMakeOffer = {
                                    selectedSolicitudForOffer = solicitud
                                    budgetInput = ""
                                    showOfferModal = true
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showOfferModal && selectedSolicitudForOffer != null) {
            val solicitud = selectedSolicitudForOffer!!
            AlertDialog(
                onDismissRequest = { showOfferModal = false },
                title = {
                    Column {
                        Text(text = "Hacer una oferta")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${solicitud.descripcion.take(30)}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "TU PRESUPUESTO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = budgetInput,
                            onValueChange = { budgetInput = it },
                            placeholder = { Text("$ 0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Se notificará al cliente y tu solicitud pasará a negociación.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onEvent(TecnicoSolicitudListUiEvent.MakeOffer(solicitud.solicitudId))
                            showOfferModal = false
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Enviar oferta")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showOfferModal = false },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun TecnicoBottomBar() {
    NavigationBar {
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Trabajos") },
            label = { Text("Trabajos") }
        )
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Chats") },
            label = { Text("Chats") }
        )
    }
}

@Composable
fun SolicitudTecnicoItem(
    solicitud: Solicitud,
    onViewDetails: () -> Unit,
    onMakeOffer: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("solicitud_item_${solicitud.solicitudId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${solicitud.ciudad} (${solicitud.codigoPostal})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = solicitud.categoria.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = solicitud.descripcion,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2
            )

            solicitud.franjaHoraria?.let { franja ->
                Text(
                    text = "Disponibilidad: ${franja.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ver detalles")
                }

                Button(
                    onClick = onMakeOffer,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hacer oferta")
                }
            }
        }
    }
}