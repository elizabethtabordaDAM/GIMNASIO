package com.example.gimnasio.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SesionManager {
    private val _usuarioId = MutableStateFlow(-1)
    val usuarioId: StateFlow<Int> = _usuarioId.asStateFlow()

    private val _nombreUsuario = MutableStateFlow("")
    val nombreUsuario: StateFlow<String> = _nombreUsuario.asStateFlow()

    fun inicializar(context: Context) {
        val prefs = context.getSharedPreferences("gimnasio_sesion", Context.MODE_PRIVATE)
        _usuarioId.value = prefs.getInt("usuario_id", -1)
        _nombreUsuario.value = prefs.getString("usuario_nombre", "") ?: ""
    }

    fun guardarSesion(context: Context, id: Int, nombre: String, correo: String) {
        context.getSharedPreferences("gimnasio_sesion", Context.MODE_PRIVATE)
            .edit()
            .putInt("usuario_id", id)
            .putString("usuario_nombre", nombre)
            .putString("usuario_correo", correo)
            .apply()
        _usuarioId.value = id
        _nombreUsuario.value = nombre
    }

    fun cerrarSesion(context: Context) {
        context.getSharedPreferences("gimnasio_sesion", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        _usuarioId.value = -1
        _nombreUsuario.value = ""
    }
}