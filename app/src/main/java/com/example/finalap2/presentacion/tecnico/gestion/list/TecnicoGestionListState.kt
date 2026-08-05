package com.example.finalap2.presentacion.tecnico.gestion.list

import com.example.finalap2.domain.model.Solicitud

data class TecnicoGestionListState(
    val isLoading: Boolean = false,
    val selectedTab: Int = 0,
    val solicitudesPendientes: List<Solicitud> = emptyList(),
    val solicitudesEnNegociacion: List<Solicitud> = emptyList(),
    val solicitudesActivas: List<Solicitud> = emptyList(),
    val errorMessage: String? = null,
    val navigateToChatId: Int? = null,
    val navigateToDetailId: Int? = null,
    val message: String? = null
)
