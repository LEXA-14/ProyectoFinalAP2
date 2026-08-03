package com.example.finalap2.presentacion.cliente.solicitud.Lista

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.finalap2.domain.model.EstadoSolicitud
import com.example.finalap2.domain.model.Solicitud

// Colores definidos
private val BgDark = Color(0xFF0D1B2A)
private val SurfaceDark = Color(0xFF15263A)
private val SurfaceDarkVariant = Color(0xFF1C3247)
private val CyanAccent = Color(0xFF26D9C4)
private val TextSecondary = Color(0xFF8FA3B3)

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

@Composable
fun ListaSolicitudBody(
    state: ListaSolicitudesUiState,
    onEvent: (ListaSolicitudesUiEvent) -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableStateOf(0) } // 0: Activas, 1: Finalizadas

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(ListaSolicitudesUiEvent.ClearMessage)
        }
    }

    Scaffold(
        containerColor = BgDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(ListaSolicitudesUiEvent.CreateNew) },
                containerColor = CyanAccent,
                contentColor = BgDark
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva solicitud")
            }
        },
        bottomBar = {
            BottomNavigationBar()
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Título
            Text(
                text = "Mis solicitudes",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Selector de Tabs (Activas / Finalizadas)
            TabSelector(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Contenido principal
            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = CyanAccent
                        )
                    }
                    state.solicitudes.isEmpty() -> {
                        Text(
                            text = "No tienes solicitudes",
                            modifier = Modifier.align(Alignment.Center),
                            color = TextSecondary,
                            fontSize = 16.sp
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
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
    }
}

@Composable
private fun TabSelector(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .padding(4.dp)
    ) {
        // Tab Activas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(if (selectedTab == 0) CyanAccent else Color.Transparent)
                .clickable { onTabSelected(0) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Activas",
                color = if (selectedTab == 0) BgDark else TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        // Tab Finalizadas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(if (selectedTab == 1) CyanAccent else Color.Transparent)
                .clickable { onTabSelected(1) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Finalizadas",
                color = if (selectedTab == 1) BgDark else TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun SolicitudItem(
    solicitud: Solicitud,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceDarkVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Imagen miniatura
                AsyncImage(
                    model = solicitud.fotos?: "https://via.placeholder.com/150",
                    contentDescription = null,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceDarkVariant),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Información central
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = solicitud.descripcion, // O título principal si tienes uno
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = solicitud.categoria.label,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hoy · 2:14 PM", // Reemplazar con fecha real si aplica
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }

                // Badge de Estado
                EstadoBadge(estado = solicitud.estado)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón secundario en tarjeta
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurfaceDarkVariant,
                    contentColor = CyanAccent
                )
            ) {
                Text(
                    text = if (solicitud.estado == EstadoSolicitud.BORRADOR) "Eliminar borrador" else "Abrir chat",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EstadoBadge(estado: EstadoSolicitud) {
    val (texto, colorFondo, colorTexto) = when (estado) {
        EstadoSolicitud.BORRADOR -> Triple("Pendiente", Color(0xFF38321A), Color(0xFFEAB308))
        EstadoSolicitud.PUBLICADA -> Triple("Publicada", Color(0xFF1E3A8A).copy(alpha = 0.5f), Color(0xFF60A5FA))
        EstadoSolicitud.EN_PROCESO -> Triple("En proceso", Color(0xFF1E293B), Color(0xFF60A5FA))
        EstadoSolicitud.COMPLETADA -> Triple("Completada", Color(0xFF064E3B), Color(0xFF34D399))
        EstadoSolicitud.CANCELADA -> Triple("Cancelada", Color(0xFF4C0519), Color(0xFFF87171))
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colorFondo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = texto,
            color = colorTexto,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BottomNavigationBar() {
    NavigationBar(
        containerColor = BgDark,
        contentColor = TextSecondary,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
            label = { Text("Inicio", color = TextSecondary) },
            colors = NavigationBarItemDefaults.colors(indicatorColor = SurfaceDark)
        )
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = { Icon(Icons.Default.ListAlt, contentDescription = "Solicitudes") },
            label = { Text("Solicitudes", color = CyanAccent) },
            colors = NavigationBarItemDefaults.colors(indicatorColor = SurfaceDark)
        )
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Chat") },
            label = { Text("Chat", color = TextSecondary) },
            colors = NavigationBarItemDefaults.colors(indicatorColor = SurfaceDark)
        )
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = { Icon(Icons.Default.PersonOutline, contentDescription = "Perfil") },
            label = { Text("Perfil", color = TextSecondary) },
            colors = NavigationBarItemDefaults.colors(indicatorColor = SurfaceDark)
        )
    }
}