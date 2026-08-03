package com.example.finalap2.presentacion.cliente.solicitud.Edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.SolicitudUseCase.CrearSolicitudUseCase
import com.example.finalap2.domain.UseCases.SolicitudUseCase.DeleteSolicitudUseCase
import com.example.finalap2.domain.UseCases.SolicitudUseCase.GetSolicitudUseCase
import com.example.finalap2.domain.model.EstadoSolicitud
import com.example.finalap2.domain.model.Solicitud
import com.example.finalap2.domain.validation.validateCiudad
import com.example.finalap2.domain.validation.validateCodigoPostal
import com.example.finalap2.domain.validation.validateDescripcionSolicitud
import com.example.finalap2.domain.validation.validateDireccion
import com.example.finalap2.domain.validation.validateFecha
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditSolicitudViewModel @Inject constructor(
    private val getSolicitudUseCase: GetSolicitudUseCase,
    private val crearSolicitudUseCase: CrearSolicitudUseCase,
    private val deleteSolicitudUseCase: DeleteSolicitudUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EditSolicitudUiState())
    val state: StateFlow<EditSolicitudUiState> = _state.asStateFlow()

    fun onEvent(event: EditSolicitudUiEvent) {
        val permisos = state.value.permisos

        when (event) {
            is EditSolicitudUiEvent.Load -> loadSolicitud(event.id)

            EditSolicitudUiEvent.ToggleCategoriaPicker -> {
                if (!permisos.puedeEditarCategoria && !permisos.camposSensiblesRequierenConfirmacion) return
                _state.update { it.copy(showCategoriaPicker = !it.showCategoriaPicker) }
            }

            is EditSolicitudUiEvent.SelectCategoria -> {
                if (!permisos.puedeEditarCategoria && !permisos.camposSensiblesRequierenConfirmacion) return
                _state.update {
                    it.copy(categoria = event.categoria, categoriaError = null, showCategoriaPicker = false)
                }
            }

            is EditSolicitudUiEvent.AddFotos -> {
                if (!permisos.puedeEditarFotos) return
                _state.update { it.copy(fotos = (it.fotos + event.uris).take(5)) }
            }

            is EditSolicitudUiEvent.RemoveFoto -> {
                if (!permisos.puedeEditarFotos) return
                _state.update { it.copy(fotos = it.fotos - event.uri) }
            }

            is EditSolicitudUiEvent.DescripcionChanged -> {
                if (!permisos.puedeEditarDescripcion) return
                _state.update { it.copy(descripcion = event.value, descripcionError = null) }
            }

            EditSolicitudUiEvent.NextStep -> onNextStep()
            EditSolicitudUiEvent.PreviousStep -> _state.update { it.copy(step = 1) }

            is EditSolicitudUiEvent.FechaChanged -> {
                if (!permisos.puedeEditarFecha && !permisos.camposSensiblesRequierenConfirmacion) return
                _state.update { it.copy(fecha = event.value, fechaError = null) }
            }

            is EditSolicitudUiEvent.FranjaHorariaChanged ->
                _state.update { it.copy(franjaHoraria = event.value) }

            is EditSolicitudUiEvent.DireccionChanged -> {
                if (!permisos.puedeEditarDireccion && !permisos.camposSensiblesRequierenConfirmacion) return
                _state.update { it.copy(direccion = event.value, direccionError = null) }
            }

            is EditSolicitudUiEvent.CiudadChanged -> {
                if (!permisos.puedeEditarDireccion && !permisos.camposSensiblesRequierenConfirmacion) return
                _state.update { it.copy(ciudad = event.value, ciudadError = null) }
            }

            is EditSolicitudUiEvent.CodigoPostalChanged -> {
                if (!permisos.puedeEditarDireccion && !permisos.camposSensiblesRequierenConfirmacion) return
                _state.update { it.copy(codigoPostal = event.value, codigoPostalError = null) }
            }

            is EditSolicitudUiEvent.UnidadChanged ->
                _state.update { it.copy(unidad = event.value) }

            EditSolicitudUiEvent.Publicar -> onPublicar()
            EditSolicitudUiEvent.Delete -> onDelete()

            EditSolicitudUiEvent.ConfirmarNotificarTecnico ->
                _state.update {
                    it.copy(showConfirmacionCambioSensible = false, confirmacionCambioSensibleAceptada = true)
                }

            EditSolicitudUiEvent.CancelarCambioSensible ->
                _state.update {
                    it.copy(
                        categoria = it.categoriaOriginal,
                        direccion = it.direccionOriginal,
                        fecha = it.fechaOriginal,
                        showConfirmacionCambioSensible = false
                    )
                }
        }
    }

    private fun loadSolicitud(id: Int?) {
        if (id == null || id == 0) {
            _state.update { it.copy(isNew = true, solicitudId = null) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val solicitud = getSolicitudUseCase(id)
            if (solicitud != null) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isNew = false,
                        solicitudId = solicitud.solicitudId,
                        estado = solicitud.estado,
                        categoria = solicitud.categoria,
                        categoriaOriginal = solicitud.categoria,
                        fotos = solicitud.fotos,
                        descripcion = solicitud.descripcion,
                        fecha = solicitud.fecha?.toString() ?: "",
                        fechaOriginal = solicitud.fecha?.toString() ?: "",
                        franjaHoraria = solicitud.franjaHoraria ?: it.franjaHoraria,
                        direccion = solicitud.direccion,
                        direccionOriginal = solicitud.direccion,
                        ciudad = solicitud.ciudad,
                        codigoPostal = solicitud.codigoPostal,
                        unidad = solicitud.unidad
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false, isNew = true, solicitudId = null) }
            }
        }
    }

    private fun onNextStep() {
        val categoria = state.value.categoria
        val descripcionResult = validateDescripcionSolicitud(state.value.descripcion)

        if (categoria == null || !descripcionResult.isValid) {
            _state.update {
                it.copy(
                    categoriaError = if (categoria == null) "Selecciona una categoría" else null,
                    descripcionError = descripcionResult.error
                )
            }
            return
        }
        _state.update { it.copy(step = 2) }
    }

    private fun onPublicar() {
        val s = state.value
        val permisos = s.permisos

        if (permisos.bloqueado) return

        if (permisos.camposSensiblesRequierenConfirmacion &&
            s.hayCambiosSensiblesPendientes &&
            !s.confirmacionCambioSensibleAceptada
        ) {
            _state.update { it.copy(showConfirmacionCambioSensible = true) }
            return
        }

        val fechaResult = validateFecha(s.fecha)
        val direccionResult = validateDireccion(s.direccion)
        val ciudadResult = validateCiudad(s.ciudad)
        val codigoPostalResult = validateCodigoPostal(s.codigoPostal)

        if (!fechaResult.isValid || !direccionResult.isValid || !ciudadResult.isValid || !codigoPostalResult.isValid) {
            _state.update {
                it.copy(
                    fechaError = fechaResult.error,
                    direccionError = direccionResult.error,
                    ciudadError = ciudadResult.error,
                    codigoPostalError = codigoPostalResult.error
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }

            val solicitud = Solicitud(
                solicitudId = s.solicitudId ?: 0,
                categoria = s.categoria!!,
                fotos = s.fotos,
                descripcion = s.descripcion,
                fecha = null, // TODO: parsear s.fecha (mm/dd/yyyy) a millis
                franjaHoraria = s.franjaHoraria,
                direccion = s.direccion,
                ciudad = s.ciudad,
                codigoPostal = s.codigoPostal,
                unidad = s.unidad,
                estado = when{
                    s.estado== EstadoSolicitud.BORRADOR-> EstadoSolicitud.PUBLICADA
                    s.isNew-> EstadoSolicitud.PUBLICADA
                    else->s.estado
                }
            )

            crearSolicitudUseCase(solicitud)
                .onSuccess { newId ->
                    _state.update {
                        it.copy(isSaving = false, saved = true, solicitudId = newId, isNew = false)
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isSaving = false, errorMessage = e.message) } }
        }
    }

    private fun onDelete() {
        if (state.value.estado != EstadoSolicitud.BORRADOR &&
            state.value.estado != EstadoSolicitud.PUBLICADA
        ) return

        val id = state.value.solicitudId ?: return
        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true) }
            deleteSolicitudUseCase(id)
            _state.update { it.copy(isDeleting = false, deleted = true) }
        }
    }
}