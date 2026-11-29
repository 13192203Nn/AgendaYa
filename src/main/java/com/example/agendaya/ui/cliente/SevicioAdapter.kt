package com.example.agendaya.ui.cliente

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agendaya.databinding.ItemServicioBinding
import com.example.agendaya.model.Servicio

class ServicioAdapter(
    private var servicios: List<Servicio>,
    private val onAgendarClick: (Servicio) -> Unit,
    private val onMapaClick: (Servicio) -> Unit
) : RecyclerView.Adapter<ServicioAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemServicioBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemServicioBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val servicio = servicios[position]
        holder.binding.tvTituloServicio.text = servicio.titulo
        holder.binding.tvDetalleServicio.text =
            "Duración: ${servicio.duracion_minutos} min  |  Precio: $${servicio.precio}"
        holder.binding.tvDescServicio.text = servicio.descripcion

        holder.binding.btnAgendar.setOnClickListener { onAgendarClick(servicio) }
        holder.binding.btnVerMapa.setOnClickListener { onMapaClick(servicio) }
    }

    override fun getItemCount(): Int = servicios.size

    fun actualizar(nuevos: List<Servicio>) {
        servicios = nuevos
        notifyDataSetChanged()
    }
}