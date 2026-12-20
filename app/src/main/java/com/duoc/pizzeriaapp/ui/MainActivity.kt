package com.duoc.pizzeriaapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.duoc.pizzeriaapp.R
import com.duoc.pizzeriaapp.utils.AnimationUtilsHelper
import com.duoc.pizzeriaapp.utils.NotificationHelper

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val panelMenu = findViewById<View>(R.id.layoutMenuPrincipal)
        val tvAvisoPromo = findViewById<TextView>(R.id.tvAvisoPromo)

        AnimationUtilsHelper.fadeIn(panelMenu)

        findViewById<Button>(R.id.btnIrClientes).setOnClickListener {
            startActivity(Intent(this, ClientesActivity::class.java))
        }

        findViewById<Button>(R.id.btnIrPedidos).setOnClickListener {
            startActivity(Intent(this, PedidosActivity::class.java))
        }

        findViewById<Button>(R.id.btnEnviarPromo).setOnClickListener {
            NotificationHelper.mostrarNotificacion(
                this,
                "Promoción Especial Pizzería",
                "2x1 en Pizzas Familiares hoy hasta las 22:00 hrs."
            )
            if (tvAvisoPromo.visibility == View.VISIBLE) {
                AnimationUtilsHelper.fadeOut(tvAvisoPromo)
            } else {
                AnimationUtilsHelper.fadeIn(tvAvisoPromo)
            }
        }

        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}