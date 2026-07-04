package com.example.pc02cuadrado24101123.model

import com.google.firebase.Timestamp

data class Conversion(
    val uid: String = "",
    val fecha: Timestamp? = null,
    val monto: Double = 0.0,
    val monedaOrigen: String = "",
    val monedaDestino: String = "",
    val resultado: Double = 0.0
)
