package com.example.finalap2.presentacion.cliente.perfil.Edit


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finalap2.ui.theme.BackgroundDark
import com.example.finalap2.ui.theme.CardDark
import com.example.finalap2.ui.theme.EmeraldPrimary
import com.example.finalap2.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPerfilScreen(
    viewModel: EditarPerfilViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.guardadoExitoso) {
        if (state.guardadoExitoso) {
            viewModel.onEvent(EditarPerfilUiEvent.GuardadoHandled)
            onBack()
        }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onEvent(EditarPerfilUiEvent.ClearMessage)
        }
    }

    Scaffold(
        containerColor = BackgroundDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Editar perfil", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundDark)
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Nombre",
                color = TextMuted,
                modifier = Modifier.padding(top = 20.dp, bottom = 6.dp)
            )
            OutlinedTextField(
                value = state.nombre,
                onValueChange = { viewModel.onEvent(EditarPerfilUiEvent.NombreChanged(it)) },
                isError = state.nombreError != null,
                supportingText = {
                    state.nombreError?.let { Text(it, color = Color(0xFFF87171)) }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = campoColores()
            )

            Text(
                text = "Teléfono",
                color = TextMuted,
                modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
            )
            OutlinedTextField(
                value = state.telefono,
                onValueChange = { viewModel.onEvent(EditarPerfilUiEvent.TelefonoChanged(it)) },
                isError = state.telefonoError != null,
                supportingText = {
                    state.telefonoError?.let { Text(it, color = Color(0xFFF87171)) }
                },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                colors = campoColores()
            )

            Box(modifier = Modifier.fillMaxWidth().weight(1f))

            Button(
                onClick = { viewModel.onEvent(EditarPerfilUiEvent.Guardar) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(bottom = 24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = Color.Black
                )
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp), color = Color.Black)
                } else {
                    Text("Guardar cambios", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun campoColores() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = CardDark,
    unfocusedContainerColor = CardDark,
    focusedBorderColor = EmeraldPrimary,
    unfocusedBorderColor = CardDark,
    cursorColor = EmeraldPrimary,
    focusedLabelColor = EmeraldPrimary,
    unfocusedLabelColor = TextMuted
)