package com.example.agendaya.ui.cliente

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agendaya.databinding.ItemCitaClienteBinding
import com.example.agendaya.model.Cita
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CitaClienteAdapter(
    private var citas: List<Cita>,
    private val onCancelarClick: (Cita) -> Unit,
    private val onReagendarClick: (Cita) -> Unit
) : RecyclerView.Adapter<CitaClienteAdapter.ViewHolder>() {

    private val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    inner class ViewHolder(val binding: ItemCitaClienteBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCitaClienteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val cita = citas[position]
        holder.binding.tvFechaCitaCliente.text = "Fecha de cita: ${sdf.format(Date(cita.fecha_hora))}"

        val estadoTexto = when (cita.estatus.lowercase()) {
            "pendiente" -> "PENDIENTE (Esperando confirmación del local)"
            "confirmada" -> "CONFIRMADA (¡Aceptada por el local!)"
            "completada" -> "COMPLETADA"
            "cancelada" -> "CANCELADA"
            else -> cita.estatus.uppercase()
        }
        holder.binding.tvEstatusCitaCliente.text = "Estatus actual: $estadoTexto"

        if (cita.estatus.lowercase() == "cancelada") {
            holder.binding.btnCancelarCitaCliente.visibility = View.GONE
        } else {
            holder.binding.btnCancelarCitaCliente.visibility = View.VISIBLE
            holder.binding.btnCancelarCitaCliente.setOnClickListener {
                onCancelarClick(cita)
            }
        }

        holder.binding.btnReagendarCitaCliente.setOnClickListener {
            onReagendarClick(cita)
        }
    }

    override fun getItemCount(): Int = citas.size

    fun actualizar(nuevas: List<Cita>) {
        citas = nuevas
        notifyDataSetChanged()
    }
}
