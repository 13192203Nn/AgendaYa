package com.example.agendaya.ui.cliente

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.agendaya.databinding.ActivityReservarCitaBinding
import com.example.agendaya.model.Cita
import com.example.agendaya.model.Servicio
import com.example.agendaya.repository.AgendaRepository
import com.example.agendaya.utils.CalendarHelper
import com.example.agendaya.utils.InsetsHelper
import com.example.agendaya.utils.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReservarCitaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReservarCitaBinding
    private val repo = AgendaRepository()
    private val clienteId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private lateinit var servicio: Servicio

    private var fechaHoraSeleccionadaMillis: Long = 0L
    private var fotoBytes: ByteArray? = null

    private val camaraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            binding.ivComprobante.visibility = View.VISIBLE
            binding.ivComprobante.setImageBitmap(bitmap)

            val escalada = Bitmap.createScaledBitmap(bitmap, 400, 400, true)
            val baos = ByteArrayOutputStream()
            escalada.compress(Bitmap.CompressFormat.JPEG, 60, baos)
            fotoBytes = baos.toByteArray()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReservarCitaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsHelper.aplicarMargenSistema(binding.root)

        @Suppress("DEPRECATION")
        servicio = intent.getSerializableExtra("servicio") as Servicio

        binding.tvServicioSeleccionado.text = servicio.titulo

        repo.obtenerUsuario(servicio.proveedor_id) { proveedor ->
            binding.tvHorarioProveedor.text =
                "Atención: ${proveedor?.horario_atencion ?: "09:00 - 18:00"}"
        }

        binding.btnElegirFechaHora.setOnClickListener {
            mostrarSelectorFechaHora()
        }

        binding.btnTomarFoto.setOnClickListener {
            camaraLauncher.launch(null)
        }

        binding.btnConfirmarCita.setOnClickListener {
            procesarReserva()
        }
    }

    private fun mostrarSelectorFechaHora() {
        val cal = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            TimePickerDialog(this, { _, hour, minute ->
                cal.set(year, month, day, hour, minute, 0)
                cal.set(Calendar.MILLISECOND, 0)
                fechaHoraSeleccionadaMillis = cal.timeInMillis

                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                binding.tvFechaSeleccionada.text = "Fecha elegida: ${sdf.format(cal.time)}"
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun procesarReserva() {
        if (fechaHoraSeleccionadaMillis == 0L) {
            Toast.makeText(this, "Selecciona fecha y hora primero", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnConfirmarCita.isEnabled = false

        val bytes = fotoBytes
        if (bytes != null) {
            repo.subirComprobante(
                imageBytes = bytes,
                onSuccess = { urlBase64 -> ejecutarTransaccionYHardware(urlBase64) },
                onError = { err ->
                    binding.btnConfirmarCita.isEnabled = true
                    Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            ejecutarTransaccionYHardware("")
        }
    }

    private fun ejecutarTransaccionYHardware(comprobanteUrl: String) {
        val nuevaCita = Cita(
            cliente_id = clienteId,
            proveedor_id = servicio.proveedor_id,
            servicio_id = servicio.id,
            fecha_hora = fechaHoraSeleccionadaMillis,
            estatus = "pendiente",
            comprobante_url = comprobanteUrl
        )

        repo.reservarCitaAtomica(
            cita = nuevaCita,
            onSuccess = { citaGuardada ->
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val horaTexto = sdf.format(fechaHoraSeleccionadaMillis)

                CalendarHelper.insertarEventoCalendario(
                    context = this,
                    titulo = servicio.titulo,
                    descripcion = servicio.descripcion,
                    inicioMillis = fechaHoraSeleccionadaMillis,
                    duracionMinutos = servicio.duracion_minutos
                )

                NotificationHelper.programarRecordatorio(
                    context = this,
                    citaId = citaGuardada.id,
                    tituloServicio = servicio.titulo,
                    horaLegible = horaTexto,
                    fechaHoraCitaMillis = fechaHoraSeleccionadaMillis
                )

                Toast.makeText(this, "¡Cita registrada! Estado: PENDIENTE de confirmación por el local.", Toast.LENGTH_LONG).show()
                finish()
            },
            onError = { mensajeError ->
                binding.btnConfirmarCita.isEnabled = true
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        )
    }
}