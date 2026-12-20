package com.duoc.pizzeriaapp.model
data class Usuario(
    val email: String,
    var password: String,
    val rol: String, // "ADMIN" o "CLIENTE"
    val nombre: String
)