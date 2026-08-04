package com.example.finalap2.domain.validation

data class ValidationResult(
    val isValid: Boolean,
    val error: String? = null
)

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun validateNombre(nombre: String): ValidationResult {
    return when {
        nombre.isBlank() -> ValidationResult(false, "El nombre no puede estar vacío")
        nombre.trim().length < 3 -> ValidationResult(false, "El nombre debe tener al menos 3 caracteres")
        else -> ValidationResult(true)
    }
}

fun validateEmail(email: String): ValidationResult {
    return when {
        email.isBlank() -> ValidationResult(false, "El correo no puede estar vacío")
        !EMAIL_REGEX.matches(email) -> ValidationResult(false, "El correo no tiene un formato válido")
        else -> ValidationResult(true)
    }
}

fun validatePassword(password: String): ValidationResult {
    return when {
        password.isBlank() -> ValidationResult(false, "La contraseña no puede estar vacía")
        password.length < 8 -> ValidationResult(
            false,
            "La contraseña debe tener al menos 8 caracteres"
        )

        else -> ValidationResult(true)
    }
}
fun validateTelefono(telefono: String): ValidationResult = when {
    telefono.isBlank() -> ValidationResult(false, "El teléfono no puede estar vacío")
    !telefono.all { it.isDigit() || it == '+' || it == ' ' } -> ValidationResult(false, "Teléfono inválido")
    else -> ValidationResult(true)
}