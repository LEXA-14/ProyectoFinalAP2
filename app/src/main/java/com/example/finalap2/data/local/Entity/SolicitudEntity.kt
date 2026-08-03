package com.example.finalap2.data.local.Entity
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solicitudes")
data class SolicitudEntity(
    @PrimaryKey(autoGenerate = true)
    val solicitudId: Int = 0,
    val categoria: String,
    val fotos: List<String>,
    val descripcion: String,
    val fecha: Long?,
    val franjaHoraria: String?,
    val direccion: String,
    val ciudad: String,
    val codigoPostal: String,
    val unidad: String,
    val estado: String,
    val fechaCreacion: Long
)