package com.example.finalap2.presentacion.cliente.Home


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.example.finalap2.ui.theme.BackgroundDark
import com.example.finalap2.ui.theme.CardDark
import com.example.finalap2.ui.theme.EmeraldPrimary
import com.example.finalap2.ui.theme.TextMuted
import com.example.finalap2.presentacion.cliente.solicitud.Lista.EstadoBadge

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onIrACrear: () -> Unit,
    onIrALista: () -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.navigateToCreate) {
        if (state.navigateToCreate) onIrACrear()
    }
    LaunchedEffect(state.navigateToLista) {
        if (state.navigateToLista) onIrALista()
    }
    LaunchedEffect(state.navigateToDetalleId) {
        state.navigateToDetalleId?.let { onVerDetalle(it) }
    }

    HomeBody(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun HomeBody(
    state: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(HomeUiEvent.ClearMessage)
        }
    }

    Scaffold(
        containerColor = BackgroundDark,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Saludo
            Text(
                text = "Hola, ${state.usuario?.nombre?.ifBlank { "Cliente" } ?: "Cliente"}",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "¿Qué necesitas resolver hoy?",
                fontSize = 14.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón principal - Nueva solicitud
            Button(
                onClick = { onEvent(HomeUiEvent.CreateNew) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = Color.Black
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nueva solicitud", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tarjetas de resumen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ResumenCard(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.PlaylistAddCheck,
                    titulo = "Activas",
                    valor = state.totalActivas.toString()
                )
                ResumenCard(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.CheckCircle,
                    titulo = "Completadas",
                    valor = state.totalCompletadas.toString()
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Encabezado de lista
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Solicitudes recientes",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Ver todas",
                    fontSize = 14.sp,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onEvent(HomeUiEvent.VerTodas) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = EmeraldPrimary
                        )
                    }
                    state.solicitudesRecientes.isEmpty() -> {
                        Text(
                            text = "Aún no tienes solicitudes activas",
                            modifier = Modifier.align(Alignment.Center),
                            color = TextMuted,
                            fontSize = 15.sp
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(
                                items = state.solicitudesRecientes,
                                key = { it.solicitudId }
                            ) { solicitud ->
                                SolicitudRecienteItem(
                                    solicitud = solicitud,
                                    onClick = { onEvent(HomeUiEvent.VerDetalle(solicitud.solicitudId)) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumenCard(
    modifier: Modifier = Modifier,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    valor: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = EmeraldPrimary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = valor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = titulo,
                fontSize = 13.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun SolicitudRecienteItem(
    solicitud: Solicitud,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardDark, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = solicitud.descripcion,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = solicitud.categoria.label,
                    fontSize = 13.sp,
                    color = TextMuted
                )
            }
            EstadoBadge(estado = solicitud.estado)
        }
    }
}

