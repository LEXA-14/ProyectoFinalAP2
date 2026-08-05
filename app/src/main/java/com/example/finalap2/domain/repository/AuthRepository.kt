package com.example.finalap2.domain.repository

import android.content.Context
import com.example.finalap2.data.local.Entity.Usuario
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signInWithGoogle(context: Context): Result<Usuario>
    suspend fun signOut()
    suspend fun getCurrentUser(): Usuario?
    suspend fun login(email: String, password: String): Result<Usuario>
    suspend fun register(nombre: String, email: String, password: String, rol: String, especialidad: String?): Result<Usuario>
    suspend fun updateUsuario(nombre: String, telefono: String): Result<Usuario>

}
