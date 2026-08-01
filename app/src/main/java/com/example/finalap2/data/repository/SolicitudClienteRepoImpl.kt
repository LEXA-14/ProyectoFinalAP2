package com.example.finalap2.data.repository

import com.example.finalap2.data.local.Dao.SolicitudDao
import com.example.finalap2.data.mappers.toDomain
import com.example.finalap2.data.mappers.toEntity
import com.example.finalap2.domain.model.Solicitud
import com.example.finalap2.domain.repository.SolicitudRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SolicitudClienteRepositoryImpl @Inject constructor(
    private val dao: SolicitudDao
) : SolicitudRepository {

    override fun observeSolicitudes(): Flow<List<Solicitud>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getSolicitud(id: Int): Solicitud? =
        dao.getById(id)?.toDomain()

    override suspend fun upsert(solicitud: Solicitud): Int {
        val id = dao.upsert(solicitud.toEntity())
        return if (solicitud.solicitudId != 0) solicitud.solicitudId else id.toInt()
    }

    override suspend fun delete(id: Int) {
        dao.deleteById(id)
    }
}