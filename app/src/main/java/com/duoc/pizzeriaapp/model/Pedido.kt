package com.duoc.pizzeriaapp.model
enum class EstadoPedido(val etiqueta: String) {
    EN_PREPARACION("En preparación"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado")
}

data class Pedido(
    val id: Int,
    val clienteNombre: String,
    val clienteEmail: String,
    val tipoPizza: String,
    val ingredientes: String,
    val tamano: String,
    val preferenciasEntrega: String,
    var repartidor: String,
    var estado: com.duoc.pizzeriaapp.model.EstadoPedido = _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.EN_PREPARACION
)