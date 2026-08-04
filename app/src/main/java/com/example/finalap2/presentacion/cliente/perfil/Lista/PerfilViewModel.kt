package com.example.finalap2.presentacion.cliente.perfil.Lista


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.LoginUseCase.GetCurrentUserUseCase
import com.example.finalap2.domain.UseCases.LoginUseCase.SignOutUseCase
import com.example.finalap2.domain.UseCases.SolicitudUseCase.ObserveSolicitudesUseCase
import com.example.finalap2.domain.model.EstadoSolicitud
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val observeSolicitudesUseCase: ObserveSolicitudesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PerfilUiState(isLoading = true))
    val state: StateFlow<PerfilUiState> = _state.asStateFlow()

    init {
        loadUsuario()
        loadHistorial()
    }

    fun onEvent(event: PerfilUiEvent) {
        when (event) {
            PerfilUiEvent.Load -> { loadUsuario(); loadHistorial() }
            PerfilUiEvent.SignOut -> signOut()
            PerfilUiEvent.EditarPerfil -> _state.update { it.copy(navigateToEditar = true) }
            PerfilUiEvent.EditarPerfilHandled -> _state.update { it.copy(navigateToEditar = false) }
            is PerfilUiEvent.ShowMessage -> _state.update { it.copy(message = event.message) }
            PerfilUiEvent.ClearMessage -> _state.update { it.copy(message = null) }
        }
    }

    private fun loadUsuario() {
        viewModelScope.launch {
            val usuario = getCurrentUserUseCase()
            _state.update { it.copy(usuario = usuario) }
        }
    }

    private fun loadHistorial() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            observeSolicitudesUseCase().collectLatest { lista ->
                val completadas = lista
                    .filter { it.estado == EstadoSolicitud.COMPLETADA }
                    .sortedByDescending { it.fechaCreacion }
                _state.update {
                    it.copy(
                        isLoading = false,
                        historialCompletadas = completadas,
                        totalCompletadas = completadas.size
                    )
                }
            }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            signOutUseCase()
            _state.update { it.copy(signedOut = true) }
        }
    }
}