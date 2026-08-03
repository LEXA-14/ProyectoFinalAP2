package com.example.finalap2.domain.model



data class PermisosEdicionSolicitudCliente(
    val puedeEditarCategoria: Boolean,
    val puedeEditarDescripcion: Boolean,
    val puedeEditarFotos: Boolean,
    val puedeEditarDireccion: Boolean,
    val puedeEditarFecha: Boolean,
    val camposSensiblesRequierenConfirmacion: Boolean, // categoria/direccion/fecha en EN_PROCESO
    val bloqueado: Boolean,                            // COMPLETADA / CANCELADA
    val mensaje: String? = null
) {
    val puedeEditarAlgo: Boolean
        get() = !bloqueado &&
                (puedeEditarCategoria || puedeEditarDescripcion || puedeEditarFotos ||
                        puedeEditarDireccion || puedeEditarFecha)
}

fun EstadoSolicitud.permisosEdicion(): PermisosEdicionSolicitudCliente = when (this) {

    EstadoSolicitud.BORRADOR -> PermisosEdicionSolicitudCliente(
        puedeEditarCategoria = true,
        puedeEditarDescripcion = true,
        puedeEditarFotos = true,
        puedeEditarDireccion = true,
        puedeEditarFecha = true,
        camposSensiblesRequierenConfirmacion = false,
        bloqueado = false
    )

    EstadoSolicitud.PUBLICADA -> PermisosEdicionSolicitudCliente(
        puedeEditarCategoria = true,
        puedeEditarDescripcion = true,
        puedeEditarFotos = true,
        puedeEditarDireccion = true,
        puedeEditarFecha = true,
        camposSensiblesRequierenConfirmacion = false,
        bloqueado = false,
        mensaje = "Tu solicitud ya es visible para técnicos. Si la editas, se notificará a quienes ya la vieron."
    )

    EstadoSolicitud.EN_PROCESO -> PermisosEdicionSolicitudCliente(
        puedeEditarCategoria = false,
        puedeEditarDescripcion = true,
        puedeEditarFotos = true,
        puedeEditarDireccion = false,
        puedeEditarFecha = false,
        camposSensiblesRequierenConfirmacion = true,
        bloqueado = false,
        mensaje = "Esta solicitud ya está en proceso con un técnico. Puedes editar la descripción y las fotos libremente. Cambiar categoría, dirección o fecha requiere confirmar con el técnico."
    )

    EstadoSolicitud.COMPLETADA -> PermisosEdicionSolicitudCliente(
        puedeEditarCategoria = false, puedeEditarDescripcion = false, puedeEditarFotos = false,
        puedeEditarDireccion = false, puedeEditarFecha = false,
        camposSensiblesRequierenConfirmacion = false,
        bloqueado = true,
        mensaje = "Esta solicitud ya finalizó. No se puede editar, pero puedes calificar el servicio o abrir una reclamación."
    )

    EstadoSolicitud.CANCELADA -> PermisosEdicionSolicitudCliente(
        puedeEditarCategoria = false, puedeEditarDescripcion = false, puedeEditarFotos = false,
        puedeEditarDireccion = false, puedeEditarFecha = false,
        camposSensiblesRequierenConfirmacion = false,
        bloqueado = true,
        mensaje = "Esta solicitud fue cancelada. Crea una nueva solicitud si aún necesitas el servicio."
    )
}