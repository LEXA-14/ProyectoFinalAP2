package com.example.finalap2.domain.validacion


data class SolicitudValidationResult(
    val isValid: Boolean,
    val error: String? = null
)

fun validateDescripcionSolicitud(descripcion: String): SolicitudValidationResult = when {
    descripcion.isBlank() -> SolicitudValidationResult(false, "Describe el problema")
    descripcion.trim().length < 10 -> SolicitudValidationResult(false, "Agrega más detalle (mínimo 10 caracteres)")
    else -> SolicitudValidationResult(true)
}

fun validateDireccion(direccion: String): SolicitudValidationResult = when {
    direccion.isBlank() -> SolicitudValidationResult(false, "La dirección es obligatoria")
    else -> SolicitudValidationResult(true)
}

fun validateCiudad(ciudad: String): SolicitudValidationResult = when {
    ciudad.isBlank() -> SolicitudValidationResult(false, "La ciudad es obligatoria")
    else -> SolicitudValidationResult(true)
}

fun validateCodigoPostal(codigoPostal: String): SolicitudValidationResult = when {
    codigoPostal.isBlank() -> SolicitudValidationResult(false, "El código postal es obligatorio")
    !codigoPostal.all { it.isDigit() } -> SolicitudValidationResult(false, "Solo números")
    else -> SolicitudValidationResult(true)
}

fun validateFecha(fecha: String): SolicitudValidationResult = when {
    fecha.isBlank() -> SolicitudValidationResult(false, "Selecciona una fecha")
    else -> SolicitudValidationResult(true)
}