package com.example.nutritrack

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nutritrack.Entrada


class EntradaAdapter(private val lista: List<Entrada>) :
    RecyclerView.Adapter<EntradaAdapter.EntradaViewHolder>() {

    class EntradaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        val tvPeso: TextView = itemView.findViewById(R.id.tvPeso)
        val tvImc: TextView = itemView.findViewById(R.id.tvImc)
        val tvNotas: TextView = itemView.findViewById(R.id.tvNotas)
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
    }

    override fun getItemCount(): Int = lista.size
}
