package com.example.finalap2.presentacion.cliente.solicitud.Edit


import com.example.finalap2.domain.model.Categoria
import com.example.finalap2.domain.model.EstadoSolicitud
import com.example.finalap2.domain.model.FranjaHoraria
import com.example.finalap2.domain.model.PermisosEdicionSolicitudCliente

import com.example.finalap2.domain.model.permisosEdicion

data class EditSolicitudUiState(
    val solicitudId: Int? = null,
    val isNew: Boolean = true,
    val estado: EstadoSolicitud = EstadoSolicitud.BORRADOR,
    val step: Int = 1,
    val errorMessage: String? = null,

    val categoria: Categoria? = null,
    val showCategoriaPicker: Boolean = false,
    val fotos: List<String> = emptyList(),
    val descripcion: String = "",
    val descripcionError: String? = null,
    val categoriaError: String? = null,

    val fecha: String = "",
    val fechaError: String? = null,
    val franjaHoraria: FranjaHoraria = FranjaHoraria.MANANA,
    val direccion: String = "",
    val direccionError: String? = null,
    val ciudad: String = "",
    val ciudadError: String? = null,
    val codigoPostal: String = "",
    val codigoPostalError: String? = null,
    val unidad: String = "",

    val categoriaOriginal: Categoria? = null,
    val direccionOriginal: String = "",
    val fechaOriginal: String = "",
    val showConfirmacionCambioSensible: Boolean = false,
    val confirmacionCambioSensibleAceptada: Boolean = false,

    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val saved: Boolean = false,
    val deleted: Boolean = false
) {
    val permisos: PermisosEdicionSolicitudCliente get() = estado.permisosEdicion()

    val hayCambiosSensiblesPendientes: Boolean
        get() = categoria != categoriaOriginal || direccion != direccionOriginal || fecha != fechaOriginal
}