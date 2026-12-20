package com.duoc.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.duoc.pizzeriaapp.data.PizzeriaRepository
import com.duoc.pizzeriaapp.model.Actividad
import com.duoc.pizzeriaapp.model.EstadoPedido
import com.duoc.pizzeriaapp.model.Pedido

class PedidoViewModel : ViewModel() {
    private val _pedidos = MutableLiveData<List<com.duoc.pizzeriaapp.model.Pedido>>()
    val pedidos: LiveData<List<com.duoc.pizzeriaapp.model.Pedido>> = _pedidos

    private val _pedidoActualizado = MutableLiveData<com.duoc.pizzeriaapp.model.Pedido?>()
    val pedidoActualizado: LiveData<com.duoc.pizzeriaapp.model.Pedido?> = _pedidoActualizado

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private var estadoFiltro: com.duoc.pizzeriaapp.model.EstadoPedido? = null
    private var recientesPrimero = true

    init { cargarPedidos() }

    fun cargarPedidos(estado: com.duoc.pizzeriaapp.model.EstadoPedido? = estadoFiltro, desc: Boolean = recientesPrimero) {
        estadoFiltro = estado
        recientesPrimero = desc
        val lista = PizzeriaRepository.pedidos.filter { estado == null || it.estado == estado }
        _pedidos.value = if (desc) lista.sortedByDescending { it.id } else lista.sortedBy { it.id }
    }

    fun crearPedido(
        clienteNombre: String, tipoPizza: String, ingredientes: String,
        tamano: String, preferencias: String, repartidor: String
    ) {
        try {
            val email = if (clienteNombre.equals("Ana Pérez", true)) "cliente@pizzeria.cl" else "cliente@pizzeria.cl"
            PizzeriaRepository.agregarPedido(clienteNombre, email, tipoPizza, ingredientes, tamano, preferencias, repartidor)
            _mensaje.value = "Pedido registrado"
            cargarPedidos()
        } catch (e: Exception) {
            _mensaje.value = "Error: ${e.message}"
        }
    }

    fun avanzarEstado(id: Int) {
        try {
            val actualizado = PizzeriaRepository.avanzarEstadoPedido(id)
            _pedidoActualizado.value = actualizado
            _mensaje.value = "Pedido #${actualizado.id}: ${actualizado.estado.etiqueta}"
            cargarPedidos()
        } catch (e: Exception) {
            _mensaje.value = "Error: ${e.message}"
        }
    }

    fun cambiarRepartidor(id: Int, repartidor: String) {
        try {
            PizzeriaRepository.cambiarRepartidor(id, repartidor)
            _mensaje.value = "Repartidor actualizado a $repartidor"
            cargarPedidos()
        } catch (e: Exception) {
            _mensaje.value = "Error: ${e.message}"
        }
    }

    fun eliminarPedido(id: Int) {
        try {
            PizzeriaRepository.eliminarPedido(id)
            _mensaje.value = "Pedido #$id eliminado"
            cargarPedidos()
        } catch (e: Exception) {
            _mensaje.value = "Error: ${e.message}"
        }
    }

    fun obtenerHistorial(email: String? = null): List<com.duoc.pizzeriaapp.model.Actividad> =
        if (email == null) PizzeriaRepository.actividades
        else PizzeriaRepository.actividades.filter { it.usuarioEmail == email }

    fun obtenerPedidosDeCliente(email: String): List<com.duoc.pizzeriaapp.model.Pedido> =
        PizzeriaRepository.pedidos.filter { it.clienteEmail == email }
}