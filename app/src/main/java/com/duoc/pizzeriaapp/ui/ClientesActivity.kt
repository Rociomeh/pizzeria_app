package com.duoc.pizzeriaapp.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.duoc.pizzeriaapp.R
import com.duoc.pizzeriaapp.ui.adapter.ClienteAdapter
import com.duoc.pizzeriaapp.utils.AnimationUtilsHelper
import com.duoc.pizzeriaapp.viewmodel.ClienteViewModel

class ClientesActivity : androidx.appcompat.app.AppCompatActivity() {

    private val viewModel: com.duoc.pizzeriaapp.viewmodel.ClienteViewModel by viewModels()
    private var idEditando: Int? = null
    private var ordenAsc = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clientes)
        setTitle("Gestión de Clientes")
        val formLayout = findViewById<LinearLayout>(R.id.layoutFormCliente)
        val etNombre = findViewById<EditText>(R.id.etClienteNombre)
        val etTelefono = findViewById<EditText>(R.id.etClienteTelefono)
        val etDireccion = findViewById<EditText>(R.id.etClienteDireccion)
        val etPreferencias = findViewById<EditText>(R.id.etClientePreferencias)
        val btnToggleForm = findViewById<Button>(R.id.btnToggleFormCliente)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarCliente)
        val etBuscar = findViewById<EditText>(R.id.etBuscarCliente)
        val btnOrdenar = findViewById<Button>(R.id.btnOrdenarClientes)
        val rv = findViewById<RecyclerView>(R.id.rvClientes)

        val adapter =
            _root_ide_package_.com.duoc.pizzeriaapp.ui.adapter.ClienteAdapter(
                emptyList(),
                onEditar = { cliente ->
                    idEditando = cliente.id
                    etNombre.setText(cliente.nombre)
                    etTelefono.setText(cliente.telefono)
                    etDireccion.setText(cliente.direccion)
                    etPreferencias.setText(cliente.preferencias)
                    if (formLayout.visibility != View.VISIBLE) _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeIn(
                        formLayout
                    )
                },
                onEliminar = { cliente -> viewModel.eliminarCliente(cliente.id) }
            )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnToggleForm.setOnClickListener {
            idEditando = null
            etNombre.text.clear(); etTelefono.text.clear(); etDireccion.text.clear(); etPreferencias.text.clear()
            if (formLayout.visibility == View.VISIBLE) _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeOut(formLayout)
            else _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeIn(formLayout)
        }

        btnGuardar.setOnClickListener {
            viewModel.guardarCliente(
                idEditando, etNombre.text.toString(), etTelefono.text.toString(),
                etDireccion.text.toString(), etPreferencias.text.toString()
            )
            idEditando = null
            _root_ide_package_.com.duoc.pizzeriaapp.utils.AnimationUtilsHelper.fadeOut(formLayout)
        }

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { viewModel.cargarClientes(s.toString(), ordenAsc) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnOrdenar.setOnClickListener {
            ordenAsc = !ordenAsc
            btnOrdenar.text = if (ordenAsc) "Orden: A-Z" else "Orden: Z-A"
            viewModel.cargarClientes(etBuscar.text.toString(), ordenAsc)
        }

        viewModel.clientes.observe(this) { adapter.actualizarLista(it) }
        viewModel.mensaje.observe(this) { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
    }
}