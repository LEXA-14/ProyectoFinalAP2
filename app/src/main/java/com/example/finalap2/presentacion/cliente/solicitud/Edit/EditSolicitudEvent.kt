package com.example.finalap2.presentacion.cliente.solicitud.Edit


import com.example.finalap2.domain.model.Categoria
import com.example.finalap2.domain.model.FranjaHoraria

sealed interface EditSolicitudUiEvent {
    data class Load(val id: Int?) : EditSolicitudUiEvent

    data object ToggleCategoriaPicker : EditSolicitudUiEvent
    data class SelectCategoria(val categoria: Categoria) : EditSolicitudUiEvent
    data class AddFotos(val uris: List<String>) : EditSolicitudUiEvent
    data class RemoveFoto(val uri: String) : EditSolicitudUiEvent
    data class DescripcionChanged(val value: String) : EditSolicitudUiEvent

    data object NextStep : EditSolicitudUiEvent
    data object PreviousStep : EditSolicitudUiEvent

    data class FechaChanged(val value: String) : EditSolicitudUiEvent
    data class FranjaHorariaChanged(val value: FranjaHoraria) : EditSolicitudUiEvent
    data class DireccionChanged(val value: String) : EditSolicitudUiEvent
    data class CiudadChanged(val value: String) : EditSolicitudUiEvent
    data class CodigoPostalChanged(val value: String) : EditSolicitudUiEvent
    data class UnidadChanged(val value: String) : EditSolicitudUiEvent

    data object Publicar : EditSolicitudUiEvent
    data object Delete : EditSolicitudUiEvent

    data object ConfirmarNotificarTecnico : EditSolicitudUiEvent
    data object CancelarCambioSensible : EditSolicitudUiEvent
}