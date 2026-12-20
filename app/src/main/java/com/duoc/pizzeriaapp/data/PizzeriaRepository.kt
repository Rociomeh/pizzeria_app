package com.duoc.pizzeriaapp.data

import com.duoc.pizzeriaapp.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PizzeriaRepository {

    val repartidores = listOf("Carlos Ruiz", "María Soto", "Pedro Díaz")

    val usuarios: MutableMap<String, Usuario> = mutableMapOf(
        "admin@pizzeria.cl" to Usuario(
            "admin@pizzeria.cl",
            "1234",
            "ADMIN",
            "Administrador"
        ),
        "cliente@pizzeria.cl" to Usuario(
            "cliente@pizzeria.cl",
            "1234",
            "CLIENTE",
            "Ana Pérez"
        )
    )

    val clientes: MutableList<Cliente> = mutableListOf(
        Cliente(
            1,
            "Ana Pérez",
            "912345678",
            "Av. Providencia 123",
            "Masa delgada"
        ),
        Cliente(
            2,
            "Luis Gómez",
            "987654321",
            "Irarrázaval 456",
            "Sin cebolla"
        )
    )

    val pedidos: MutableList<Pedido> = mutableListOf(
        Pedido(
            1,
            "Ana Pérez",
            "cliente@pizzeria.cl",
            "Pepperoni",
            "Queso, Pepperoni",
            "Familiar",
            "Tocar timbre",
            "Carlos Ruiz",
            EstadoPedido.EN_PREPARACION
        ),
        Pedido(
            2,
            "Luis Gómez",
            "luis@correo.cl",
            "Vegetariana",
            "Champiñón, Pimentón",
            "Mediana",
            "Dejar en conserjería",
            "María Soto",
            EstadoPedido.EN_CAMINO
        )
    )

    val actividades: MutableList<Actividad> = mutableListOf(
        Actividad(
            ahora(),
            "Pedido #1 creado para Ana Pérez",
            "cliente@pizzeria.cl"
        ),
        Actividad(
            ahora(),
            "Pedido #2 asignado a María Soto (En camino)",
            "luis@correo.cl"
        )
    )

    private var nextClienteId = 3
    private var nextPedidoId = 3

    fun autenticar(email: String, pass: String): Usuario {
        val user = usuarios[email.trim().lowercase()]
            ?: throw IllegalArgumentException("Usuario no registrado")
        if (user.password != pass) throw IllegalArgumentException("Contraseña incorrecta")
        return user
    }

    fun restablecerPassword(email: String, nuevaPass: String) {
        val key = email.trim().lowercase()
        val user = usuarios[key] ?: throw IllegalArgumentException("Correo no encontrado")
        if (nuevaPass.length < 4) throw IllegalArgumentException("La contraseña debe tener al menos 4 caracteres")
        user.password = nuevaPass
    }

    fun agregarCliente(nombre: String, telefono: String, direccion: String, preferencias: String) {
        if (nombre.isBlank() || telefono.isBlank() || direccion.isBlank()) {
            throw IllegalArgumentException("Nombre, teléfono y dirección son obligatorios")
        }
        clientes.add(
            Cliente(
                nextClienteId++,
                nombre.trim(),
                telefono.trim(),
                direccion.trim(),
                preferencias.trim()
            )
        )
        registrarActividad("Cliente registrado: $nombre", "admin@pizzeria.cl")
    }

    fun actualizarCliente(id: Int, nombre: String, telefono: String, direccion: String, preferencias: String) {
        val cliente = clientes.find { it.id == id } ?: throw IllegalArgumentException("Cliente no encontrado")
        if (nombre.isBlank() || telefono.isBlank() || direccion.isBlank()) {
            throw IllegalArgumentException("Complete los campos obligatorios")
        }
        cliente.nombre = nombre.trim()
        cliente.telefono = telefono.trim()
        cliente.direccion = direccion.trim()
        cliente.preferencias = preferencias.trim()
        registrarActividad("Cliente actualizado: $nombre", "admin@pizzeria.cl")
    }

    fun eliminarCliente(id: Int) {
        val eliminado = clientes.removeAll { it.id == id }
        if (!eliminado) throw IllegalArgumentException("No se pudo eliminar el cliente")
        registrarActividad("Cliente #$id eliminado", "admin@pizzeria.cl")
    }

    fun agregarPedido(
        clienteNombre: String, clienteEmail: String, tipoPizza: String,
        ingredientes: String, tamano: String, preferencias: String, repartidor: String
    ): Pedido {
        if (clienteNombre.isBlank() || tipoPizza.isBlank() || ingredientes.isBlank()) {
            throw IllegalArgumentException("Complete cliente, pizza e ingredientes")
        }
        val nuevo = Pedido(
            nextPedidoId++, clienteNombre.trim(), clienteEmail.ifBlank { "cliente@pizzeria.cl" },
            tipoPizza.trim(), ingredientes.trim(), tamano, preferencias.trim(), repartidor
        )
        pedidos.add(nuevo)
        registrarActividad("Pedido #${nuevo.id} creado (${nuevo.tipoPizza}) - Repartidor: $repartidor", nuevo.clienteEmail)
        return nuevo
    }

    fun avanzarEstadoPedido(id: Int): Pedido {
        val pedido = pedidos.find { it.id == id } ?: throw IllegalArgumentException("Pedido no encontrado")
        pedido.estado = when (pedido.estado) {
            EstadoPedido.EN_PREPARACION -> EstadoPedido.EN_CAMINO
            EstadoPedido.EN_CAMINO -> EstadoPedido.ENTREGADO
            EstadoPedido.ENTREGADO -> EstadoPedido.ENTREGADO
        }
        registrarActividad("Pedido #${pedido.id} cambió a ${pedido.estado.etiqueta}", pedido.clienteEmail)
        return pedido
    }

    fun cambiarRepartidor(id: Int, nuevoRepartidor: String) {
        val pedido = pedidos.find { it.id == id } ?: throw IllegalArgumentException("Pedido no encontrado")
        pedido.repartidor = nuevoRepartidor
        registrarActividad("Pedido #${pedido.id} reasignado a $nuevoRepartidor", pedido.clienteEmail)
    }

    fun eliminarPedido(id: Int) {
        val pedido = pedidos.find { it.id == id } ?: throw IllegalArgumentException("Pedido no encontrado")
        pedidos.remove(pedido)
        registrarActividad("Pedido #$id eliminado", pedido.clienteEmail)
    }

    fun registrarActividad(descripcion: String, email: String) {
        actividades.add(0,
            Actividad(
                ahora(),
                descripcion,
                email
            )
        )
    }

    private fun ahora(): String = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())
}