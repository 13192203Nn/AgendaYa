package com.example.agendaya.ui.proveedor

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agendaya.databinding.ActivityProveedorHomeBinding
import com.example.agendaya.repository.AgendaRepository
import com.example.agendaya.ui.auth.LoginActivity
import com.example.agendaya.utils.InsetsHelper
import com.example.agendaya.utils.NotificationHelper
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth

class ProveedorHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProveedorHomeBinding
    private val repo = AgendaRepository()
    private val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private lateinit var citasAdapter: CitaProveedorAdapter
    private lateinit var serviciosAdapter: ServicioProveedorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProveedorHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsHelper.aplicarMargenSistema(binding.root)

        binding.btnVolverProveedor.setOnClickListener {
            if (binding.tabLayoutProveedor.selectedTabPosition != 0) {
                binding.tabLayoutProveedor.getTabAt(0)?.select()
            } else {
                FirebaseAuth.getInstance().signOut()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }

        binding.btnCerrarSesionProveedor.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.tabLayoutProveedor.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                binding.layoutTabServicios.visibility = if (tab.position == 0) View.VISIBLE else View.GONE
                binding.layoutTabCitas.visibility = if (tab.position == 1) View.VISIBLE else View.GONE
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        serviciosAdapter = ServicioProveedorAdapter(emptyList()) { servicio ->
            repo.eliminarServicio(servicio.id) { ok ->
                if (ok) {
                    Toast.makeText(this, "Servicio eliminado", Toast.LENGTH_SHORT).show()
                    cargarMisServicios()
                }
            }
        }
        binding.rvMisServicios.layoutManager = LinearLayoutManager(this)
        binding.rvMisServicios.adapter = serviciosAdapter

        binding.btnIrCrearServicio.setOnClickListener {
            startActivity(Intent(this, CrearServicioActivity::class.java))
        }

        citasAdapter = CitaProveedorAdapter(emptyList()) { cita, nuevoEstatus ->
            repo.actualizarEstatusCita(cita, nuevoEstatus) { ok ->
                if (ok) {
                    NotificationHelper.mostrarNotificacionEstatus(this, cita.id, nuevoEstatus)
                    Toast.makeText(this, "Cita marcada como $nuevoEstatus y cliente notificado", Toast.LENGTH_SHORT).show()
                    cargarCitas()
                }
            }
        }
        binding.rvCitasProveedor.layoutManager = LinearLayoutManager(this)
        binding.rvCitasProveedor.adapter = citasAdapter
    }

    override fun onResume() {
        super.onResume()
        cargarMisServicios()
        cargarCitas()
    }

    private fun cargarMisServicios() {
        repo.obtenerServiciosPorProveedor(uid) { lista ->
            serviciosAdapter.actualizar(lista)
            binding.tvSinServiciosProv.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun cargarCitas() {
        repo.obtenerCitasProveedor(uid) { lista ->
            citasAdapter.actualizar(lista)
            binding.tvSinCitasProv.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}