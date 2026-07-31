package com.example.finalap2.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.finalap2.R
import com.example.finalap2.data.local.Entity.Usuario
import com.example.finalap2.domain.repository.AuthRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val credentialManager: CredentialManager,
    private val db: FirebaseFirestore
) : AuthRepository {

    override suspend fun signInWithGoogle(context: Context): Result<FirebaseUser> {
        return try {
            // 1. Configurar opción de Google ID (Pega aquí tu Web Client ID)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(R.string.web_client_id))
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()


            val result = credentialManager.getCredential(context, request)
            val credential = result.credential


            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseAuthCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

                val authResult = auth.signInWithCredential(firebaseAuthCredential).await()
                Result.success(authResult.user!!)
            } else {
                Result.failure(Exception("Credencial cancelada o no válida"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
        override suspend fun login(email: String, password: String): Result<FirebaseUser> {
            return try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                Result.success(result.user!!)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        override suspend fun register(nombre: String, email: String, password: String): Result<FirebaseUser> {
            return try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user!!

                val usuario = Usuario(
                    idUsuario = user.uid,
                    rol = "cliente",
                    nombre = nombre,
                    email = email,
                    telefono = "",
                    fotoPerfil = null,
                    fechaRegistro = Timestamp.now(),
                    calificacionPromedio = 0,
                    totalCalificacion = 0,
                    categorias = null,
                    credencialUrl = null,
                    verificadp = null,
                    radioServicio = null,
                    disponible = null,

                )
                db.collection("usuarios").document(user.uid).set(usuario).await()

                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    override suspend fun signOut() {
        auth.signOut()
    }

    override fun getCurrentUser(): FirebaseUser? = auth.currentUser


}


