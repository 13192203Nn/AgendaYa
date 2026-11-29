package com.example.agendaya.ui.cliente

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agendaya.databinding.ActivityClienteHomeBinding
import com.example.agendaya.repository.AgendaRepository
import com.example.agendaya.ui.auth.LoginActivity
import com.example.agendaya.utils.InsetsHelper
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth

class ClienteHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClienteHomeBinding
    private val repo = AgendaRepository()
    private val clienteId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private lateinit var serviciosAdapter: ServicioAdapter
    private lateinit var citasAdapter: CitaClienteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClienteHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsHelper.aplicarMargenSistema(binding.root)

        solicitarPermisosNativos()

        binding.btnCerrarSesionCliente.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        serviciosAdapter = ServicioAdapter(
            servicios = emptyList(),
            onAgendarClick = { servicio ->
                val intent = Intent(this, ReservarCitaActivity::class.java)
                intent.putExtra("servicio", servicio)
                startActivity(intent)
            },
            onMapaClick = { servicio ->
                val intent = Intent(this, MapaRutaActivity::class.java)
                intent.putExtra("proveedor_id", servicio.proveedor_id)
                intent.putExtra("latitud", servicio.latitud)
                intent.putExtra("longitud", servicio.longitud)
                startActivity(intent)
            }
        )

        binding.rvServicios.layoutManager = LinearLayoutManager(this)
        binding.rvServicios.adapter = serviciosAdapter

        citasAdapter = CitaClienteAdapter(
            citas = emptyList(),
            onCancelarClick = { cita ->
                repo.actualizarEstatusCita(cita, "cancelada") { ok ->
                    if (ok) {
                        Toast.makeText(this, "Cita cancelada correctamente", Toast.LENGTH_SHORT).show()
                        cargarCitasCliente()
                    } else {
                        Toast.makeText(this, "Error al cancelar la cita", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onReagendarClick = { cita ->
                repo.obtenerServicioPorId(cita.servicio_id) { servicio ->
                    if (servicio != null) {
                        val intent = Intent(this, ReservarCitaActivity::class.java)
                        intent.putExtra("servicio", servicio)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "No se encontró la información del servicio", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )

        binding.rvCitasCliente.layoutManager = LinearLayoutManager(this)
        binding.rvCitasCliente.adapter = citasAdapter

        binding.tabLayoutCliente.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.layoutTabServiciosCliente.visibility = View.VISIBLE
                        binding.layoutTabCitasCliente.visibility = View.GONE
                    }
                    1 -> {
                        binding.layoutTabServiciosCliente.visibility = View.GONE
                        binding.layoutTabCitasCliente.visibility = View.VISIBLE
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        cargarServicios()
        cargarCitasCliente()
    }

    override fun onResume() {
        super.onResume()
        cargarServicios()
        cargarCitasCliente()
    }

    private fun cargarServicios() {
        repo.obtenerServicios { lista ->
            serviciosAdapter.actualizar(lista)
        }
    }

    private fun cargarCitasCliente() {
        if (clienteId.isNotEmpty()) {
            repo.obtenerCitasCliente(clienteId) { lista ->
                citasAdapter.actualizar(lista)
                if (lista.isEmpty()) {
                    binding.tvSinCitasCliente.visibility = View.VISIBLE
                } else {
                    binding.tvSinCitasCliente.visibility = View.GONE
                }
            }
        }
    }

    private fun solicitarPermisosNativos() {
        val permisos = mutableListOf(
            Manifest.permission.READ_CALENDAR,
            Manifest.permission.WRITE_CALENDAR,
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisos.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityCompat.requestPermissions(this, permisos.toTypedArray(), 200)
    }
}
