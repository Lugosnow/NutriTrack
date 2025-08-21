package com.example.nutritrack

import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EntradaAdapter(
    private val lista: MutableList<Entrada>,
    private val context: android.content.Context
) : RecyclerView.Adapter<EntradaAdapter.EntradaViewHolder>() {

    class EntradaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        val tvPeso: TextView = itemView.findViewById(R.id.tvPeso)
        val tvImc: TextView = itemView.findViewById(R.id.tvImc)
        val tvNotas: TextView = itemView.findViewById(R.id.tvNotas)
        val btnEditar: ImageButton = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntradaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_entrada, parent, false)
        return EntradaViewHolder(view)
    }

    override fun onBindViewHolder(holder: EntradaViewHolder, position: Int) {
        val entrada = lista[position]

        holder.tvFecha.text = entrada.fecha
        holder.tvPeso.text = "Peso: ${entrada.peso} kg"
        holder.tvImc.text = "IMC: ${entrada.imc}"
        holder.tvNotas.text = "Notas: ${entrada.notas}"

        // Configurar botón editar
        holder.btnEditar.setOnClickListener {
            val intent = Intent(context, NuevaEntradaActivity::class.java)
            intent.putExtra("entrada_id", entrada.id)
            intent.putExtra("entrada_fecha", entrada.fecha)
            intent.putExtra("entrada_peso", entrada.peso)
            intent.putExtra("entrada_imc", entrada.imc)
            intent.putExtra("entrada_notas", entrada.notas)
            intent.putExtra("modo_edicion", true)
            context.startActivity(intent)
        }

        // Configurar botón eliminar
        holder.btnEliminar.setOnClickListener {
            mostrarDialogoEliminar(entrada, position)
        }
    }

    private fun mostrarDialogoEliminar(entrada: Entrada, position: Int) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Eliminar entrada")
        builder.setMessage("¿Estás seguro de que deseas eliminar esta entrada del ${entrada.fecha}?")

        builder.setPositiveButton("Eliminar") { _, _ ->
            eliminarEntrada(entrada, position)
        }

        builder.setNegativeButton("Cancelar") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }

    private fun eliminarEntrada(entrada: Entrada, position: Int) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val database = FirebaseDatabase.getInstance().reference

            database.child("users").child(userId).child("entradas").child(entrada.id)
                .removeValue()
                .addOnSuccessListener {
                    lista.removeAt(position)
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, lista.size)
                    Toast.makeText(context, "Entrada eliminada", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Error al eliminar la entrada", Toast.LENGTH_SHORT).show()
                }
        }
    }

    override fun getItemCount(): Int = lista.size
}