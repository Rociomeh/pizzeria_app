package com.duoc.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.duoc.pizzeriaapp.data.PizzeriaRepository
import com.duoc.pizzeriaapp.model.Usuario

class AuthViewModel : ViewModel() {
    private val _loginResult = MutableLiveData<Result<com.duoc.pizzeriaapp.model.Usuario>>()
    val loginResult: LiveData<Result<com.duoc.pizzeriaapp.model.Usuario>> = _loginResult

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    fun login(email: String, password: String) {
        try {
            if (email.isBlank() || password.isBlank()) {
                throw IllegalArgumentException("Ingrese correo y contraseña")
            }
            val user = PizzeriaRepository.autenticar(email, password)
            _loginResult.value = Result.success(user)
        } catch (e: Exception) {
            _loginResult.value = Result.failure(e)
        }
    }

    fun recuperarPassword(email: String, nuevaPass: String) {
        try {
            PizzeriaRepository.restablecerPassword(email, nuevaPass)
            _mensaje.value = "Contraseña actualizada correctamente"
        } catch (e: Exception) {
            _mensaje.value = "Error: ${e.message}"
        }
    }
}