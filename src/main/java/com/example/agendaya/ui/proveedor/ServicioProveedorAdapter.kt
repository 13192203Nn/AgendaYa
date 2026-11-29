package com.example.agendaya.ui.proveedor

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agendaya.databinding.ItemServicioProveedorBinding
import com.example.agendaya.model.Servicio

class ServicioProveedorAdapter(
    private var servicios: List<Servicio>,
    private val onEliminarClick: (Servicio) -> Unit
) : RecyclerView.Adapter<ServicioProveedorAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemServicioProveedorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemServicioProveedorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val servicio = servicios[position]
        holder.binding.tvTituloServicioProv.text = servicio.titulo
        holder.binding.tvDetalleServicioProv.text =
            "Duración: ${servicio.duracion_minutos} min  |  Precio: $${servicio.precio}"
        holder.binding.tvDescServicioProv.text = servicio.descripcion

        holder.binding.btnEliminarServicio.setOnClickListener {
            onEliminarClick(servicio)
        }
    }

    override fun getItemCount(): Int = servicios.size

    fun actualizar(nuevos: List<Servicio>) {
        servicios = nuevos
        notifyDataSetChanged()
    }
}