package com.example.finalap2.domain.validation


//data class SolicitudValidationResult(
//    val isValid: Boolean,
//    val error: String? = null
//)

fun validateDescripcionSolicitud(descripcion: String): ValidationResult = when {
    descripcion.isBlank() -> ValidationResult(false, "Describe el problema")
    descripcion.trim().length < 10 -> ValidationResult(false, "Agrega más detalle (mínimo 10 caracteres)")
    else -> ValidationResult(true)
}

fun validateDireccion(direccion: String): ValidationResult = when {
    direccion.isBlank() -> ValidationResult(false, "La dirección es obligatoria")
    else -> ValidationResult(true)
}

fun validateCiudad(ciudad: String): ValidationResult = when {
    ciudad.isBlank() -> ValidationResult(false, "La ciudad es obligatoria")
    else -> ValidationResult(true)
}

fun validateCodigoPostal(codigoPostal: String): ValidationResult = when {
    codigoPostal.isBlank() -> ValidationResult(false, "El código postal es obligatorio")
    !codigoPostal.all { it.isDigit() } -> ValidationResult(false, "Solo números")
    else -> ValidationResult(true)
}

fun validateFecha(fecha: String): ValidationResult = when {
    fecha.isBlank() -> ValidationResult(false, "Selecciona una fecha")
    else -> ValidationResult(true)
}