package com.example.finalap2.navegacion

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Auth : Screen

    @Serializable
    data object Home: Screen

    @Serializable
    data object PerfilCliente : Screen
     @Serializable
     data object EditPerfilCliente: Screen

    @Serializable
    data object BandejaSolicitudes : Screen

    @Serializable
    data class DetalleSolicitud(val solicitudId: String) : Screen

    @Serializable
    data object NuevaSolicitud : Screen
    @Serializable
    data class Chat(val chatId: String) : Screen
    @Serializable
    data object DevMenu : Screen

    @Serializable
    data object TecnicoList : Screen

    @Serializable
    data object TecnicoGestion : Screen

    @Serializable
    data class TecnicoDetail(val id: Int) : Screen
}
