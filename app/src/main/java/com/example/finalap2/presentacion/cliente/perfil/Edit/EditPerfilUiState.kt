package com.example.finalap2.presentacion.cliente.perfil.Edit



data class EditarPerfilUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val nombre: String = "",
    val telefono: String = "",
    val nombreError: String? = null,
    val telefonoError: String? = null,
    val message: String? = null,
    val guardadoExitoso: Boolean = false
)