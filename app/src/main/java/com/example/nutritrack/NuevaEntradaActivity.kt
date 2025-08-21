package com.example.nutritrack

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class NuevaEntradaActivity : AppCompatActivity() {

    private lateinit var inputDate: EditText
    private lateinit var inputWeight: EditText
    private lateinit var inputImc: EditText
    private lateinit var inputNote: EditText
    private lateinit var btnGuardarEntrada: Button
    private lateinit var btnAtras: ImageButton
    private lateinit var tvTitulo: TextView

    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    private var alturaUsuario: Double = 0.0

    // Variables para modo edición
    private var modoEdicion = false
    private var entradaId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_entrada)

        // Inicializar vistas
        inputDate = findViewById(R.id.inputDate)
        inputWeight = findViewById(R.id.inputWeight)
        inputImc = findViewById(R.id.inputImc)
        inputNote = findViewById(R.id.inputNote)
        btnGuardarEntrada = findViewById(R.id.btnGuardarEntrada)
        btnAtras = findViewById(R.id.btnAtras)
        tvTitulo = findViewById(R.id.tvTituloNuevaEntrada)

        auth = FirebaseAuth.getInstance()

        // Verificar si es modo edición
        verificarModoEdicion()

        // Cargar estatura del usuario desde Firebase
        val userId = auth.currentUser?.uid
        if (userId != null) {
            database.child("users").child(userId).child("height").get()
                .addOnSuccessListener { snapshot ->
                    val heightStr = snapshot.value?.toString()
                    if (!heightStr.isNullOrEmpty()) {
                        alturaUsuario = heightStr.toDouble()
                    }
                }
        }

        // Calcular IMC automáticamente al escribir el peso
        inputWeight.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val pesoStr = s.toString()
                if (pesoStr.isNotEmpty() && alturaUsuario > 0) {
                    val peso = pesoStr.toDouble()
                    val imc = peso / (alturaUsuario * alturaUsuario)
                    inputImc.setText(String.format("%.2f", imc))
                } else {
                    inputImc.setText("")
                }
            }
        })

        // Configurar DatePicker
        inputDate.setOnClickListener { mostrarDatePicker() }

        // Botón guardar
        btnGuardarEntrada.setOnClickListener {
            if (modoEdicion) {
                actualizarEntrada()
            } else {
                guardarEntrada()
            }
        }

        // Botón atrás
        btnAtras.setOnClickListener { finish() }
    }

    private fun verificarModoEdicion() {
        val extras = intent.extras
        if (extras != null && extras.getBoolean("modo_edicion", false)) {
            modoEdicion = true
            entradaId = extras.getString("entrada_id", "")

            // Cambiar título y texto del botón
            tvTitulo.text = "Editar entrada"
            btnGuardarEntrada.text = "Actualizar"

            // Cargar los datos existentes
            inputDate.setText(extras.getString("entrada_fecha", ""))
            inputWeight.setText(extras.getString("entrada_peso", ""))
            inputImc.setText(extras.getString("entrada_imc", ""))
            inputNote.setText(extras.getString("entrada_notas", ""))
        }
    }

    private fun mostrarDatePicker() {
        val calendario = Calendar.getInstance()
        val año = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val fechaSeleccionada = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                inputDate.setText(fechaSeleccionada)
            },
            año, mes, dia
        )
        datePicker.show()
    }

    private fun guardarEntrada() {
        val fecha = inputDate.text.toString().trim()
        val peso = inputWeight.text.toString().trim()
        val imc = inputImc.text.toString().trim()
        val notas = inputNote.text.toString().trim()

        if (fecha.isEmpty() || peso.isEmpty() || imc.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val entrada = Entrada("", fecha, peso, imc, notas)
        val userId = auth.currentUser?.uid

        if (userId != null) {
            val entradaRef = database.child("users").child(userId).child("entradas").push()
            val entradaId = entradaRef.key

            if (entradaId != null) {
                entrada.id = entradaId
                entradaRef.setValue(entrada)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Entrada guardada", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                    }
            }
        } else {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun actualizarEntrada() {
        val fecha = inputDate.text.toString().trim()
        val peso = inputWeight.text.toString().trim()
        val imc = inputImc.text.toString().trim()
        val notas = inputNote.text.toString().trim()

        if (fecha.isEmpty() || peso.isEmpty() || imc.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val entrada = Entrada(entradaId, fecha, peso, imc, notas)
        val userId = auth.currentUser?.uid

        if (userId != null && entradaId.isNotEmpty()) {
            database.child("users").child(userId).child("entradas").child(entradaId)
                .setValue(entrada)
                .addOnSuccessListener {
                    Toast.makeText(this, "Entrada actualizada", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Error: No se puede actualizar la entrada", Toast.LENGTH_SHORT).show()
        }
    }
}