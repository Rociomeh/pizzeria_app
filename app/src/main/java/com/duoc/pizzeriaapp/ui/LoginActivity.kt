package com.duoc.pizzeriaapp.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.duoc.pizzeriaapp.R
import com.duoc.pizzeriaapp.utils.AnimationUtilsHelper
import com.duoc.pizzeriaapp.viewmodel.AuthViewModel

class LoginActivity : androidx.appcompat.app.AppCompatActivity() {

    private val viewModel: com.duoc.pizzeriaapp.viewmodel.AuthViewModel by viewModels()

    private val requestNotificationPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val cardLogin = findViewById<LinearLayout>(R.id.cardLogin)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRecuperar = findViewById<Button>(R.id.btnRecuperar)

        _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeIn(cardLogin)

        btnLogin.setOnClickListener {
            viewModel.login(etEmail.text.toString(), etPassword.text.toString())
        }

        btnRecuperar.setOnClickListener { mostrarDialogoRecuperacion() }

        viewModel.loginResult.observe(this) { result ->
            result.onSuccess { usuario ->
                Toast.makeText(this, "Bienvenido, ${usuario.nombre}", Toast.LENGTH_SHORT).show()
                val intent = if (usuario.rol == "ADMIN") {
                    Intent(this, _root_ide_package_.com.duoc.pizzeriaapp.ui.MainActivity::class.java)
                } else {
                    Intent(this, _root_ide_package_.com.duoc.pizzeriaapp.ui.ClientePortalActivity::class.java).apply {
                        putExtra("EMAIL", usuario.email)
                        putExtra("NOMBRE", usuario.nombre)
                    }
                }
                startActivity(intent)
                finish()
            }.onFailure { error ->
                etPassword.error = error.message
                Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.mensaje.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun mostrarDialogoRecuperacion() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }
        val etCorreo = EditText(this).apply { hint = "Correo registrado" }
        val etNuevaPass = EditText(this).apply { hint = "Nueva contraseña (mín. 4 caracteres)" }
        layout.addView(etCorreo)
        layout.addView(etNuevaPass)

        AlertDialog.Builder(this)
            .setTitle("Restablecer Contraseña")
            .setView(layout)
            .setPositiveButton("Actualizar") { _, _ ->
                viewModel.recuperarPassword(etCorreo.text.toString(), etNuevaPass.text.toString())
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}