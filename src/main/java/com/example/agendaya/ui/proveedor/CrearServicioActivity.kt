package com.example.agendaya.ui.proveedor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.agendaya.databinding.ActivityCrearServicioBinding
import com.example.agendaya.model.Servicio
import com.example.agendaya.repository.AgendaRepository
import com.example.agendaya.ui.auth.LoginActivity
import com.example.agendaya.utils.InsetsHelper
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.util.Locale

class CrearServicioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCrearServicioBinding
    private val repo = AgendaRepository()
    private val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private val db = FirebaseFirestore.getInstance()

    private var latitudSeleccionada = 20.5888
    private var longitudSeleccionada = -100.3899
    private lateinit var marcadorLocal: Marker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val osmConfig = Configuration.getInstance()
        osmConfig.userAgentValue = "AgendaYaMovil/1.0 (ProyectoAcademico)"
        osmConfig.osmdroidBasePath = cacheDir
        osmConfig.osmdroidTileCache = File(cacheDir, "tiles")

        binding = ActivityCrearServicioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsHelper.aplicarMargenSistema(binding.root)

        configurarMapaSelector()

        // Precargar horario y ubicación previa del prestador si ya existían
        repo.obtenerUsuario(uid) { usuario ->
            if (usuario != null) {
                binding.etHorarioAtencion.setText(usuario.horario_atencion)
                actualizarPinEnMapa(GeoPoint(usuario.latitud, usuario.longitud), centrar = true)
            }
        }

        binding.btnVolverCrear.setOnClickListener {
            finish()
        }

        binding.btnSalirCrear.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        binding.btnUbicacionActual.setOnClickListener {
            obtenerUbicacionGpsActual()
        }

        binding.btnGuardarServicio.setOnClickListener {
            publicarServicio()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun configurarMapaSelector() {
        binding.mapSelector.setTileSource(TileSourceFactory.MAPNIK)
        binding.mapSelector.setMultiTouchControls(true)

        // Evita que el ScrollView robe el gesto al arrastrar el mapa con el dedo
        binding.mapSelector.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                    view.parent.requestDisallowInterceptTouchEvent(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    view.parent.requestDisallowInterceptTouchEvent(false)
            }
            false
        }

        val puntoInicial = GeoPoint(latitudSeleccionada, longitudSeleccionada)
        binding.mapSelector.controller.setZoom(15.0)
        binding.mapSelector.controller.setCenter(puntoInicial)

        marcadorLocal = Marker(binding.mapSelector).apply {
            position = puntoInicial
            title = "Ubicación del local"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        binding.mapSelector.overlays.add(marcadorLocal)

        // Detectar toque en cualquier sitio del mapa para mover el pin
        val receptorToques = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                actualizarPinEnMapa(p, centrar = false)
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean {
                actualizarPinEnMapa(p, centrar = false)
                return true
            }
        }
        binding.mapSelector.overlays.add(MapEventsOverlay(receptorToques))
        actualizarTextoCoordenadas()
    }

    private fun actualizarPinEnMapa(punto: GeoPoint, centrar: Boolean) {
        latitudSeleccionada = punto.latitude
        longitudSeleccionada = punto.longitude
        marcadorLocal.position = punto
        if (centrar) {
            binding.mapSelector.controller.animateTo(punto)
        }
        binding.mapSelector.invalidate()
        actualizarTextoCoordenadas()
    }

    private fun actualizarTextoCoordenadas() {
        binding.tvCoordenadasSeleccionadas.text = String.format(
            Locale.getDefault(),
            "Ubicación fijada: %.5f, %.5f",
            latitudSeleccionada,
            longitudSeleccionada
        )
    }

    private fun obtenerUbicacionGpsActual() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 101
            )
            return
        }

        LocationServices.getFusedLocationProviderClient(this).lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    actualizarPinEnMapa(GeoPoint(loc.latitude, loc.longitude), centrar = true)
                    Toast.makeText(this, "Ubicación GPS actual aplicada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        this,
                        "No se pudo obtener GPS. Activa la ubicación o toca un punto en el mapa.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun publicarServicio() {
        val titulo = binding.etTituloServicio.text.toString().trim()
        val duracion = binding.etDuracion.text.toString().toIntOrNull() ?: 30
        val precio = binding.etPrecio.text.toString().toDoubleOrNull() ?: 0.0
        val desc = binding.etDescripcion.text.toString().trim()
        val horario = binding.etHorarioAtencion.text.toString().trim().ifEmpty { "09:00 - 18:00" }

        if (titulo.isEmpty()) {
            Toast.makeText(this, "Ingresa un título para el servicio", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnGuardarServicio.isEnabled = false

        val servicio = Servicio(
            proveedor_id = uid,
            titulo = titulo,
            duracion_minutos = duracion,
            precio = precio,
            descripcion = desc,
            horario_atencion = horario,
            latitud = latitudSeleccionada,
            longitud = longitudSeleccionada
        )

        repo.crearServicio(servicio) { ok ->
            if (ok) {
                // Sincronizar también el horario y ubicación en el perfil del prestador
                val updates = hashMapOf<String, Any>(
                    "horario_atencion" to horario,
                    "latitud" to latitudSeleccionada,
                    "longitud" to longitudSeleccionada
                )
                db.collection("usuarios").document(uid).update(updates)

                Toast.makeText(this, "Servicio, horario y ubicación publicados", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                binding.btnGuardarServicio.isEnabled = true
                Toast.makeText(this, "Error al publicar el servicio", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.mapSelector.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapSelector.onPause()
    }
}