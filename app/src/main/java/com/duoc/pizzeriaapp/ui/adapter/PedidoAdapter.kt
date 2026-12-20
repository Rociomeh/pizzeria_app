package com.duoc.pizzeriaapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.duoc.pizzeriaapp.R
import com.duoc.pizzeriaapp.model.Pedido

class PedidoAdapter(
    private var lista: List<com.duoc.pizzeriaapp.model.Pedido>,
    private val modoCliente: Boolean = false,
    private val onAvanzarEstado: (com.duoc.pizzeriaapp.model.Pedido) -> Unit = {},
    private val onCambiarRepartidor: (com.duoc.pizzeriaapp.model.Pedido) -> Unit = {},
    private val onEliminar: (com.duoc.pizzeriaapp.model.Pedido) -> Unit = {}
) : RecyclerView.Adapter<PedidoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.tvPedidoTitulo)
        val tvDetalle: TextView = view.findViewById(R.id.tvPedidoDetalle)
        val tvEstado: TextView = view.findViewById(R.id.tvPedidoEstado)
        val contenedorAcciones: View = view.findViewById(R.id.layoutAccionesPedido)
        val btnEstado: Button = view.findViewById(R.id.btnAvanzarEstado)
        val btnRepartidor: Button = view.findViewById(R.id.btnCambiarRepartidor)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminarPedido)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pedido, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = lista[position]
        holder.tvTitulo.text = "Pedido #${p.id} - ${p.tipoPizza} (${p.tamano})"
        holder.tvDetalle.text = "Cliente: ${p.clienteNombre}\nIng: ${p.ingredientes}\nEntrega: ${p.preferenciasEntrega}\nRepartidor: ${p.repartidor}"
        holder.tvEstado.text = "Estado: ${p.estado.etiqueta}"

        if (modoCliente) {
            holder.contenedorAcciones.visibility = View.GONE
        } else {
            holder.contenedorAcciones.visibility = View.VISIBLE
            holder.btnEstado.setOnClickListener { onAvanzarEstado(p) }
            holder.btnRepartidor.setOnClickListener { onCambiarRepartidor(p) }
            holder.btnEliminar.setOnClickListener { onEliminar(p) }
        }
    }

    override fun getItemCount() = lista.size

    fun actualizarLista(nueva: List<com.duoc.pizzeriaapp.model.Pedido>) {
        lista = nueva
        notifyDataSetChanged()
    }
}