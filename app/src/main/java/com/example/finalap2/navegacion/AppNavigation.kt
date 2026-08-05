package com.example.finalap2.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.finalap2.DevMenuScreen
import com.example.finalap2.presentacion.Auth.AuthScreen
import com.example.finalap2.presentacion.cliente.Home.HomeScreen
import com.example.finalap2.presentacion.perfil.PerfilScreen
import com.example.finalap2.presentacion.cliente.solicitud.Edit.EditSolicitudScreen
import com.example.finalap2.presentacion.cliente.solicitud.Lista.ListaSolicitudScreen
import com.example.finalap2.presentacion.tecnico.details.TecnicoSolicitudDetailScreen
import com.example.finalap2.presentacion.tecnico.gestion.list.TecnicoGestionListScreen
import com.example.finalap2.presentacion.tecnico.list.TecnicoSolicitudListScreen

@Composable
fun AppNavigation(
    backStack: NavBackStack<NavKey>,
    modifier:Modifier= Modifier
) {
//    val startDestination: Screen = if (DevConfig.SKIP_LOGIN) Screen.DevMenu else Screen.Auth
//    val backStack = rememberNavBackStack(startDestination)
//   // val backStack = rememberNavBackStack(Screen.Auth)

    NavDisplay(
        modifier=modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider=entryProvider {
        entry<Screen.DevMenu> {
            DevMenuScreen(
                onIrALista = { backStack.add(Screen.BandejaSolicitudes) },
                onIrACrear = { backStack.add(Screen.NuevaSolicitud) },
                onIrAPerfil = { backStack.add(Screen.Perfil) },
                onIrAHome = { backStack.add(Screen.Home) },
                onIrATecnicoLista = { backStack.add(Screen.TecnicoList) },
                onIrATecnicoGestion = { backStack.add(Screen.TecnicoGestion) }
            )
        }

            entry<Screen.Home> {
                HomeScreen(
                    onIrACrear = { backStack.add(Screen.NuevaSolicitud) },
                    onIrALista = { backStack.add(Screen.BandejaSolicitudes) },
                    onVerDetalle = { id -> backStack.add(Screen.DetalleSolicitud(id.toString())) }
                )
            }

            entry<Screen.Auth>{
            AuthScreen(
                onLoginExitoso = {
                    backStack.removeLastOrNull()
                    backStack.add(Screen.BandejaSolicitudes)
                }
            )}


//EntryPoint de Auth
//        entryProvider = entryProvider {
//            entry<Screen.Auth> {
//                AuthScreen(
//                    onLoginExitoso = {
//                        backStack.removeLastOrNull()
//                        backStack.add(Screen.BandejaSolicitudes)
//                    }
//                )
//            }
            entry<Screen.BandejaSolicitudes> {
                ListaSolicitudScreen(
                    onAddSolicitud = { backStack.add(Screen.NuevaSolicitud) },
                    onVerDetalle = { id -> backStack.add(Screen.DetalleSolicitud(id.toString())) }
                )
            }
            entry<Screen.NuevaSolicitud> {
                EditSolicitudScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onPublicado = { backStack.removeLastOrNull() }
                )
            }


            entry<Screen.PerfilCliente> {
                PerfilScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<Screen.EditPerfilCliente> {
                EditPerfilScreen(onBack = { backStack.removeLastOrNull() })
            }

            entry<Screen.TecnicoList> {
                TecnicoSolicitudListScreen(
                    onNavigateToChat = { solicitudId ->
                        backStack.add(Screen.Chat(solicitudId.toString()))
                    },
                    onNavigateToDetail = { solicitudId ->
                        backStack.add(Screen.TecnicoDetail(solicitudId))
                    },
                    onNavigateToGestion = {
                        backStack.add(Screen.TecnicoGestion)
                    },
                    onNavigateToChats = {
                        // backStack.add(Screen.ChatList)
                    },
                    onNavigateToPerfil = {
                        backStack.add(Screen.Perfil)
                    }
                )
            }

            entry<Screen.TecnicoDetail> { destination ->
                val solicitudId = destination.id

                TecnicoSolicitudDetailScreen(
                    onNavigateBack = {
                        backStack.removeLastOrNull()
                    },
                    onNavigateToChat = { id ->
                        backStack.add(Screen.Chat(id.toString()))
                    }
                )
            }

            entry<Screen.TecnicoGestion> {
                TecnicoGestionListScreen(
                    onNavigateToChat = { solicitudId ->
                        backStack.add(Screen.Chat(solicitudId.toString()))
                    },
                    onNavigateToDetail = { solicitudId ->
                        backStack.add(Screen.TecnicoDetail(solicitudId))
                    },
                    onNavigateToTrabajos = {
                        backStack.add(Screen.TecnicoList)
                    },
                    onNavigateToChats = {
                        // backStack.add(Screen.ChatList)
                    },
                    onNavigateToPerfil = {
                        backStack.add(Screen.Perfil)
                    }
                )
            }
        }
    )
}