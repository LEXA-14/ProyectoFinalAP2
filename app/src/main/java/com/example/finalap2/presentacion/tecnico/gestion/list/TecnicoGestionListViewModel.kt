package com.example.finalap2.presentacion.tecnico.gestion.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.SolicitudUseCase.DeleteSolicitudUseCase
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
class TecnicoGestionListViewModel @Inject constructor(
    private val observeSolicitudesUseCase: ObserveSolicitudesUseCase,
    private val deleteSolicitudUseCase: DeleteSolicitudUseCase
): ViewModel() {
    private val _state = MutableStateFlow(TecnicoGestionListState(isLoading = true))
    val state: StateFlow<TecnicoGestionListState> = _state.asStateFlow()

    init {
        onEvent(TecnicoGestionListUiEvent.Load)
    }

    fun onEvent(event: TecnicoGestionListUiEvent) {
        when (event) {
            TecnicoGestionListUiEvent.Load,
            TecnicoGestionListUiEvent.Refresh -> loadGestionData()

            is TecnicoGestionListUiEvent.OnTabSelected -> {
                _state.update { it.copy(selectedTab = event.tabIndex) }
            }
            is TecnicoGestionListUiEvent.ViewDetail -> {
                _state.update { it.copy(navigateToDetailId = event.solicitudId) }
            }
            is TecnicoGestionListUiEvent.OpenChat -> {
                _state.update { it.copy(navigateToChatId = event.solicitudId) }
            }
            is TecnicoGestionListUiEvent.RejectRequest -> {
                viewModelScope.launch {
                    deleteSolicitudUseCase(event.solicitudId)
                }
            }
            is TecnicoGestionListUiEvent.ClearNavigation -> {
                _state.update { it.copy(navigateToChatId = null, navigateToDetailId = null) }
            }
            is TecnicoGestionListUiEvent.ClearMessage -> {
                _state.update { it.copy(message = null, errorMessage = null) }
            }
        }
    }

    private fun loadGestionData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            observeSolicitudesUseCase().collectLatest { listaSolicitudes ->
                val pendientes = listaSolicitudes.filter { it.estado == EstadoSolicitud.PUBLICADA }
                val negociacion = listaSolicitudes.filter { it.estado == EstadoSolicitud.EN_PROCESO }
                val activos = listaSolicitudes.filter { it.estado == EstadoSolicitud.COMPLETADA }

                _state.update {
                    it.copy(
                        isLoading = false,
                        solicitudesPendientes = pendientes,
                        solicitudesEnNegociacion = negociacion,
                        solicitudesActivas = activos,
                        errorMessage = null
                    )
                }
            }
        }
    }
}