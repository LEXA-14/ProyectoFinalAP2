package com.example.finalap2.presentacion.cliente.perfil.Lista

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.finalap2.data.local.Entity.Usuario
import com.example.finalap2.domain.model.Solicitud
import com.example.finalap2.presentacion.cliente.solicitud.Lista.EstadoBadge
import com.example.finalap2.ui.theme.BackgroundDark
import com.example.finalap2.ui.theme.CardDark
import com.example.finalap2.ui.theme.EmeraldPrimary
import com.example.finalap2.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onEditarPerfil: () -> Unit = {},
    onSignedOut: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.navigateToEditar) {
        if (state.navigateToEditar) {
            onEditarPerfil()
            viewModel.onEvent(PerfilUiEvent.EditarPerfilHandled)
        }
    }

    LaunchedEffect(state.signedOut) {
        if (state.signedOut) onSignedOut()
    }

    PerfilBody(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun PerfilBody(
    state: PerfilUiState,
    onEvent: (PerfilUiEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(PerfilUiEvent.ClearMessage)
        }
    }

    Scaffold(
        containerColor = BackgroundDark,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading && state.usuario == null) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                PerfilHeaderCard(
                    usuario = state.usuario,
                    onEditarPerfil = { onEvent(PerfilUiEvent.EditarPerfil) }
                )
            }

            item {
                CuentaCard(onSignOut = { onEvent(PerfilUiEvent.SignOut) })
            }

            item {
                HistorialCard(
                    solicitudes = state.historialCompletadas,
                    total = state.totalCompletadas
                )
            }
        }
    }
}

@Composable
private fun PerfilHeaderCard(
    usuario: Usuario?,
    onEditarPerfil: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (usuario?.fotoPerfil != null) {
                AsyncImage(
                    model = usuario.fotoPerfil,
                    contentDescription = "Foto de perfil",
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(BackgroundDark)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = usuario?.nombre?.ifBlank { "Cliente" } ?: "Cliente",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Miembro desde ${formatearFecha(usuario?.fechaRegistro?.toDate())}",
                fontSize = 13.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onEditarPerfil,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = Color.Black
                )
            ) {
                Text("Editar perfil", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!usuario?.email.isNullOrBlank()) {
                InfoRow(icono = Icons.Default.Email, texto = usuario!!.email)
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (!usuario?.telefono.isNullOrBlank()) {
                InfoRow(icono = Icons.Default.Phone, texto = usuario!!.telefono)
            }
        }
    }
}

@Composable
private fun InfoRow(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = texto, fontSize = 13.sp, color = TextMuted)
    }
}

@Composable
private fun CuentaCard(onSignOut: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = "Cuenta",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )

            CuentaItem(icono = Icons.Default.Security, texto = "Seguridad y contraseña")
            CuentaItem(icono = Icons.Default.Notifications, texto = "Notificaciones")
            CuentaItem(icono = Icons.Default.Language, texto = "Idioma", valor = "Español")

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSignOut)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = Color(0xFFF87171)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Cerrar sesión",
                    color = Color(0xFFF87171),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun CuentaItem(
    icono: ImageVector,
    texto: String,
    valor: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = texto,
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        if (valor != null) {
            Text(text = valor, color = TextMuted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun HistorialCard(solicitudes: List<Solicitud>, total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historial de solicitudes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "$total completadas",
                    fontSize = 12.sp,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (solicitudes.isEmpty()) {
                Text(
                    text = "Aún no tienes solicitudes completadas",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            } else {
                val visibles = solicitudes.take(5)
                visibles.forEachIndexed { index, solicitud ->
                    HistorialItem(solicitud = solicitud)
                    if (index != visibles.lastIndex) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorialItem(solicitud: Solicitud) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = solicitud.descripcion,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${solicitud.categoria.label} · ${formatearFecha(Date(solicitud.fechaCreacion))}",
                color = TextMuted,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        EstadoBadge(estado = solicitud.estado)
    }
}

private fun formatearFecha(fecha: Date?): String {
    if (fecha == null) return "—"
    val formato = SimpleDateFormat("d MMM yyyy", Locale("es", "ES"))
    return formato.format(fecha)
}