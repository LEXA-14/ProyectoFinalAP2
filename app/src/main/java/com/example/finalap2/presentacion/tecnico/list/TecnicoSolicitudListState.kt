package com.example.finalap2.presentacion.tecnico.list

import com.example.finalap2.domain.model.Solicitud

data class TecnicoSolicitudListState(
    val isLoading: Boolean = false,
    val solicitudes: List<Solicitud> = emptyList(),
    val errorMessage: String? = null,
    val navigateToChatId: Int? = null,
    val navigateToDetailId: Int? = null,
    val message: String? = null
)