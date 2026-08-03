package com.example.finalap2.presentacion.tecnico.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.SolicitudUseCase.GetSolicitudUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TecnicoSolicitudDetailViewModel @Inject constructor(
    private val getSolicitudUseCase: GetSolicitudUseCase,
    savedStateHandle: SavedStateHandle
): ViewModel() {

    private val _state = MutableStateFlow(TecnicoSolicitudDetailState(isLoading = true))
    val state: StateFlow<TecnicoSolicitudDetailState> = _state.asStateFlow()

    init {
        val solicitudId = savedStateHandle.get<Int>("solicitudId") ?: -1
        if (solicitudId != -1) {
            cargarSolicitud(solicitudId)
        } else {
            _state.update { it.copy(isLoading = false, errorMessage = "ID de solicitud inválido") }
        }
    }

    fun onEvent(event: TecnicoSolicitudDetailUiEvent) {
        when (event) {
            is TecnicoSolicitudDetailUiEvent.LoadSolicitud -> {
                cargarSolicitud(event.id)
            }
            TecnicoSolicitudDetailUiEvent.BackToJobs -> {
                _state.update { it.copy(navigateBack = true) }
            }
            is TecnicoSolicitudDetailUiEvent.MakeOffer -> {
                _state.update { it.copy(navigateToChatId = event.solicitudId) }
            }
            TecnicoSolicitudDetailUiEvent.ClearNavigation -> {
                _state.update { it.copy(navigateBack = false, navigateToChatId = null) }
            }
        }
    }

    private fun cargarSolicitud(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val solicitud = getSolicitudUseCase(id)
            _state.update {
                it.copy(
                    isLoading = false,
                    solicitud = solicitud,
                    errorMessage = if (solicitud == null) "No se encontró la solicitud" else null
                )
            }
        }
    }
}