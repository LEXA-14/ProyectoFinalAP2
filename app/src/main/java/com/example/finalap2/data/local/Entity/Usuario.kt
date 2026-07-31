package com.example.finalap2.data.local.Entity

import com.google.firebase.Timestamp


data class Usuario (

    val idUsuario: String="",
    val rol: String="",
    val nombre:String="",
    val email: String="",
    val telefono: String="",
    val fotoPerfil: String?=null,
    val fechaRegistro: Timestamp= Timestamp.now(),
//    val ubicacion: GeoPoint
    val calificacionPromedio: Number=0,
    val totalCalificacion: Number=0,

    ///Solo para tecnico
    val categorias: Array<String>?=null,
    val credencialUrl: String?=null,
    val verificadp: Boolean?=null,
    val radioServicio: Number?=null,
    val disponible: Boolean?=null
)
