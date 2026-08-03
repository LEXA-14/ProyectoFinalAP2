package com.example.finalap2.presentacion.Auth


import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.LoginUseCase.GetCurrentUserUseCase
import com.example.finalap2.domain.UseCases.LoginUseCase.GoogleSignInUseCase
import com.example.finalap2.domain.UseCases.LoginUseCase.LoginUseCase
import com.example.finalap2.domain.UseCases.LoginUseCase.RegisterUseCase
import com.example.finalap2.domain.UseCases.LoginUseCase.SignOutUseCase
import com.example.finalap2.domain.validation.validateEmail
import com.example.finalap2.domain.validation.validateNombre
import com.example.finalap2.domain.validation.validatePassword
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel

class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {

            val user=getCurrentUserUseCase()
            _state.update {
                it.copy(user = user)
            }
        }
    }

    fun processIntent(intent: AuthEvent) {
        when (intent) {
            is AuthEvent.SignInWithGoogle -> signInWithGoogle(intent.context)
            is AuthEvent.SignOut -> signOut()
            is AuthEvent.Login -> login(intent.email, intent.password)
            is AuthEvent.Register -> register(
                intent.nombre,
                intent.email,
                intent.password,
                intent.rol,
                intent.especialidad
            )
        }
    }

    fun login(email: String, password: String) {

        val emailValidation = validateEmail(email)
        val passwordValidation = validatePassword(password)

        if (!emailValidation.isValid || !passwordValidation.isValid) {
            _state.update {
                it.copy(emailError = emailValidation.error, passwordError = passwordValidation.error)
            }
            return
        }
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = loginUseCase(email, password)

            result.fold(
                onSuccess = { user ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            user = user
                        )
                    }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message
                        )
                    }
                }
            )
        }
    }

    fun register(
        nombre: String,
        email: String,
        password: String,
        rol: String,
        especialidad: String?
    ) {
        val nombreValidation = validateNombre(nombre)
        val emailValidation = validateEmail(email)
        val passwordValidation = validatePassword(password)

        if (!nombreValidation.isValid || !emailValidation.isValid || !passwordValidation.isValid) {
            _state.update {
                it.copy(
                    nombreError = nombreValidation.error,
                    emailError = emailValidation.error,
                    passwordError = passwordValidation.error
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = registerUseCase(
                nombre,
                email,
                password,
                rol,
                especialidad
            )

            result.fold(
                onSuccess = { user ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            user = user
                        )
                    }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message
                        )
                    }
                }
            )
        }
    }

    private fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = googleSignInUseCase(context)

            result.fold(
                onSuccess = { user ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            user = user
                        )
                    }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message
                        )
                    }
                }
            )
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            signOutUseCase()

            _state.update {
                it.copy(user = null)
            }
        }
    }

    fun clearErrors() {
        _state.update {
            it.copy(
                nombreError = null,
                emailError = null,
                passwordError = null,
                errorMessage = null
            )
        }
    }
}