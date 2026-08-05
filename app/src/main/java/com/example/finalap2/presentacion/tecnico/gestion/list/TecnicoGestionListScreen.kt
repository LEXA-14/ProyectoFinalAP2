package com.example.finalap2.presentacion.tecnico.gestion.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finalap2.domain.model.Solicitud
@Composable
fun TecnicoGestionListScreen (
    viewModel: TecnicoGestionListViewModel = hiltViewModel(),
    onNavigateToChat: (Int) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToTrabajos: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.navigateToChatId) {
        state.navigateToChatId?.let { id ->
            onNavigateToChat(id)
            viewModel.onEvent(TecnicoGestionListUiEvent.ClearNavigation)
        }
    }

    LaunchedEffect(state.navigateToDetailId) {
        state.navigateToDetailId?.let { id ->
            onNavigateToDetail(id)
            viewModel.onEvent(TecnicoGestionListUiEvent.ClearNavigation)
        }
    }

    TecnicoGestionBody(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateToTrabajos = onNavigateToTrabajos,
        onNavigateToGestion = {  },
        onNavigateToChats = onNavigateToChats,
        onNavigateToPerfil = onNavigateToPerfil
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoGestionBody(
    state: TecnicoGestionListState,
    onEvent: (TecnicoGestionListUiEvent) -> Unit,
    onNavigateToTrabajos: () -> Unit,
    onNavigateToGestion: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val tabs = listOf("Pendientes", "En Negociación", "Activos")

    LaunchedEffect(state.message) {
        state.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            onEvent(TecnicoGestionListUiEvent.ClearMessage)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text("Gestión de Solicitudes", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Administra tus trabajos y negociaciones",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
                ScrollableTabRow(
                    selectedTabIndex = state.selectedTab,
                    edgePadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = state.selectedTab == index,
                            onClick = { onEvent(TecnicoGestionListUiEvent.OnTabSelected(index)) },
                            text = { Text(title) }
                        )
                    }
                }
            }
        },
        bottomBar = {
            TecnicoGestionBottomBar(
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
                val currentList = when (state.selectedTab) {
                    0 -> state.solicitudesPendientes
                    1 -> state.solicitudesEnNegociacion
                    else -> state.solicitudesActivas
                }

                if (currentList.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No hay solicitudes en ${tabs[state.selectedTab]}",
                            modifier = Modifier.testTag("empty_message"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = currentList,
                            key = { it.solicitudId }
                        ) { solicitud ->
                            SolicitudGestionItem(
                                solicitud = solicitud,
                                onViewDetails = {
                                    onEvent(TecnicoGestionListUiEvent.ViewDetail(solicitud.solicitudId))
                                },
                                onOpenChat = {
                                    onEvent(TecnicoGestionListUiEvent.OpenChat(solicitud.solicitudId))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TecnicoGestionBottomBar(
    onNavigateToTrabajos: () -> Unit,
    onNavigateToGestion: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToTrabajos,
            icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Trabajos") },
            label = { Text("Trabajos") }
        )
        NavigationBarItem(
            selected = true,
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
fun SolicitudGestionItem(
    solicitud: Solicitud,
    onViewDetails: () -> Unit,
    onOpenChat: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("solicitud_gestion_item_${solicitud.solicitudId}")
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
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ir al chat")
                }
            }
        }
    }
}