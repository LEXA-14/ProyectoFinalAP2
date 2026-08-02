package com.example.finalap2.presentacion.cliente.solicitud.Lista


sealed class ListaSolicitudesUiEvent {
    data object Load : ListaSolicitudesUiEvent()
    data object Refresh : ListaSolicitudesUiEvent()
    data class Delete(val id: Int) : ListaSolicitudesUiEvent()
    data class ShowMessage(val message: String) : ListaSolicitudesUiEvent()
    data object ClearMessage : ListaSolicitudesUiEvent()
    data object CreateNew : ListaSolicitudesUiEvent()
}