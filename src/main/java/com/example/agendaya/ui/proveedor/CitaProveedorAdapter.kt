package com.example.agendaya.ui.proveedor

import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.agendaya.databinding.ItemCitaProveedorBinding
import com.example.agendaya.model.Cita
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CitaProveedorAdapter(
    private var citas: List<Cita>,
    private val onCambioEstatus: (Cita, String) -> Unit
) : RecyclerView.Adapter<CitaProveedorAdapter.ViewHolder>() {

    private val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    inner class ViewHolder(val binding: ItemCitaProveedorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCitaProveedorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val cita = citas[position]
        holder.binding.tvFechaCita.text = "Fecha: ${sdf.format(Date(cita.fecha_hora))}"
        holder.binding.tvEstatusCita.text = "Estatus actual: ${cita.estatus.uppercase()}"

        if (cita.comprobante_url.startsWith("data:image")) {
            holder.binding.tvComprobante.text = "Comprobante adjunto: Toca aquí para ver"
            holder.binding.tvComprobante.setOnClickListener {
                val base64Limpio = cita.comprobante_url.substringAfter(",")
                val bytes = Base64.decode(base64Limpio, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

                val imageView = ImageView(holder.itemView.context).apply {
                    setImageBitmap(bitmap)
                    adjustViewBounds = true
                    setPadding(24, 24, 24, 24)
                }
                AlertDialog.Builder(holder.itemView.context)
                    .setTitle("Comprobante / Foto Diagnóstica")
                    .setView(imageView)
                    .setPositiveButton("Cerrar", null)
                    .show()
            }
        } else {
            holder.binding.tvComprobante.text = "Sin comprobante adjunto"
            holder.binding.tvComprobante.setOnClickListener(null)
        }

        holder.binding.btnAprobar.setOnClickListener { onCambioEstatus(cita, "confirmada") }
        holder.binding.btnCompletar.setOnClickListener { onCambioEstatus(cita, "completada") }
        holder.binding.btnCancelar.setOnClickListener { onCambioEstatus(cita, "cancelada") }
    }

    override fun getItemCount(): Int = citas.size

    fun actualizar(nuevas: List<Cita>) {
        citas = nuevas
        notifyDataSetChanged()
    }
}
