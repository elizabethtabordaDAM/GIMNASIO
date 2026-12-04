package com.example.gimnasio.data

import com.example.gimnasio.data.remote.AlternativaDto
import com.example.gimnasio.data.remote.GimnasioApiService
import com.example.gimnasio.data.remote.OcupacionDto
import com.example.gimnasio.data.remote.OcupacionRequest
import com.example.gimnasio.data.remote.RetrofitClient
import com.example.gimnasio.data.remote.aRequest
import com.example.gimnasio.util.movimientoDe
import com.example.gimnasio.util.normalizarTexto
import com.example.gimnasio.util.palabrasClaveMovimiento
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val SEDE_ACTUAL = "Sede Pereira"

class OcupacionRepository(
    private val api: GimnasioApiService = RetrofitClient.api
) {
    // MockAPI responde 404 cuando un filtro no encuentra nada: lo tratamos como lista vacía
    private suspend fun <T> listaSegura(bloque: suspend () -> List<T>): List<T> =
        try {
            bloque()
        } catch (e: HttpException) {
            if (e.code() == 404) emptyList() else throw e
        }

    // GET
    suspend fun obtenerOcupaciones(): List<OcupacionDto> =
        listaSegura { api.getOcupaciones() }

    // POST
    suspend fun reportarOcupada(maquina: String, musculo: String, usuario: String): OcupacionDto {
        val hora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        return api.crearOcupacion(
            OcupacionRequest(
                maquina = maquina,
                musculo = musculo,
                sede = SEDE_ACTUAL,
                reportadoPor = usuario,
                ocupada = true,
                hora = hora
            )
        )
    }

    // PUT
    suspend fun cambiarEstado(ocupacion: OcupacionDto, ocupada: Boolean): OcupacionDto =
        api.actualizarOcupacion(ocupacion.id, ocupacion.aRequest(ocupada))

    // DELETE
    suspend fun eliminar(id: String) {
        api.eliminarOcupacion(id)
    }

    // Qué alternativa se le sugirió a cada ejercicio en esta sesión (ejercicio -> alternativa)
    private val sugeridas = mutableMapOf<String, String>()

    // GET (alternativas) + GET (ocupaciones): sugiere una que NO esté ocupada
    suspend fun sugerirAlternativa(maquina: String, musculo: String): AlternativaDto? {
        val ocupadas = obtenerOcupaciones().filter { it.ocupada }.map { it.maquina }
        val movimiento = movimientoDe(maquina)

        // 1) Alternativas del mismo movimiento  2) Alternativas del mismo músculo
        val porMovimiento = listaSegura { api.getAlternativasPorMovimiento(movimiento) }
        val porMusculo = listaSegura { api.getAlternativas(musculo) }

        val candidatas = (porMovimiento + porMusculo)
            .distinctBy { it.id.ifBlank { it.ejercicio } }
            .filter {
                !it.ejercicio.equals(maquina, ignoreCase = true) && it.ejercicio !in ocupadas
            }
            // Tampoco el mismo ejercicio con otro nombre (ej.: "Hip thrust con mancuerna"
            // no debe sugerir "Hip thrust en banco")
            .filter { !esMismoEjercicio(maquina, it.ejercicio) }
            // Solo alternativas del mismo músculo (evita que, por ejemplo, una
            // "Patada de tríceps" aparezca como alternativa de glúteo)
            .filter {
                it.musculo.isBlank() ||
                        normalizarTexto(it.musculo) == normalizarTexto(musculo)
            }
        if (candidatas.isEmpty()) return null

        // Las más parecidas al movimiento van primero; si ninguna lo es, se usan todas
        val claves = palabrasClaveMovimiento(movimiento)
        val relevantes = candidatas.filter { alt ->
            alt.movimiento.equals(movimiento, ignoreCase = true) ||
                    normalizarTexto("${alt.ejercicio} ${alt.descripcion}")
                        .let { texto -> claves.any { it in texto } }
        }
        val pool = relevantes.ifEmpty { candidatas }

        // Evita repetir lo que ya se le sugirió a OTROS ejercicios en esta sesión
        val usadasPorOtros = sugeridas.filterKeys { it != maquina }.values.toSet()
        val sinRepetir = pool.filter { it.ejercicio !in usadasPorOtros }.ifEmpty { pool }

        // Elección estable por ejercicio: el mismo ejercicio recibe siempre la misma sugerencia,
        // pero ejercicios distintos reparten entre las opciones disponibles
        val elegida = sinRepetir[Math.floorMod(maquina.lowercase().hashCode(), sinRepetir.size)]
        sugeridas[maquina] = elegida.ejercicio
        return elegida
    }

    // Palabras sueltas muy generales: por sí solas no identifican un ejercicio
    private val palabrasGenerales = setOf(
        "press", "remo", "curl", "elevacion", "elevaciones", "extension", "flexion", "flexiones",
        "fondos", "peso", "sentadilla", "patada"
    )

    // Compara por el "nombre base" del ejercicio: lo que va antes de "con", "en", "de"...
    private fun esMismoEjercicio(original: String, candidato: String): Boolean {
        val o = normalizarTexto(original).trim()
        val c = normalizarTexto(candidato).trim()
        var base = o.split(" con ", " en ", " de ", " del ", " para ", " a ")[0].trim()
        if (base.isEmpty()) return false
        // Si el nombre base es una sola palabra general, se compara el nombre completo
        if (base in palabrasGenerales) base = o
        // Se ignora la "s" final (Zancada / Zancadas)
        val sinS = base.removeSuffix("s")
        return c.contains(sinS)
    }
}