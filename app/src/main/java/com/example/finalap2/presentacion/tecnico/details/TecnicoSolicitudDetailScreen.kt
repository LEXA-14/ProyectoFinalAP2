package com.example.finalap2.presentacion.tecnico.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoSolicitudDetailScreen(
    viewModel: TecnicoSolicitudDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToChat: (Int) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showOfferModal by remember { mutableStateOf(false) }
    var budgetInput by remember { mutableStateOf("") }

    LaunchedEffect(state.navigateBack) {
        if (state.navigateBack) {
            onNavigateBack()
            viewModel.onEvent(TecnicoSolicitudDetailUiEvent.ClearNavigation)
        }
    }

    LaunchedEffect(state.navigateToChatId) {
        state.navigateToChatId?.let { id ->
            onNavigateToChat(id)
            viewModel.onEvent(TecnicoSolicitudDetailUiEvent.ClearNavigation)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de la Solicitud") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onEvent(TecnicoSolicitudDetailUiEvent.BackToJobs) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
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
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage ?: "Error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                state.solicitud?.let { solicitud ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = solicitud.categoria.label,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${solicitud.ciudad} (${solicitud.codigoPostal})",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            solicitud.franjaHoraria?.let { franja ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Disponibilidad: ${franja.label}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Divider()

                            Text(
                                text = "Descripción del Cliente",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = solicitud.descripcion,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.onEvent(TecnicoSolicitudDetailUiEvent.BackToJobs) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Volver")
                            }

                            Button(
                                onClick = {
                                    budgetInput = ""
                                    showOfferModal = true
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Hacer Oferta")
                            }
                        }
                    }

                    if (showOfferModal) {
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
                                        viewModel.onEvent(TecnicoSolicitudDetailUiEvent.MakeOffer(solicitud.solicitudId))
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
        }
    }
}