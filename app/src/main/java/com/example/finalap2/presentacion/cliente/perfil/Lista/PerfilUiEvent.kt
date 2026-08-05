package com.example.finalap2.presentacion.cliente.perfil.Lista

sealed class PerfilUiEvent {
    data object Load : PerfilUiEvent()
    data object SignOut : PerfilUiEvent()
    data object EditarPerfil : PerfilUiEvent()
    data object EditarPerfilHandled : PerfilUiEvent()
    data class ShowMessage(val message: String) : PerfilUiEvent()
    data object ClearMessage : PerfilUiEvent()
}