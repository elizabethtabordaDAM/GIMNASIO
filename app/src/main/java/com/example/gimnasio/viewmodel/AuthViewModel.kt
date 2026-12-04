package com.example.gimnasio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gimnasio.data.GimnasioDatabase
import com.example.gimnasio.data.SesionManager
import com.example.gimnasio.data.UsuarioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val usuarioActual: UsuarioEntity? = null,
    val cargando: Boolean = true,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val usuarioDao = GimnasioDatabase.obtener(application).usuarioDao()

    // Evita procesar dos veces un toque doble en "Iniciar sesión" o "Registrarme"
    private var ocupado = false

    private val _estado = MutableStateFlow(AuthUiState())
    val estado: StateFlow<AuthUiState> = _estado.asStateFlow()

    init {
        SesionManager.inicializar(application)
        viewModelScope.launch {
            if (usuarioDao.contarUsuarios() == 0) {
                usuarioDao.insertar(UsuarioEntity(nombre = "Laura Gómez", correo = "laura@gimnasio.com", clave = "1234"))
                usuarioDao.insertar(UsuarioEntity(nombre = "Carlos Ruiz", correo = "carlos@gimnasio.com", clave = "1234"))
            }
            val idGuardado = SesionManager.usuarioId.value
            val usuario = if (idGuardado != -1) usuarioDao.obtenerPorId(idGuardado) else null
            _estado.update { it.copy(usuarioActual = usuario, cargando = false) }
        }
    }

    fun iniciarSesion(correo: String, clave: String) {
        if (correo.isBlank() || clave.isBlank()) {
            _estado.update { it.copy(error = "Completa correo y contraseña") }
            return
        }
        if (ocupado) return
        ocupado = true
        viewModelScope.launch {
            try {
                val usuario = usuarioDao.autenticar(correo.trim(), clave.trim())
                if (usuario != null) {
                    SesionManager.guardarSesion(getApplication(), usuario.id, usuario.nombre, usuario.correo)
                    _estado.update { it.copy(usuarioActual = usuario, error = null) }
                } else {
                    _estado.update { it.copy(error = "Correo o contraseña incorrectos") }
                }
            } finally {
                ocupado = false
            }
        }
    }

    fun registrarUsuario(nombre: String, correo: String, clave: String) {
        if (nombre.isBlank() || correo.isBlank() || clave.isBlank()) {
            _estado.update { it.copy(error = "Todos los campos son obligatorios") }
            return
        }
        if (ocupado) return
        ocupado = true
        viewModelScope.launch {
            try {
                // La tabla no tiene índice único en correo: se valida aquí para no duplicar cuentas
                if (usuarioDao.obtenerPorCorreo(correo.trim()) != null) {
                    _estado.update { it.copy(error = "Ese correo ya está registrado") }
                    return@launch
                }
                val nuevoId = usuarioDao.insertar(
                    UsuarioEntity(nombre = nombre.trim(), correo = correo.trim(), clave = clave.trim())
                ).toInt()
                if (nuevoId > 0) {
                    val creado = usuarioDao.obtenerPorId(nuevoId)
                    if (creado != null) {
                        SesionManager.guardarSesion(getApplication(), creado.id, creado.nombre, creado.correo)
                        _estado.update { it.copy(usuarioActual = creado, error = null) }
                    }
                } else {
                    _estado.update { it.copy(error = "Ese correo ya está registrado") }
                }
            } finally {
                ocupado = false
            }
        }
    }

    fun cerrarSesion() {
        SesionManager.cerrarSesion(getApplication())
        _estado.update { it.copy(usuarioActual = null, error = null) }
    }

    fun limpiarError() {
        _estado.update { it.copy(error = null) }
    }
}