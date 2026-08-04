package com.example.finalap2.presentacion.cliente.Home

sealed class HomeUiEvent {
    data object Load : HomeUiEvent()
    data object CreateNew : HomeUiEvent()
    data object VerTodas : HomeUiEvent()
    data class VerDetalle(val id: Int) : HomeUiEvent()
    data class ShowMessage(val message: String) : HomeUiEvent()
    data object ClearMessage : HomeUiEvent()
}