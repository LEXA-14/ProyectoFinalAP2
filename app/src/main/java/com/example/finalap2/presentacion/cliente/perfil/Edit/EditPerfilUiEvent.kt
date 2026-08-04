package com.example.finalap2.presentacion.cliente.perfil.Edit


sealed class EditarPerfilUiEvent {
    data class NombreChanged(val value: String) : EditarPerfilUiEvent()
    data class TelefonoChanged(val value: String) : EditarPerfilUiEvent()
    data object Guardar : EditarPerfilUiEvent()
    data object GuardadoHandled : EditarPerfilUiEvent()
    data class ShowMessage(val message: String) : EditarPerfilUiEvent()
    data object ClearMessage : EditarPerfilUiEvent()
}