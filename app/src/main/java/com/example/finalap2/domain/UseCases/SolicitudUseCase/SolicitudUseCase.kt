package com.example.finalap2.domain.UseCases.SolicitudUseCase


import com.example.finalap2.domain.model.Solicitud
import com.example.finalap2.domain.repository.SolicitudRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSolicitudesUseCase @Inject constructor(
    private val repository: SolicitudRepository
) {
    operator fun invoke(): Flow<List<Solicitud>> = repository.observeSolicitudes()
}
class DeleteSolicitudUseCase @Inject constructor(
    private val repository: SolicitudRepository
) {
    suspend operator fun invoke(id: Int) = repository.delete(id)
}