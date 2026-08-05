package com.example.finalap2.presentacion.tecnico.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finalap2.domain.model.Solicitud
import com.example.finalap2.ui.theme.BackgroundDark
import com.example.finalap2.ui.theme.TextMuted

@Composable
fun TecnicoSolicitudListScreen(
    viewModel: TecnicoSolicitudListViewModel = hiltViewModel(),
    onNavigateToChat: (Int) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToGestion: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToPerfil: () -> Unit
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
        onEvent = viewModel::onEvent,
        onNavigateToTrabajos = {},
        onNavigateToGestion = onNavigateToGestion,
        onNavigateToChats = onNavigateToChats,
        onNavigateToPerfil = onNavigateToPerfil
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoSolicitudBody(
    state: TecnicoSolicitudListState,
    onEvent: (TecnicoSolicitudListUiEvent) -> Unit,
    onNavigateToTrabajos: () -> Unit,
    onNavigateToGestion: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToPerfil: () -> Unit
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
        containerColor = BackgroundDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Trabajos disponibles", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            text = "${state.solicitudes.size} abiertos cerca de ti",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            TecnicoBottomBar(
                onNavigateToTrabajos = onNavigateToTrabajos,
                onNavigateToGestion = onNavigateToGestion,
                onNavigateToChats = onNavigateToChats,
                onNavigateToPerfil = onNavigateToPerfil
            )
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
private fun TecnicoBottomBar(
    onNavigateToTrabajos: () -> Unit,
    onNavigateToGestion: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
    NavigationBar(
        containerColor = BackgroundDark,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = true,
            onClick = onNavigateToTrabajos,
            icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Trabajos") },
            label = { Text("Trabajos") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToGestion,
            icon = { Icon(Icons.Default.HourglassEmpty, contentDescription = "Gestión") },
            label = { Text("Gestión") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToChats,
            icon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Chats") },
            label = { Text("Chats") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToPerfil,
            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
            label = { Text("Perfil") }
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