package com.example.finalap2.presentacion.cliente.Home
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.LoginUseCase.GetCurrentUserUseCase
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
class HomeViewModel @Inject constructor(
    private val observeSolicitudesUseCase: ObserveSolicitudesUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState(isLoading = true))
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        loadUsuario()
        loadSolicitudes()
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.Load -> { loadUsuario(); loadSolicitudes() }
            HomeUiEvent.CreateNew -> _state.update { it.copy(navigateToCreate = true) }
            HomeUiEvent.VerTodas -> _state.update { it.copy(navigateToLista = true) }
            is HomeUiEvent.VerDetalle -> _state.update { it.copy(navigateToDetalleId = event.id) }
            is HomeUiEvent.ShowMessage -> _state.update { it.copy(message = event.message) }
            HomeUiEvent.ClearMessage -> _state.update { it.copy(message = null) }
        }
    }

    private fun loadUsuario() {
        viewModelScope.launch {
            val usuario = getCurrentUserUseCase()
            _state.update { it.copy(usuario = usuario) }
        }
    }

    private fun loadSolicitudes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            observeSolicitudesUseCase().collectLatest { lista ->
                val activas = lista.filter {
                    it.estado == EstadoSolicitud.PUBLICADA || it.estado == EstadoSolicitud.EN_PROCESO
                }
                val completadas = lista.count { it.estado == EstadoSolicitud.COMPLETADA }
                _state.update {
                    it.copy(
                        isLoading = false,
                        solicitudesRecientes = activas.take(3),
                        totalActivas = activas.size,
                        totalCompletadas = completadas
                    )
                }
            }
        }
    }
}