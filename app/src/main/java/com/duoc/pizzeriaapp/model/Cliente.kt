package com.duoc.pizzeriaapp.model
data class Cliente(
    val id: Int,
    var nombre: String,
    var telefono: String,
    var direccion: String,
    var preferencias: String
)