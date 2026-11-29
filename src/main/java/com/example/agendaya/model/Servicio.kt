package com.example.agendaya.model

import java.io.Serializable

data class Servicio(
    val id: String = "",
    val proveedor_id: String = "",
    val titulo: String = "",
    val duracion_minutos: Int = 30,
    val precio: Double = 0.0,
    val descripcion: String = "",
    val horario_atencion: String = "09:00 - 18:00",
    val latitud: Double = 20.5888,
    val longitud: Double = -100.3899
) : Serializable