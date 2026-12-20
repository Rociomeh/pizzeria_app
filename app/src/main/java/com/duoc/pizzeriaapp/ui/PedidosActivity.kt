package com.duoc.pizzeriaapp.ui

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.duoc.pizzeriaapp.R
import com.duoc.pizzeriaapp.data.PizzeriaRepository
import com.duoc.pizzeriaapp.model.EstadoPedido
import com.duoc.pizzeriaapp.ui.adapter.PedidoAdapter
import com.duoc.pizzeriaapp.utils.AnimationUtilsHelper
import com.duoc.pizzeriaapp.utils.NotificationHelper
import com.duoc.pizzeriaapp.viewmodel.PedidoViewModel

class PedidosActivity : androidx.appcompat.app.AppCompatActivity() {

    private val viewModel: com.duoc.pizzeriaapp.viewmodel.PedidoViewModel by viewModels()
    private var recientesPrimero = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedidos)
        setTitle("Pedidos y Entregas")

        val formPedido = findViewById<LinearLayout>(R.id.layoutFormPedido)
        val etCliente = findViewById<EditText>(R.id.etPedidoCliente)
        val etPizza = findViewById<EditText>(R.id.etPedidoPizza)
        val etIngredientes = findViewById<EditText>(R.id.etPedidoIngredientes)
        val spTamano = findViewById<Spinner>(R.id.spTamano)
        val etPreferencias = findViewById<EditText>(R.id.etPedidoPreferencias)
        val spRepartidor = findViewById<Spinner>(R.id.spRepartidor)
        val spFiltroEstado = findViewById<Spinner>(R.id.spFiltroEstado)
        val btnOrden = findViewById<Button>(R.id.btnOrdenarPedidos)
        val btnHistorial = findViewById<Button>(R.id.btnVerHistorial)
        val rv = findViewById<RecyclerView>(R.id.rvPedidos)

        spTamano.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Personal", "Mediana", "Familiar"))
        spRepartidor.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, PizzeriaRepository.repartidores)

        val filtros = listOf("Todos", _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.EN_PREPARACION.etiqueta, _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.EN_CAMINO.etiqueta, _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.ENTREGADO.etiqueta)
        spFiltroEstado.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, filtros)

        val adapter =
            _root_ide_package_.com.duoc.pizzeriaapp.ui.adapter.PedidoAdapter(
                emptyList(),
                onAvanzarEstado = { pedido -> viewModel.avanzarEstado(pedido.id) },
                onCambiarRepartidor = { pedido ->
                    val reps = PizzeriaRepository.repartidores.toTypedArray()
                    AlertDialog.Builder(this)
                        .setTitle("Asignar Repartidor")
                        .setItems(reps) { _, which ->
                            viewModel.cambiarRepartidor(
                                pedido.id,
                                reps[which]
                            )
                        }
                        .show()
                },
                onEliminar = { pedido -> viewModel.eliminarPedido(pedido.id) }
            )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnToggleFormPedido).setOnClickListener {
            if (formPedido.visibility == View.VISIBLE) _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeOut(formPedido)
            else _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeIn(formPedido)
        }

        findViewById<Button>(R.id.btnGuardarPedido).setOnClickListener {
            viewModel.crearPedido(
                etCliente.text.toString(), etPizza.text.toString(), etIngredientes.text.toString(),
                spTamano.selectedItem.toString(), etPreferencias.text.toString(), spRepartidor.selectedItem.toString()
            )
            etCliente.text.clear(); etPizza.text.clear(); etIngredientes.text.clear(); etPreferencias.text.clear()
            _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeOut(formPedido)
        }

        spFiltroEstado.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                val estado = when (pos) {
                    1 -> _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.EN_PREPARACION
                    2 -> _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.EN_CAMINO
                    3 -> _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.ENTREGADO
                    else -> null
                }
                viewModel.cargarPedidos(estado, recientesPrimero)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnOrden.setOnClickListener {
            recientesPrimero = !recientesPrimero
            btnOrden.text = if (recientesPrimero) "Recientes" else "Antiguos"
            viewModel.cargarPedidos(desc = recientesPrimero)
        }

        btnHistorial.setOnClickListener {
            val texto = viewModel.obtenerHistorial().joinToString("\n") { "[${it.fechaHora}] ${it.descripcion}" }
            AlertDialog.Builder(this)
                .setTitle("Historial de Actividades")
                .setMessage(texto.ifBlank { "Sin registros" })
                .setPositiveButton("Cerrar", null)
                .show()
        }

        viewModel.pedidos.observe(this) { adapter.actualizarLista(it) }
        viewModel.mensaje.observe(this) { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        viewModel.pedidoActualizado.observe(this) { pedido ->
            if (pedido != null && (pedido.estado == _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.EN_CAMINO || pedido.estado == _root_ide_package_.com.duoc.pizzeriaapp.model.EstadoPedido.ENTREGADO)) {
                _root_ide_package_.com.duoc.pizzeriaapp.utils.NotificationHelper.mostrarNotificacion(
                    this,
                    "Actualización Pedido #${pedido.id}",
                    "Tu pizza ${pedido.tipoPizza} está: ${pedido.estado.etiqueta} (Repartidor: ${pedido.repartidor})"
                )
            }
        }
    }
}