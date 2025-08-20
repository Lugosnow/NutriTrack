package com.example.nutritrack

// Usar var y valores por defecto ayuda a la deserialización de Firebase
data class Entrada(
    var fecha: String = "",
    var peso: String = "",
    var imc: String = "",
    var notas: String = ""
)
