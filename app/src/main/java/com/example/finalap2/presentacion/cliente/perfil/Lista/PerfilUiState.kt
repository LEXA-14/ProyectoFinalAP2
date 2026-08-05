package com.example.finalap2.presentacion.cliente.perfil.Lista

import com.example.finalap2.data.local.Entity.Usuario
import com.example.finalap2.domain.model.Solicitud

data class PerfilUiState(
    val isLoading: Boolean = false,
    val usuario: Usuario? = null,
    val historialCompletadas: List<Solicitud> = emptyList(),
    val totalCompletadas: Int = 0,
    val message: String? = null,
    val signedOut: Boolean = false,
    val navigateToEditar: Boolean = false
)