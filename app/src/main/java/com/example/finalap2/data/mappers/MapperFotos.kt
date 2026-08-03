package com.example.finalap2.data.mappers

import androidx.room.TypeConverter

class FotoMapper {
    @TypeConverter
    fun fromFotos(fotos: List<String>): String = fotos.joinToString("|")

    @TypeConverter
    fun toFotos(data: String): List<String> =
        if (data.isBlank()) emptyList() else data.split("|")
}