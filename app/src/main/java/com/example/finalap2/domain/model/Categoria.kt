package com.example.finalap2.domain.model


enum class Categoria(val label: String, val general: CategoriaGeneral) {
    // Electricidad y Energía
    ELECTRICIDAD("Electricidad", CategoriaGeneral.ELECTRICIDAD_ENERGIA),
    PANELES_SOLARES("Paneles solares", CategoriaGeneral.ELECTRICIDAD_ENERGIA),
    SISTEMAS_ELECTRICOS_INDUSTRIALES("Sistemas eléctricos industriales", CategoriaGeneral.ELECTRICIDAD_ENERGIA),
    PLANTAS_ELECTRICAS("Plantas eléctricas", CategoriaGeneral.ELECTRICIDAD_ENERGIA),
    INVERSORES("Inversores", CategoriaGeneral.ELECTRICIDAD_ENERGIA),
    DOMOTICA("Domótica (casas inteligentes)", CategoriaGeneral.ELECTRICIDAD_ENERGIA),

    // Plomería
    PLOMERIA("Plomería", CategoriaGeneral.PLOMERIA),
    DESTAPE_TUBERIAS("Destape de tuberías", CategoriaGeneral.PLOMERIA),
    INSTALACION_BOMBAS_AGUA("Instalación de bombas de agua", CategoriaGeneral.PLOMERIA),
    INSTALACION_CALENTADORES_AGUA("Instalación de calentadores de agua", CategoriaGeneral.PLOMERIA),
    LIMPIEZA_CISTERNAS("Limpieza de cisternas", CategoriaGeneral.PLOMERIA),

    // Climatización y Refrigeración
    AIRE_ACONDICIONADO("Aire acondicionado", CategoriaGeneral.CLIMATIZACION),
    REFRIGERACION("Refrigeración", CategoriaGeneral.CLIMATIZACION),

    // Electrodomésticos
    ELECTRODOMESTICOS("Electrodomésticos", CategoriaGeneral.ELECTRODOMESTICOS),
    INSTALACION_TV("Instalación de televisores", CategoriaGeneral.ELECTRODOMESTICOS),

    // Tecnología y Computación
    COMPUTADORAS("Computadoras y laptops", CategoriaGeneral.TECNOLOGIA),
    IMPRESORAS("Impresoras", CategoriaGeneral.TECNOLOGIA),
    REDES_INTERNET("Redes e Internet", CategoriaGeneral.TECNOLOGIA),
    CABLEADO_ESTRUCTURADO("Cableado estructurado", CategoriaGeneral.TECNOLOGIA),
    FIBRA_OPTICA("Fibra óptica", CategoriaGeneral.TECNOLOGIA),
    INSTALACION_SOFTWARE("Instalación de software", CategoriaGeneral.TECNOLOGIA),
    CONFIGURACION_SERVIDORES("Configuración de servidores", CategoriaGeneral.TECNOLOGIA),
    REPARACION_CELULARES("Reparación de celulares", CategoriaGeneral.TECNOLOGIA),
    REPARACION_CONSOLAS("Reparación de consolas de videojuegos", CategoriaGeneral.TECNOLOGIA),

    // Seguridad y Cerrajería
    CAMARAS_SEGURIDAD("Cámaras de seguridad (CCTV)", CategoriaGeneral.SEGURIDAD),
    ALARMAS_SEGURIDAD("Alarmas de seguridad", CategoriaGeneral.SEGURIDAD),
    CONTROL_ACCESO("Control de acceso", CategoriaGeneral.SEGURIDAD),
    INTERCOM_VIDEOPORTEROS("Intercom y videoporteros", CategoriaGeneral.SEGURIDAD),
    SISTEMAS_CONTRA_INCENDIOS("Sistemas contra incendios", CategoriaGeneral.SEGURIDAD),
    CERRAJERIA("Cerrajería", CategoriaGeneral.SEGURIDAD),
    PORTONES_ELECTRICOS("Portones eléctricos", CategoriaGeneral.SEGURIDAD),

