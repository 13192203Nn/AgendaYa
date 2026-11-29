package com.example.agendaya.repository

import android.util.Base64
import com.example.agendaya.model.Cita
import com.example.agendaya.model.Servicio
import com.example.agendaya.model.Usuario
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

class AgendaRepository {

    private val db = FirebaseFirestore.getInstance()

    // Reserva atómica con Firestore Transactions para evitar solapamientos (double-booking)
    fun reservarCitaAtomica(
        cita: Cita,
        onSuccess: (Cita) -> Unit,
        onError: (String) -> Unit
    ) {
        val citaRef = db.collection("citas").document()
        val citaConId = cita.copy(id = citaRef.id)

        val slotKey = "${cita.proveedor_id}_${cita.fecha_hora}"
        val slotLockRef = db.collection("slots_ocupados").document(slotKey)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(slotLockRef)
            if (snapshot.exists()) {
                throw FirebaseFirestoreException(
                    "Este horario ya fue reservado por otro cliente.",
                    FirebaseFirestoreException.Code.ABORTED
                )
            }

            val lockData = hashMapOf(
                "cita_id" to citaConId.id,
                "proveedor_id" to cita.proveedor_id,
                "fecha_hora" to cita.fecha_hora
            )
            transaction.set(slotLockRef, lockData)
            transaction.set(citaRef, citaConId)
            citaConId
        }.addOnSuccessListener { citaGuardada ->
            onSuccess(citaGuardada)
        }.addOnFailureListener { e ->
            onError(e.message ?: "Error al reservar la cita")
        }
    }

    // Procesa la foto como cadena Base64 para guardarla en comprobante_url sin Firebase Storage
    fun subirComprobante(
        imageBytes: ByteArray,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val base64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
            onSuccess("data:image/jpeg;base64,$base64")
        } catch (e: Exception) {
            onError(e.message ?: "Error al procesar la imagen")
        }
    }

    fun obtenerServicios(onResult: (List<Servicio>) -> Unit) {
        db.collection("servicios").get()
            .addOnSuccessListener { result ->
                onResult(result.toObjects(Servicio::class.java))
            }
    }

    fun crearServicio(servicio: Servicio, onComplete: (Boolean) -> Unit) {
        val docRef = db.collection("servicios").document()
        val nuevo = servicio.copy(id = docRef.id)
        docRef.set(nuevo).addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun obtenerServiciosPorProveedor(proveedorId: String, onResult: (List<Servicio>) -> Unit) {
        db.collection("servicios")
            .whereEqualTo("proveedor_id", proveedorId)
            .get()
            .addOnSuccessListener { result ->
                onResult(result.toObjects(Servicio::class.java))
            }
    }

    fun eliminarServicio(servicioId: String, onComplete: (Boolean) -> Unit) {
        db.collection("servicios").document(servicioId)
            .delete()
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun obtenerCitasProveedor(proveedorId: String, onResult: (List<Cita>) -> Unit) {
        db.collection("citas")
            .whereEqualTo("proveedor_id", proveedorId)
            .get()
            .addOnSuccessListener { result ->
                onResult(result.toObjects(Cita::class.java))
            }
    }

    fun actualizarEstatusCita(cita: Cita, nuevoEstatus: String, onComplete: (Boolean) -> Unit) {
        db.collection("citas").document(cita.id)
            .update("estatus", nuevoEstatus)
            .addOnSuccessListener {
                if (nuevoEstatus == "cancelada") {
                    val slotKey = "${cita.proveedor_id}_${cita.fecha_hora}"
                    db.collection("slots_ocupados").document(slotKey).delete()
                }
                onComplete(true)
            }
            .addOnFailureListener { onComplete(false) }
    }

    fun obtenerUsuario(uid: String, onResult: (Usuario?) -> Unit) {
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                onResult(doc.toObject(Usuario::class.java))
            }
    }

    fun obtenerCitasCliente(clienteId: String, onResult: (List<Cita>) -> Unit) {
        db.collection("citas")
            .whereEqualTo("cliente_id", clienteId)
            .get()
            .addOnSuccessListener { result ->
                onResult(result.toObjects(Cita::class.java))
            }
    }

    fun obtenerServicioPorId(servicioId: String, onResult: (Servicio?) -> Unit) {
        if (servicioId.isEmpty()) {
            onResult(null)
            return
        }
        db.collection("servicios").document(servicioId).get()
            .addOnSuccessListener { doc ->
                onResult(doc.toObject(Servicio::class.java))
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}