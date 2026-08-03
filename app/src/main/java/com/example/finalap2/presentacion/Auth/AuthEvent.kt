package com.example.finalap2.presentacion.Auth

import android.content.Context


sealed class AuthEvent {
    data class SignInWithGoogle(val context: Context) : AuthEvent()
    data class Login(val email: String, val password: String) : AuthEvent()
    data class Register(val nombre: String, val email: String, val password: String, val rol: String, val especialidad: String?) : AuthEvent()
    object SignOut : AuthEvent()

}