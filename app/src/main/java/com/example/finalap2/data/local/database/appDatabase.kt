package com.example.finalap2.data.local.database


import androidx.databinding.adapters.Converters
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.finalap2.data.mappers.FotoMapper
import com.example.finalap2.data.local.Dao.SolicitudDao
import com.example.finalap2.data.local.Entity.SolicitudEntity

@Database(
    entities = [SolicitudEntity::class],
    version = 1
)
@TypeConverters(FotoMapper::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun solicitudDao(): SolicitudDao
}