    // Construcción y Remodelación
    PINTURA("Pintura", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    CARPINTERIA("Carpintería", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    ALBANILERIA("Albañilería", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    SOLDADURA("Soldadura", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    EBANISTERIA("Ebanistería", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    HERRERIA("Herrería", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    VIDRIERIA("Vidriería", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    INSTALACION_PUERTAS("Instalación de puertas", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    INSTALACION_VENTANAS("Instalación de ventanas", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    INSTALACION_PERSIANAS("Instalación de persianas", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    INSTALACION_CORTINAS("Instalación de cortinas", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    INSTALACION_MUEBLES("Instalación de muebles", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    INSTALACION_TOLDOS("Instalación de toldos", CategoriaGeneral.CONSTRUCCION_REMODELACION),
    TAPICERIA("Tapicería", CategoriaGeneral.CONSTRUCCION_REMODELACION),

    // Limpieza
    LIMPIEZA_HOGAR("Limpieza del hogar", CategoriaGeneral.LIMPIEZA),
    LIMPIEZA_OFICINAS("Limpieza de oficinas", CategoriaGeneral.LIMPIEZA),
    LIMPIEZA_POST_CONSTRUCCION("Limpieza post-construcción", CategoriaGeneral.LIMPIEZA),
    LAVADO_MUEBLES("Lavado de muebles", CategoriaGeneral.LIMPIEZA),
    LAVADO_COLCHONES("Lavado de colchones", CategoriaGeneral.LIMPIEZA),
    LAVADO_ALFOMBRAS("Lavado de alfombras", CategoriaGeneral.LIMPIEZA),
    FUMIGACION("Fumigación", CategoriaGeneral.LIMPIEZA),

    // Jardinería y Exteriores
    JARDINERIA("Jardinería", CategoriaGeneral.JARDINERIA_EXTERIORES),
    MANTENIMIENTO_PISCINAS("Piscinas (mantenimiento)", CategoriaGeneral.JARDINERIA_EXTERIORES),
    ROTULACION_INSTALACION_LETREROS("Rotulación e instalación de letreros", CategoriaGeneral.JARDINERIA_EXTERIORES),

    // Mantenimiento Industrial
    MANTENIMIENTO_PREVENTIVO("Mantenimiento preventivo", CategoriaGeneral.MANTENIMIENTO_INDUSTRIAL),
    MANTENIMIENTO_MAQUINARIA("Mantenimiento de maquinaria", CategoriaGeneral.MANTENIMIENTO_INDUSTRIAL),
    INSTRUMENTACION_INDUSTRIAL("Instrumentación industrial", CategoriaGeneral.MANTENIMIENTO_INDUSTRIAL),
    AUTOMATIZACION_INDUSTRIAL("Automatización industrial", CategoriaGeneral.MANTENIMIENTO_INDUSTRIAL),

    // Automotriz
    MECANICA_AUTOMOTRIZ("Mecánica automotriz", CategoriaGeneral.AUTOMOTRIZ),
    ELECTRICIDAD_AUTOMOTRIZ("Electricidad automotriz", CategoriaGeneral.AUTOMOTRIZ),
    AIRE_ACONDICIONADO_AUTOMOTRIZ("Aire acondicionado automotriz", CategoriaGeneral.AUTOMOTRIZ),
    DIAGNOSTICO_AUTOMOTRIZ("Diagnóstico automotriz", CategoriaGeneral.AUTOMOTRIZ),
    INSTALACION_GPS("Instalación de GPS", CategoriaGeneral.AUTOMOTRIZ),
    TAPIZADO_AUTOMOTRIZ("Tapizado automotriz", CategoriaGeneral.AUTOMOTRIZ),

    // Otros
    OTROS("Otros", CategoriaGeneral.OTROS);

    companion object {
        fun deGeneral(general: CategoriaGeneral): List<Categoria> =
            entries.filter { it.general == general }
    }
}