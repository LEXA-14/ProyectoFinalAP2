package com.example.finalap2.presentacion.cliente.solicitud.Lista


import com.example.finalap2.domain.model.Solicitud

data class ListaSolicitudesUiState(
    val isLoading: Boolean = false,
    val solicitudes: List<Solicitud> = emptyList(),
    val message: String? = null,
    val navigateToCreate: Boolean = false
)
