package com.example.finalap2.presentacion.Auth

import android.content.Context


sealed class AuthEvent {
    data class SignInWithGoogle(val context: Context) : AuthEvent()
    object SignOut : AuthEvent()
}