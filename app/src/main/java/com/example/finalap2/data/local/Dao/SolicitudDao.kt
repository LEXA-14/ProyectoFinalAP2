package com.example.finalap2.data.local.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.finalap2.data.local.Entity.SolicitudEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudDao {
    @Upsert
    suspend fun upsert(entity: SolicitudEntity): Long

    @Delete
    suspend fun delete(entity: SolicitudEntity)

    @Query("SELECT * FROM solicitudes ORDER BY solicitudId DESC")
    fun observeAll(): Flow<List<SolicitudEntity>>

    @Query("SELECT * FROM solicitudes WHERE solicitudId = :id")
    suspend fun getById(id: Int): SolicitudEntity?

    @Query("DELETE FROM solicitudes WHERE solicitudId = :id")
    suspend fun deleteById(id: Int)
}