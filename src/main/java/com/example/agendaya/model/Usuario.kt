package com.example.agendaya.model
data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val email: String = "",
    val rol: String = "cliente", // "cliente" o "proveedor"
    val horario_atencion: String = "09:00 - 18:00",
    val latitud: Double = 20.5888,
    val longitud: Double = -100.3899
)