package com.example.finalap2.presentacion.cliente.solicitud.Lista
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finalap2.domain.model.EstadoSolicitud
import com.example.finalap2.domain.model.Solicitud

@Composable
fun ListaSolicitudScreen(
    viewModel: ListaSolicitudViewModel = hiltViewModel(),
    onAddSolicitud: () -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.navigateToCreate) {
        if (state.navigateToCreate) onAddSolicitud()
    }

    ListaSolicitudBody(state, viewModel::onEvent, onVerDetalle)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaSolicitudBody(
    state: ListaSolicitudesUiState,
    onEvent: (ListaSolicitudesUiEvent) -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(ListaSolicitudesUiEvent.ClearMessage)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis solicitudes") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onEvent(ListaSolicitudesUiEvent.CreateNew) }) {
                Icon(Icons.Default.Add, contentDescription = "Nueva solicitud")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                state.solicitudes.isEmpty() -> Text(
                    "No tienes solicitudes",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = state.solicitudes, key = { it.solicitudId }) { solicitud ->
                        SolicitudItem(
                            solicitud = solicitud,
                            onClick = { onVerDetalle(solicitud.solicitudId) },
                            onDelete = { onEvent(ListaSolicitudesUiEvent.Delete(solicitud.solicitudId)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SolicitudItem(solicitud: Solicitud, onClick: () -> Unit, onDelete: () -> Unit) {
    ElevatedCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(solicitud.categoria.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                EstadoBadge(solicitud.estado)
            }
            Spacer(Modifier.height(4.dp))
            Text(solicitud.descripcion, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
            if (solicitud.estado == EstadoSolicitud.BORRADOR) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDelete) { Text("Eliminar borrador") }
            }
        }
    }
}

@Composable
private fun EstadoBadge(estado: EstadoSolicitud) {
    val (texto, color) = when (estado) {
        EstadoSolicitud.BORRADOR -> "Borrador" to Color(0xFF94A3B8)
        EstadoSolicitud.PUBLICADA -> "Publicada" to Color(0xFFF59E0B)
        EstadoSolicitud.EN_PROCESO -> "En proceso" to Color(0xFF8B5CF6)
        EstadoSolicitud.COMPLETADA -> "Completada" to Color(0xFF10B981)
        EstadoSolicitud.CANCELADA -> "Cancelada" to Color(0xFFEF4444)
    }
    Box(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(texto, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}