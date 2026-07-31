package com.example.finalap2.presentacion.Auth

import com.example.finalap2.data.local.Entity.Usuario
import com.google.firebase.auth.FirebaseUser

data class AuthState (
    val isLoading: Boolean = false,
    val user: Usuario? = null,
    val errorMessage: String? = null

)