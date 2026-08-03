package com.example.finalap2.data.mappers


import com.example.finalap2.data.local.Entity.SolicitudEntity
import com.example.finalap2.domain.model.Categoria
import com.example.finalap2.domain.model.EstadoSolicitud
import com.example.finalap2.domain.model.FranjaHoraria
import com.example.finalap2.domain.model.Solicitud

fun SolicitudEntity.toDomain(): Solicitud = Solicitud(
    solicitudId = solicitudId,
    categoria = Categoria.valueOf(categoria),
    fotos = fotos,
    descripcion = descripcion,
    fecha = fecha,
    franjaHoraria = franjaHoraria?.let { FranjaHoraria.valueOf(it) },
    direccion = direccion,
    ciudad = ciudad,
    codigoPostal = codigoPostal,
    unidad = unidad,
    estado = EstadoSolicitud.valueOf(estado),
    fechaCreacion = fechaCreacion
)

fun Solicitud.toEntity(): SolicitudEntity = SolicitudEntity(
    solicitudId = solicitudId,
    categoria = categoria.name,
    fotos = fotos,
    descripcion = descripcion,
    fecha = fecha,
    franjaHoraria = franjaHoraria?.name,
    direccion = direccion,
    ciudad = ciudad,
    codigoPostal = codigoPostal,
    unidad = unidad,
    estado = estado.name,
    fechaCreacion = fechaCreacion
)