package com.example.finalap2.presentacion.cliente.Home

import com.example.finalap2.data.local.Entity.Usuario
import com.example.finalap2.domain.model.Solicitud


data class HomeUiState(
    val isLoading: Boolean = false,
    val usuario: Usuario? = null,
    val solicitudesRecientes: List<Solicitud> = emptyList(),
    val totalActivas: Int = 0,
    val totalCompletadas: Int = 0,
    val message: String? = null,
    val navigateToCreate: Boolean = false,
    val navigateToLista: Boolean = false,
    val navigateToDetalleId: Int? = null
)