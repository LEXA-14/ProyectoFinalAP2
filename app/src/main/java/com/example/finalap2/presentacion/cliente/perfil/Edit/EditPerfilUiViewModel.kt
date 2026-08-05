package com.example.finalap2.presentacion.cliente.perfil.Edit


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalap2.domain.UseCases.LoginUseCase.GetCurrentUserUseCase
import com.example.finalap2.domain.UseCases.LoginUseCase.UpdateUserUseCase
import com.example.finalap2.domain.validation.validateNombre
import com.example.finalap2.domain.validation.validateTelefono
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditarPerfilViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EditarPerfilUiState())
    val state: StateFlow<EditarPerfilUiState> = _state.asStateFlow()

    init {
        loadUsuario()
    }

    fun onEvent(event: EditarPerfilUiEvent) {
        when (event) {
            is EditarPerfilUiEvent.NombreChanged ->
                _state.update { it.copy(nombre = event.value, nombreError = null) }

            is EditarPerfilUiEvent.TelefonoChanged ->
                _state.update { it.copy(telefono = event.value, telefonoError = null) }

            EditarPerfilUiEvent.Guardar -> save()

            EditarPerfilUiEvent.GuardadoHandled ->
                _state.update { it.copy(guardadoExitoso = false) }

            is EditarPerfilUiEvent.ShowMessage ->
                _state.update { it.copy(message = event.message) }

            EditarPerfilUiEvent.ClearMessage ->
                _state.update { it.copy(message = null) }
        }
    }

    private fun loadUsuario() {
        viewModelScope.launch {
            val usuario = getCurrentUserUseCase()
            _state.update {
                it.copy(
                    isLoading = false,
                    nombre = usuario?.nombre ?: "",
                    telefono = usuario?.telefono ?: ""
                )
            }
        }
    }

    private fun save() {
        val nombreActual = _state.value.nombre
        val telefonoActual = _state.value.telefono

        val nombreResult = validateNombre(nombreActual)
        val telefonoResult = validateTelefono(telefonoActual)

        if (!nombreResult.isValid || !telefonoResult.isValid) {
            _state.update {
                it.copy(
                    nombreError = nombreResult.error,
                    telefonoError = telefonoResult.error
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val result = updateUserUseCase(nombreActual.trim(), telefonoActual.trim())
            result.fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            isSaving = false,
                            guardadoExitoso = true,
                            message = "Perfil actualizado"
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            message = error.message ?: "No se pudo guardar"
                        )
                    }
                }
            )
        }
    }
}