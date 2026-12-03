package com.example.gimnasio.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gimnasio.data.OcupacionRepository
import com.example.gimnasio.data.SesionManager
import com.example.gimnasio.data.remote.AlternativaDto
import com.example.gimnasio.data.remote.OcupacionDto
import com.example.gimnasio.util.musculoDe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class ListaUiState(
    val cargando: Boolean = false,
    val ocupaciones: List<OcupacionDto> = emptyList(),
    val error: String? = null,
    val procesandoId: String? = null
)

data class SugerenciaUiState(
    val cargando: Boolean = false,
    val maquina: String = "",
    val musculo: String = "",
    val reportado: Boolean = false,
    val alternativa: AlternativaDto? = null,
    val error: String? = null
)

class OcupacionViewModel : ViewModel() {

    private val repo by lazy { OcupacionRepository() }

    private val usuarioActual: String
        get() = SesionManager.nombreUsuario.value.ifBlank { "Invitado" }

    private val _lista = MutableStateFlow(ListaUiState())
    val lista: StateFlow<ListaUiState> = _lista.asStateFlow()

    private val _sugerencia = MutableStateFlow(SugerenciaUiState())
    val sugerencia: StateFlow<SugerenciaUiState> = _sugerencia.asStateFlow()

    private fun mensajeDeError(e: Exception): String = when (e) {
        is IOException -> "Sin conexión. Revisa tu internet e intenta de nuevo."
        is HttpException -> "El servidor respondió con error (${e.code()})."
        else -> "Ocurrió un error inesperado."
    }

    fun cargarOcupaciones() {
        if (_lista.value.cargando) return
        viewModelScope.launch {
            _lista.update { it.copy(cargando = true, error = null) }
            try {
                val datos = repo.obtenerOcupaciones()
                _lista.update { it.copy(cargando = false, ocupaciones = datos.reversed()) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _lista.update { it.copy(cargando = false, error = mensajeDeError(e)) }
            }
        }
    }

    fun cambiarEstado(o: OcupacionDto) = ejecutarAccion(o.id) {
        repo.cambiarEstado(o.copy(reportadoPor = usuarioActual), !o.ocupada)
    }

    fun eliminar(o: OcupacionDto) = ejecutarAccion(o.id) { repo.eliminar(o.id) }

    private fun ejecutarAccion(id: String, accion: suspend () -> Unit) {
        if (_lista.value.procesandoId != null) return
        viewModelScope.launch {
            _lista.update { it.copy(procesandoId = id, error = null) }
            try {
                accion()
                val datos = repo.obtenerOcupaciones()
                _lista.update { it.copy(ocupaciones = datos.reversed()) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _lista.update { it.copy(error = mensajeDeError(e)) }
            } finally {
                _lista.update { it.copy(procesandoId = null) }
            }
        }
    }

    fun reportarYSugerir(maquina: String) {
        if (_sugerencia.value.cargando) return
        val musculo = musculoDe(maquina)
        _sugerencia.value = SugerenciaUiState(cargando = true, maquina = maquina, musculo = musculo)
        viewModelScope.launch {
            try {
                repo.reportarOcupada(maquina, musculo, usuarioActual)
                _sugerencia.update { it.copy(reportado = true) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _sugerencia.update { it.copy(cargando = false, error = mensajeDeError(e)) }
                return@launch
            }
            buscarAlternativa()
            cargarOcupaciones()
        }
    }

    fun reintentarSugerencia() {
        val s = _sugerencia.value
        if (s.cargando) return
        if (s.reportado) {
            _sugerencia.update { it.copy(cargando = true, error = null) }
            viewModelScope.launch { buscarAlternativa() }
        } else {
            reportarYSugerir(s.maquina)
        }
    }

    private suspend fun buscarAlternativa() {
        val s = _sugerencia.value
        try {
            val alt = repo.sugerirAlternativa(s.maquina, s.musculo)
            _sugerencia.update { it.copy(cargando = false, alternativa = alt, error = null) }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            _sugerencia.update { it.copy(cargando = false, error = mensajeDeError(e)) }
        }
    }
}