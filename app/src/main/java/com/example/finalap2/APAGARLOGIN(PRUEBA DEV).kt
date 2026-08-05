package com.example.finalap2

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finalap2.navegacion.Screen
import com.example.finalap2.ui.theme.EmeraldPrimary


// dev/DevConfig.kt

/**
 * ⚠️ SOLO PARA DESARROLLO. Poner en false antes de compilar release.
 * Idealmente esto se resuelve con build variants más adelante,
 * pero por ahora es la forma más rápida de saltar el login.
 */
object DevConfig {
    const val SKIP_LOGIN = true
}
// dev/DevMenuScreen.kt



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevMenuScreen(
    onIrALista: () -> Unit,
    onIrACrear: () -> Unit,
    onIrAPerfil: () -> Unit,
    onIrAHome:()-> Unit,
    onIrATecnicoLista: () -> Unit,
    onIrATecnicoGestion: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("🛠 Dev Menu") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onIrAHome,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary
                )
            ) {
                Text("Ir a Home (Bandeja)")
            }
            Text("Saltando el login (DevConfig.SKIP_LOGIN = true)", style = MaterialTheme.typography.bodySmall)
            Button(onClick = onIrALista, modifier = Modifier.fillMaxWidth()) { Text("Lista de solicitudes") }
            Button(onClick = onIrACrear, modifier = Modifier.fillMaxWidth()) { Text("Crear solicitud") }
            Button(onClick = onIrAPerfil, modifier = Modifier.fillMaxWidth()) { Text("Perfil") }

            Button(
                onClick = onIrATecnicoLista,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("🛠️ Ver Trabajos (Técnico)")
            }

            Button(
                onClick = onIrATecnicoGestion,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("📋 Ver Gestión (Técnico)")
            }
        }
    }
}