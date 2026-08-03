package com.example.finalap2.presentacion.tecnico.details

import com.example.finalap2.domain.model.Solicitud

data class TecnicoSolicitudDetailState(
    val isLoading: Boolean = false,
    val solicitud: Solicitud? = null,
    val errorMessage: String? = null,
    val navigateBack: Boolean = false,
    val navigateToChatId: Int? = null
)
