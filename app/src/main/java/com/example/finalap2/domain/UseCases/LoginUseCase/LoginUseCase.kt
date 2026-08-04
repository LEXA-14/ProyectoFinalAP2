package com.example.finalap2.domain.UseCases.LoginUseCase

import com.example.finalap2.data.local.Entity.Usuario
import com.example.finalap2.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        nombre: String,
        email: String,
        password: String,
        rol: String,
        especialidad: String?
    ): Result<Usuario> {
        return repository.register(nombre, email, password, rol, especialidad)
    }
}

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String
    ): Result<Usuario> {
        return repository.login(email, password)
    }
}

class GetCurrentUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Usuario? {
        return repository.getCurrentUser()
    }
}


class UpdateUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(nombre: String, telefono: String): Result<Usuario> {
        return repository.updateUsuario(nombre, telefono)
    }
}
