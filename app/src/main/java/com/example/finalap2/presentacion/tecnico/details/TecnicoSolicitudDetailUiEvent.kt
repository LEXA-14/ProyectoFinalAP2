package com.example.finalap2.presentacion.tecnico.details

sealed interface TecnicoSolicitudDetailUiEvent {
    data class LoadSolicitud(val id: Int) : TecnicoSolicitudDetailUiEvent
    data object BackToJobs : TecnicoSolicitudDetailUiEvent
    data class MakeOffer(val solicitudId: Int) : TecnicoSolicitudDetailUiEvent
    data object ClearNavigation : TecnicoSolicitudDetailUiEvent
}