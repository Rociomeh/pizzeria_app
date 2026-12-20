package com.duoc.pizzeriaapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.duoc.pizzeriaapp.R
import com.duoc.pizzeriaapp.model.Cliente

class ClienteAdapter(
    private var lista: List<com.duoc.pizzeriaapp.model.Cliente>,
    private val onEditar: (com.duoc.pizzeriaapp.model.Cliente) -> Unit,
    private val onEliminar: (com.duoc.pizzeriaapp.model.Cliente) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvClienteNombre)
        val tvDetalle: TextView = view.findViewById(R.id.tvClienteDetalle)
        val btnEditar: Button = view.findViewById(R.id.btnEditarCliente)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminarCliente)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]
        holder.tvNombre.text = "${item.nombre} (${item.telefono})"
        holder.tvDetalle.text = "Dir: ${item.direccion} | Pref: ${item.preferencias}"
        holder.btnEditar.setOnClickListener { onEditar(item) }
        holder.btnEliminar.setOnClickListener { onEliminar(item) }
    }

    override fun getItemCount() = lista.size

    fun actualizarLista(nueva: List<com.duoc.pizzeriaapp.model.Cliente>) {
        lista = nueva
        notifyDataSetChanged()
    }
}