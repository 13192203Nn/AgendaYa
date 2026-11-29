package com.example.agendaya.model
data class Cita(
    val id: String = "",
    val cliente_id: String = "",
    val proveedor_id: String = "",
    val servicio_id: String = "",
    val fecha_hora: Long = 0L,
    val estatus: String = "pendiente", // pendiente / confirmada / cancelada / completada
    val comprobante_url: String = ""
)