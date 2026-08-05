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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val credentialManager: CredentialManager,
    private val db: FirebaseFirestore
) : AuthRepository {

    override suspend fun signInWithGoogle(context: Context): Result<Usuario> {
        return try {

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("609335599189-dh5fi4lcc3ldupqrjv8a6n7gtfit1797.apps.googleusercontent.com")
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (
                credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {

                val googleCredential =
                    GoogleIdTokenCredential.createFrom(credential.data)

                val firebaseCredential =
                    GoogleAuthProvider.getCredential(
                        googleCredential.idToken,
                        null
                    )

                val authResult =
                    auth.signInWithCredential(firebaseCredential).await()

                val firebaseUser = authResult.user
                    ?: return Result.failure(Exception("Usuario no encontrado"))

                var usuario = db.collection("usuarios")
                    .document(firebaseUser.uid)
                    .get()
                    .await()
                    .toObject(Usuario::class.java)


                // Primera vez con Google
                if (usuario == null) {

                    usuario = Usuario(
                        idUsuario = firebaseUser.uid,
                        rol = "Client",
                        nombre = firebaseUser.displayName ?: "",
                        email = firebaseUser.email ?: "",
                        telefono = "",
                        fotoPerfil = firebaseUser.photoUrl?.toString(),
                        fechaRegistro = Timestamp.now(),
                        calificacionPromedio = 0,
                        totalCalificacion = 0,
                        categorias = null,
                        credencialUrl = null,
                        verificado = null,
                        radioServicio = null,
                        disponible = null
                    )

                    db.collection("usuarios")
                        .document(firebaseUser.uid)
                        .set(usuario)
                        .await()
                }

                Result.success(usuario)

            } else {
                Result.failure(Exception("Credencial cancelada o no válida"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun login(
        email: String,
        password: String
    ): Result<Usuario> {
        return try {

            val result = auth
                .signInWithEmailAndPassword(email, password)
                .await()

            val firebaseUser = result.user
                ?: return Result.failure(Exception("Usuario no encontrado"))

            val usuario = db.collection("usuarios")
                .document(firebaseUser.uid)
                .get()
                .await()
                .toObject(Usuario::class.java)
                ?: return Result.failure(Exception("Perfil no encontrado"))

            Result.success(usuario)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

        override suspend fun register(
            nombre: String,
            email: String,
            password: String,
            rol: String,
            especialidad: String?
        ): Result<Usuario> {
            return try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user ?: return Result.failure(Exception("No se pudo crear el usuario"))
                val categoriasList = if (especialidad != null) listOf(especialidad) else null

                val usuario = Usuario(
                    idUsuario = user.uid,
                    rol = rol,
                    nombre = nombre,
                    email = email,
                    telefono = "",
                    fotoPerfil = null,
                    fechaRegistro = Timestamp.now(),
                    calificacionPromedio = 0,
                    totalCalificacion = 0,
                    categorias = categoriasList,
                    credencialUrl = null,
                    verificado = null,
                    radioServicio = null,
                    disponible = null,

                )
                db.collection("usuarios").document(user.uid).set(usuario).await()

                Result.success(usuario)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }



    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun getCurrentUser(): Usuario?{
        val firebaseUser = auth.currentUser ?: return null

        return db.collection("usuarios")
            .document(firebaseUser.uid)
            .get()
            .await()
            .toObject(Usuario::class.java)
    }

    override suspend fun updateUsuario(nombre: String, telefono: String): Result<Usuario> {
        return try {
            val firebaseUser = auth.currentUser
                ?: return Result.failure(Exception("No hay sesión activa"))

            val docRef = db.collection("usuarios").document(firebaseUser.uid)

            val actual = docRef.get().await().toObject(Usuario::class.java)
                ?: return Result.failure(Exception("Perfil no encontrado"))

            val actualizado = actual.copy(nombre = nombre, telefono = telefono)

            docRef.set(actualizado).await()

            Result.success(actualizado)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}


