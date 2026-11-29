package com.example.agendaya.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.agendaya.databinding.ActivityLoginBinding
import com.example.agendaya.model.Usuario
import com.example.agendaya.ui.cliente.ClienteHomeActivity
import com.example.agendaya.ui.proveedor.ProveedorHomeActivity
import com.example.agendaya.utils.InsetsHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsHelper.aplicarMargenSistema(binding.root)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completa correo y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { res -> redirigirPorRol(res.user!!.uid) }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }

        binding.btnRegistrar.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()
            val rol = if (binding.rbProveedor.isChecked) "proveedor" else "cliente"

            if (nombre.isEmpty() || email.isEmpty() || pass.length < 6) {
                Toast.makeText(this, "Ingresa nombre, correo y contraseña (6+ chars)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { res ->
                    val uid = res.user!!.uid
                    val usuario = Usuario(id = uid, nombre = nombre, email = email, rol = rol)
                    db.collection("usuarios").document(uid).set(usuario)
                        .addOnSuccessListener { redirigirPorRol(uid) }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun redirigirPorRol(uid: String) {
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                val rol = doc.getString("rol") ?: "cliente"
                if (rol == "proveedor") {
                    startActivity(Intent(this, ProveedorHomeActivity::class.java))
                } else {
                    startActivity(Intent(this, ClienteHomeActivity::class.java))
                }
                finish()
            }
    }
}