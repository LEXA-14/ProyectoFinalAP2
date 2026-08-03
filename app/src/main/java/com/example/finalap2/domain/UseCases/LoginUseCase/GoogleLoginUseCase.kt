package com.example.finalap2.domain.UseCases.LoginUseCase


import android.content.Context
import com.example.finalap2.data.local.Entity.Usuario
import com.example.finalap2.domain.repository.AuthRepository


import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class GoogleSignInUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        context: Context
    ): Result<Usuario> {
        return repository.signInWithGoogle(context)
    }
}
class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke() {
        repository.signOut()
    }
}