package com.example.finalap2.presentacion.tecnico.list

sealed interface TecnicoSolicitudListUiEvent {
    data object Load : TecnicoSolicitudListUiEvent
    data object Refresh : TecnicoSolicitudListUiEvent
    data class ViewDetail(val id: Int) : TecnicoSolicitudListUiEvent
    data class MakeOffer(val solicitudId: Int) : TecnicoSolicitudListUiEvent
    data class ShowMessage(val message: String) : TecnicoSolicitudListUiEvent
    data object ClearMessage : TecnicoSolicitudListUiEvent
    data object ClearNavigation : TecnicoSolicitudListUiEvent
}