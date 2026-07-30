package com.example.finalap2.data.local.Entity

import com.google.firebase.Timestamp


data class Usuario (

    val idUsuario: String,
    val rol: String,
    val nombre:String,
    val email: String,
    val telefono: String,
    val fotoPerfil: String?,
    val fechaRegistro: Timestamp,
//    val ubicacion: GeoPoint
    val calificacionPromedio: Number,
    val totalCalificacion: Number,

    ///Solo para tecnico
    val categorias: Array<String>?,
    val credencialUrl: String?,
    val verificadp: Boolean?,
    val radioServicio: Number?,
    val disponible: Boolean?
)
