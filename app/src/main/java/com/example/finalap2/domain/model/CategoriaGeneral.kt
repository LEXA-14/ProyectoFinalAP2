package com.example.finalap2.domain.model


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class CategoriaGeneral(val label: String, val icon: ImageVector) {
    ELECTRICIDAD_ENERGIA("Electricidad y Energía", Icons.Default.Bolt),
    PLOMERIA("Plomería", Icons.Default.Plumbing),
    CLIMATIZACION("Climatización y Refrigeración", Icons.Default.AcUnit),
    ELECTRODOMESTICOS("Electrodomésticos", Icons.Default.Kitchen),
    TECNOLOGIA("Tecnología y Computación", Icons.Default.Computer),
    SEGURIDAD("Seguridad y Cerrajería", Icons.Default.Security),
    CONSTRUCCION_REMODELACION("Construcción y Remodelación", Icons.Default.Handyman),
    LIMPIEZA("Limpieza", Icons.Default.CleaningServices),
    JARDINERIA_EXTERIORES("Jardinería y Exteriores", Icons.Default.Yard),
    MANTENIMIENTO_INDUSTRIAL("Mantenimiento Industrial", Icons.Default.PrecisionManufacturing),
    AUTOMOTRIZ("Automotriz", Icons.Default.DirectionsCar),
    OTROS("Otros", Icons.Default.MoreHoriz)
}