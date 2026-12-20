package com.duoc.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.duoc.pizzeriaapp.data.PizzeriaRepository
import com.duoc.pizzeriaapp.model.Cliente

class ClienteViewModel : ViewModel() {
    private val _clientes = MutableLiveData<List<com.duoc.pizzeriaapp.model.Cliente>>()
    val clientes: LiveData<List<com.duoc.pizzeriaapp.model.Cliente>> = _clientes

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private var filtroActual = ""
    private var ascendente = true

    init { cargarClientes() }

    fun cargarClientes(query: String = filtroActual, ordenAsc: Boolean = ascendente) {
        filtroActual = query
        ascendente = ordenAsc
        val filtrados = PizzeriaRepository.clientes.filter {
            it.nombre.contains(query, ignoreCase = true) || it.telefono.contains(query)
        }
        _clientes.value = if (ascendente) filtrados.sortedBy { it.nombre } else filtrados.sortedByDescending { it.nombre }
    }

    fun guardarCliente(idEditando: Int?, nombre: String, telefono: String, direccion: String, preferencias: String) {
        try {
            if (idEditando == null) {
                PizzeriaRepository.agregarCliente(nombre, telefono, direccion, preferencias)
                _mensaje.value = "Cliente agregado"
            } else {
                PizzeriaRepository.actualizarCliente(idEditando, nombre, telefono, direccion, preferencias)
                _mensaje.value = "Cliente actualizado"
            }
            cargarClientes()
        } catch (e: Exception) {
            _mensaje.value = "Error: ${e.message}"
        }
    }

    fun eliminarCliente(id: Int) {
        try {
            PizzeriaRepository.eliminarCliente(id)
            _mensaje.value = "Cliente eliminado"
            cargarClientes()
        } catch (e: Exception) {
            _mensaje.value = "Error: ${e.message}"
        }
    }
}