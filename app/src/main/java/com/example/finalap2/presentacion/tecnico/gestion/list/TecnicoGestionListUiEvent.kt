package com.example.finalap2.presentacion.tecnico.gestion.list

sealed interface TecnicoGestionListUiEvent {
    object Load : TecnicoGestionListUiEvent
    object Refresh : TecnicoGestionListUiEvent
    data class OnTabSelected(val tabIndex: Int) : TecnicoGestionListUiEvent
    data class ViewDetail(val solicitudId: Int) : TecnicoGestionListUiEvent
    data class OpenChat(val solicitudId: Int) : TecnicoGestionListUiEvent
    data class RejectRequest(val solicitudId: Int) : TecnicoGestionListUiEvent
    object ClearNavigation : TecnicoGestionListUiEvent
    object ClearMessage : TecnicoGestionListUiEvent
}