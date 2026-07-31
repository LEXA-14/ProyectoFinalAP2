package com.example.finalap2.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.finalap2.presentacion.Auth.AuthScreen
import com.example.finalap2.presentacion.cliente.perfil.PerfilScreen

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Screen.Auth)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },

        entryProvider = entryProvider {
            entry<Screen.Auth> {
                AuthScreen(
                    onLoginExitoso = {
                        backStack.removeLastOrNull()
                        backStack.add(Screen.BandejaSolicitudes)
                    }
                )
            }

            entry<Screen.Perfil> {
                PerfilScreen(onBack = { backStack.removeLastOrNull() })
            }
        })
}