package com.example.nutritrack

data class Entrada(
    var id: String = "", // Agregar ID para identificar la entrada en Firebase
    val fecha: String = "",
    val peso: String = "",
    val imc: String = "",
    val notas: String = ""
)