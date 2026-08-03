package com.example.finalap2.presentacion.tecnico.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.SolicitudUseCase.ObserveSolicitudesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TecnicoSolicitudListViewModel @Inject constructor(
    private val observeSolicitudUseCase: ObserveSolicitudesUseCase
): ViewModel() {
    private val _state = MutableStateFlow(TecnicoSolicitudListState(isLoading = true))
    val state: StateFlow<TecnicoSolicitudListState> = _state.asStateFlow()

    init {
        onEvent(TecnicoSolicitudListUiEvent.Load)
    }

    fun onEvent(event: TecnicoSolicitudListUiEvent) {
        when (event) {
            TecnicoSolicitudListUiEvent.Load,
            TecnicoSolicitudListUiEvent.Refresh -> loadSolicitudes()

            is TecnicoSolicitudListUiEvent.ViewDetail -> {
                _state.update { it.copy(navigateToDetailId = event.id) }
            }
            is TecnicoSolicitudListUiEvent.MakeOffer -> {
                _state.update { it.copy(navigateToChatId = event.solicitudId) }
            }
            is TecnicoSolicitudListUiEvent.ShowMessage -> {
                _state.update { it.copy(message = event.message) }
            }
            TecnicoSolicitudListUiEvent.ClearMessage -> {
                _state.update { it.copy(message = null) }
            }
            TecnicoSolicitudListUiEvent.ClearNavigation -> {
                _state.update { it.copy(navigateToChatId = null, navigateToDetailId = null) }
            }
        }
    }

    private fun loadSolicitudes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            observeSolicitudUseCase().collectLatest { lista ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        solicitudes = lista,
                        errorMessage = null
                    )
                }
            }
        }
    }
}