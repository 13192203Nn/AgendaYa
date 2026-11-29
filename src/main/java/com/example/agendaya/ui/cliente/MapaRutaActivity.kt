package com.example.agendaya.ui.cliente

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.agendaya.databinding.ActivityMapaRutaBinding
import com.example.agendaya.repository.AgendaRepository
import com.example.agendaya.utils.InsetsHelper
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

class MapaRutaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapaRutaBinding
    private val repo = AgendaRepository()
    private var destinoLocal = GeoPoint(20.5888, -100.3899)
    private var proveedorId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Identificador personalizado para evitar el bloqueo de OpenStreetMap
        val osmConfig = Configuration.getInstance()
        osmConfig.userAgentValue = "AgendaYaMovil/1.0 (ProyectoAcademico)"
        osmConfig.osmdroidBasePath = cacheDir
        osmConfig.osmdroidTileCache = File(cacheDir, "tiles")

        binding = ActivityMapaRutaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsHelper.aplicarMargenSistema(binding.root)

        proveedorId = intent.getStringExtra("proveedor_id") ?: ""

        configurarMapa()

        binding.btnIniciarRutaOptima.setOnClickListener {
            val gmmIntentUri = Uri.parse(
                "google.navigation:q=${destinoLocal.latitude},${destinoLocal.longitude}"
            )
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                setPackage("com.google.android.apps.maps")
            }
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val webUri = Uri.parse(
                    "https://www.google.com/maps/dir/?api=1&destination=${destinoLocal.latitude},${destinoLocal.longitude}"
                )
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            }
        }
    }

    private fun configurarMapa() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK)
        binding.mapView.setMultiTouchControls(true)

        val latIntent = intent.getDoubleExtra("latitud", 0.0)
        val lonIntent = intent.getDoubleExtra("longitud", 0.0)

        repo.obtenerUsuario(proveedorId) { proveedor ->
            destinoLocal = if (latIntent != 0.0 && lonIntent != 0.0) {
                GeoPoint(latIntent, lonIntent)
            } else if (proveedor != null) {
                GeoPoint(proveedor.latitud, proveedor.longitud)
            } else {
                GeoPoint(20.5888, -100.3899)
            }

            binding.mapView.controller.setZoom(15.0)
            binding.mapView.controller.setCenter(destinoLocal)

            val marcadorDestino = Marker(binding.mapView).apply {
                position = destinoLocal
                title = "Local del Prestador de Servicios"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            binding.mapView.overlays.add(marcadorDestino)

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            ) {
                LocationServices.getFusedLocationProviderClient(this).lastLocation
                    .addOnSuccessListener { miUbicacion ->
                        if (miUbicacion != null) {
                            val origen = GeoPoint(miUbicacion.latitude, miUbicacion.longitude)

                            val marcadorCliente = Marker(binding.mapView).apply {
                                position = origen
                                title = "Tu ubicación actual"
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            }
                            binding.mapView.overlays.add(marcadorCliente)

                            val lineaRuta = Polyline().apply {
                                setPoints(listOf(origen, destinoLocal))
                                outlinePaint.color = Color.BLUE
                                outlinePaint.strokeWidth = 10f
                            }
                            binding.mapView.overlays.add(lineaRuta)
                            binding.mapView.invalidate()
                        } else {
                            Toast.makeText(
                                this,
                                "Activa el GPS del dispositivo para trazar la ruta desde tu ubicación",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            }
            binding.mapView.invalidate()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }
}
