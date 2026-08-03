package com.example.finalap2.presentacion.cliente.solicitud.Lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.SolicitudUseCase.DeleteSolicitudUseCase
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
class ListaSolicitudViewModel @Inject constructor(
    private val observeSolicitudesUseCase: ObserveSolicitudesUseCase,
    private val deleteSolicitudUseCase: DeleteSolicitudUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ListaSolicitudesUiState(isLoading = true))
    val state: StateFlow<ListaSolicitudesUiState> = _state.asStateFlow()

    init {
        loadSolicitudes()
    }

    fun onEvent(event: ListaSolicitudesUiEvent) {
        when (event) {
            ListaSolicitudesUiEvent.Load -> loadSolicitudes()
            ListaSolicitudesUiEvent.Refresh -> loadSolicitudes()
            is ListaSolicitudesUiEvent.Delete -> onDelete(event.id)
            is ListaSolicitudesUiEvent.ShowMessage -> _state.update { it.copy(message = event.message) }
            ListaSolicitudesUiEvent.ClearMessage -> _state.update { it.copy(message = null) }
            ListaSolicitudesUiEvent.CreateNew -> _state.update { it.copy(navigateToCreate = true) }
        }
    }

    private fun loadSolicitudes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            observeSolicitudesUseCase().collectLatest { lista ->
                _state.update { it.copy(isLoading = false, solicitudes = lista) }
            }
        }
    }

    private fun onDelete(id: Int) {
        viewModelScope.launch {
            deleteSolicitudUseCase(id)
            onEvent(ListaSolicitudesUiEvent.ShowMessage("Solicitud eliminada"))
        }
    }
}