package com.example.nutritrack

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import android.widget.ImageButton
import com.google.firebase.database.*

class HistorialActivity : AppCompatActivity() {

    private lateinit var adapter: EntradaAdapter
    private val listaEntradas = mutableListOf<Entrada>()
    private lateinit var btnAtras: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        btnAtras = findViewById(R.id.btnAtras)
        btnAtras.setOnClickListener {
            finish()
        }

        val recycler = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerHistorial)
        recycler.layoutManager = LinearLayoutManager(this)

        // Pasar el contexto al adapter
        adapter = EntradaAdapter(listaEntradas, this)
        recycler.adapter = adapter

        cargarEntradas()
    }

    override fun onResume() {
        super.onResume()
        // Recargar las entradas cuando se regrese de la actividad de edición
        cargarEntradas()
    }

    private fun cargarEntradas() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance().getReference("users/$userId/entradas")

        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaEntradas.clear()

                for (entradaSnapshot in snapshot.children) {
                    val entrada = entradaSnapshot.getValue(Entrada::class.java)
                    if (entrada != null) {
                        // Asignar el ID de Firebase a la entrada
                        entrada.id = entradaSnapshot.key ?: ""
                        listaEntradas.add(entrada)
                    }
                }

                // Ordenar por fecha (más reciente primero)
                listaEntradas.sortByDescending { it.fecha }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Manejar error si es necesario
            }
        })
    }
}