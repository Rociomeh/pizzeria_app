package com.duoc.pizzeriaapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.duoc.pizzeriaapp.R
import com.duoc.pizzeriaapp.ui.adapter.PedidoAdapter
import com.duoc.pizzeriaapp.utils.AnimationUtilsHelper
import com.duoc.pizzeriaapp.utils.NotificationHelper
import com.duoc.pizzeriaapp.viewmodel.PedidoViewModel

class ClientePortalActivity : AppCompatActivity() {

    private val viewModel: PedidoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_portal)
        setTitle("Portal Cliente")

        val email = getIntent().getStringExtra("EMAIL") ?: "cliente@pizzeria.cl"
        val nombre = getIntent().getStringExtra("NOMBRE") ?: "Cliente"

        val tvSaludo = findViewById<TextView>(R.id.tvSaludoCliente)
        val rv = findViewById<RecyclerView>(R.id.rvPedidosCliente)

        tvSaludo.text = "Hola, $nombre. Tus pedidos:"
        AnimationUtilsHelper.fadeIn(tvSaludo)

        val adapter =
            PedidoAdapter(
                viewModel.obtenerPedidosDeCliente(email),
                modoCliente = true
            )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnHistorialCliente).setOnClickListener {
            val texto = viewModel.obtenerHistorial(email).joinToString("\n") { "[${it.fechaHora}] ${it.descripcion}" }
            AlertDialog.Builder(this)
                .setTitle("Mi Historial")
                .setMessage(texto.ifBlank { "Sin historial reciente" })
                .setPositiveButton("Cerrar", null)
                .show()
        }

        findViewById<Button>(R.id.btnPromoCliente).setOnClickListener {
            NotificationHelper.mostrarNotificacion(
                this,
                "¡Promoción para ti!",
                "20% de descuento en tu próximo pedido usando el código PIZZA20."
            )
        }

        findViewById<Button>(R.id.btnSalirCliente).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}