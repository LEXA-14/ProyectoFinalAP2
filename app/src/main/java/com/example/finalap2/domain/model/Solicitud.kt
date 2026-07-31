package com.example.finalap2.domain.model

data class Solicitud(
    val solicitudId: Int = 0,
    val categoria: Categoria,
    val fotos: List<String> = emptyList(),
    val descripcion: String,
    val fecha: Long? = null,
    val franjaHoraria: FranjaHoraria? = null,
    val direccion: String = "",
    val ciudad: String = "",
    val codigoPostal: String = "",
    val unidad: String = "",
    val estado: EstadoSolicitud = EstadoSolicitud.BORRADOR,
    val fechaCreacion: Long = System.currentTimeMillis()
)