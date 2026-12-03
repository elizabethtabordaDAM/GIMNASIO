package com.example.gimnasio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gimnasio.data.GimnasioDatabase
import com.example.gimnasio.data.GimnasioRepository
import com.example.gimnasio.data.RegistroEntrenamientoEntity
import com.example.gimnasio.data.SesionManager
import com.example.gimnasio.data.retosFlash
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.gimnasio.util.FotosRutina
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class EstadisticasDiario(
    val totalSesiones: Int = 0,
    val completadas: Int = 0,
    val totalMinutos: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class GimnasioViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio: GimnasioRepository

    init {
        val bd = GimnasioDatabase.obtener(application)
        repositorio = GimnasioRepository(
            bd.favoritoDao(),
            bd.progresoRetoDao(),
            bd.registroDao()
        )
    }

    private val uidActual: Int get() = SesionManager.usuarioId.value

    // ---------- Favoritos filtrados por usuario ----------
    val favoritos: StateFlow<List<Int>> = SesionManager.usuarioId
        .flatMapLatest { uid ->
            if (uid == -1) flowOf(emptyList())
            else repositorio.observarFavoritos(uid).map { lista -> lista.map { it.indiceObjetivo } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun alternarFavorito(indice: Int) {
        val uid = uidActual
        if (uid == -1) return
        viewModelScope.launch {
            if (favoritos.value.contains(indice)) {
                repositorio.quitarFavorito(indice, uid)
            } else {
                repositorio.agregarFavorito(indice, uid)
            }
        }
    }

    // ---------- Retos Flash filtrados por usuario ----------
    val progresoRetos: StateFlow<List<Int>> = SesionManager.usuarioId
        .flatMapLatest { uid ->
            if (uid == -1) flowOf(List(retosFlash.size) { 0 })
            else repositorio.observarProgresoRetos(uid).map { lista ->
                List(retosFlash.size) { i ->
                    lista.find { it.indiceReto == i }?.diasCompletados ?: 0
                }
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            List(retosFlash.size) { 0 }
        )

    fun completarDiaReto(indice: Int) {
        val uid = uidActual
        if (uid == -1) return
        viewModelScope.launch {
            repositorio.guardarProgresoReto(indice, progresoRetos.value[indice] + 1, uid)
        }
    }

    fun reiniciarReto(indice: Int) {
        val uid = uidActual
        if (uid == -1) return
        viewModelScope.launch {
            repositorio.guardarProgresoReto(indice, 0, uid)
        }
    }

    // ---------- Diario de entrenamiento filtrado por usuario ----------
    val registros: StateFlow<List<RegistroEntrenamientoEntity>> = SesionManager.usuarioId
        .flatMapLatest { uid ->
            if (uid == -1) flowOf(emptyList())
            else repositorio.observarRegistros(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filtroObjetivo = MutableStateFlow(-1)
    val filtroObjetivo: StateFlow<Int> = _filtroObjetivo

    fun cambiarFiltro(indiceObjetivo: Int) {
        _filtroObjetivo.value = indiceObjetivo
    }

    val registrosFiltrados: StateFlow<List<RegistroEntrenamientoEntity>> =
        combine(registros, _filtroObjetivo) { lista, filtro ->
            if (filtro == -1) lista else lista.filter { it.indiceObjetivo == filtro }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estadisticas: StateFlow<EstadisticasDiario> = registrosFiltrados
        .map { lista ->
            EstadisticasDiario(
                totalSesiones = lista.size,
                completadas = lista.count { it.completado },
                totalMinutos = lista.sumOf { it.duracionMinutos }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EstadisticasDiario())

    fun guardarRegistro(registro: RegistroEntrenamientoEntity) {
        val uid = uidActual
        if (uid == -1) return
        viewModelScope.launch {
            repositorio.insertarRegistro(registro.copy(usuarioId = uid))
        }
    }

    fun actualizarRegistro(registro: RegistroEntrenamientoEntity) {
        val uid = uidActual
        if (uid == -1) return
        viewModelScope.launch {
            repositorio.actualizarRegistro(registro.copy(usuarioId = uid))
        }
    }

    fun eliminarRegistro(registro: RegistroEntrenamientoEntity) {
        viewModelScope.launch {
            repositorio.eliminarRegistro(registro)
            // También borra la foto de la pizarra para no dejar archivos huérfanos
            withContext(Dispatchers.IO) {
                FotosRutina.eliminar(getApplication<Application>(), registro.fotoArchivo)
            }
        }
    }

    fun alternarCompletado(registro: RegistroEntrenamientoEntity) {
        viewModelScope.launch {
            repositorio.actualizarRegistro(registro.copy(completado = !registro.completado))
        }
    }
}