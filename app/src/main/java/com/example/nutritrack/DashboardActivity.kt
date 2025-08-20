package com.example.nutritrack

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // Inicializar vistas
        tvWelcome = findViewById(R.id.tvWelcome)
        val btnNuevaEntrada = findViewById<Button>(R.id.btnNuevaEntrada)
        val btnHistorial = findViewById<Button>(R.id.btnHistorial)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        // Obtener UID del usuario actual
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val database = FirebaseDatabase.getInstance()
        val userRef = database.getReference("users").child(userId!!)

        // Consultar nombre del usuario y mostrar en el saludo
        userRef.child("name").get().addOnSuccessListener { snapshot ->
            val name = snapshot.value.toString()
            tvWelcome.text = "Bienvenido, $name"
        }.addOnFailureListener {
            tvWelcome.text = "Bienvenido"
        }

        // Botón Nueva Entrada
        btnNuevaEntrada.setOnClickListener {
            val intent = Intent(this, NuevaEntradaActivity::class.java)
            startActivity(intent)
        }

        // Botón Historial
        btnHistorial.setOnClickListener {
            val intent = Intent(this, HistorialActivity::class.java)
            startActivity(intent)
        }

        // Botón Cerrar Sesión
        btnCerrarSesion.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}
