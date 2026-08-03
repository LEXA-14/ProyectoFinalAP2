package com.example.finalap2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.rememberNavBackStack
import com.example.finalap2.navegacion.AppNavigation
import com.example.finalap2.navegacion.Screen
import com.example.finalap2.ui.theme.BackgroundDark
import com.example.finalap2.ui.theme.CardDark
import com.example.finalap2.ui.theme.EmeraldPrimary
import com.example.finalap2.ui.theme.FinalAP2Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinalAP2Theme {
                MainApp()

                }
            }
        }
    }
@Composable
fun MainApp() {
    val startDestination: Screen = if (DevConfig.SKIP_LOGIN) Screen.DevMenu else Screen.Auth
    val backStack = rememberNavBackStack(startDestination)

    // Detectar pantalla actual en Navigation 3
    val currentScreen = backStack.lastOrNull() as? Screen

    // Controlar cuándo mostrar el BottomBar
    val showBottomBar = when (currentScreen) {
        is Screen.BandejaSolicitudes,
        is Screen.Perfil -> true
        else -> false
    }

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigationBar(
                    currentScreen = currentScreen,
                    onNavigateTo = { screen ->
                        if (currentScreen != screen) {
                            backStack.add(screen)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavigation(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun AppBottomNavigationBar(
    currentScreen: Screen?,
    onNavigateTo: (Screen) -> Unit
) {
    NavigationBar(
        containerColor = BackgroundDark,
        contentColor = Color(0xFF8E9BAE),
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = currentScreen is Screen.BandejaSolicitudes,
            onClick = { onNavigateTo(Screen.BandejaSolicitudes) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
            label = { Text("Inicio") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = EmeraldPrimary,
                selectedTextColor = EmeraldPrimary,
                unselectedIconColor = Color(0xFF8E9BAE),
                unselectedTextColor = Color(0xFF8E9BAE),
                indicatorColor = CardDark
            )
        )
        NavigationBarItem(
            selected = currentScreen is Screen.BandejaSolicitudes,
            onClick = { onNavigateTo(Screen.BandejaSolicitudes) },
            icon = { Icon(Icons.Default.ListAlt, contentDescription = "Solicitudes") },
            label = { Text("Solicitudes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = EmeraldPrimary,
                selectedTextColor = EmeraldPrimary,
                unselectedIconColor = Color(0xFF8E9BAE),
                unselectedTextColor = Color(0xFF8E9BAE),
                indicatorColor = CardDark
            )
        )
        NavigationBarItem(
            selected = currentScreen is Screen.Perfil,
            onClick = { onNavigateTo(Screen.Perfil) },
            icon = { Icon(Icons.Default.PersonOutline, contentDescription = "Perfil") },
            label = { Text("Perfil") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = EmeraldPrimary,
                selectedTextColor = EmeraldPrimary,
                unselectedIconColor = Color(0xFF8E9BAE),
                unselectedTextColor = Color(0xFF8E9BAE),
                indicatorColor = CardDark
            )
        )
    }
}

