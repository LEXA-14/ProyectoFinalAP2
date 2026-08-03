package com.example.finalap2.domain.validation

data class ValidationResult(
    val isValid: Boolean,
    val error: String? = null
)

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun validateNombre(nombre: String): SolicitudValidationResult {
    return when {
        nombre.isBlank() -> SolicitudValidationResult(false, "El nombre no puede estar vacío")
        nombre.trim().length < 3 -> SolicitudValidationResult(false, "El nombre debe tener al menos 3 caracteres")
        else -> SolicitudValidationResult(true)
    }
}

fun validateEmail(email: String): SolicitudValidationResult {
    return when {
        email.isBlank() -> SolicitudValidationResult(false, "El correo no puede estar vacío")
        !EMAIL_REGEX.matches(email) -> SolicitudValidationResult(false, "El correo no tiene un formato válido")
        else -> SolicitudValidationResult(true)
    }
}

fun validatePassword(password: String): SolicitudValidationResult {
    return when {
        password.isBlank() -> SolicitudValidationResult(false, "La contraseña no puede estar vacía")
        password.length < 8 -> SolicitudValidationResult(
            false,
            "La contraseña debe tener al menos 8 caracteres"
        )

        else -> SolicitudValidationResult(true)
    }
}