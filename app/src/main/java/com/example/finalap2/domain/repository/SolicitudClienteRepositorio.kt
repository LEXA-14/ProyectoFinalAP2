package com.example.finalap2.domain.repository

import com.example.finalap2.domain.model.Solicitud
import kotlinx.coroutines.flow.Flow


interface SolicitudRepository {
    fun observeSolicitudes(): Flow<List<Solicitud>>
    suspend fun getSolicitud(id: Int): Solicitud?
    suspend fun upsert(solicitud: Solicitud): Int
    suspend fun delete(id: Int)
}