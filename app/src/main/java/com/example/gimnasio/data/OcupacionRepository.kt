package com.example.gimnasio.data

import com.example.gimnasio.data.remote.AlternativaDto
import com.example.gimnasio.data.remote.GimnasioApiService
import com.example.gimnasio.data.remote.OcupacionDto
import com.example.gimnasio.data.remote.OcupacionRequest
import com.example.gimnasio.data.remote.RetrofitClient
import com.example.gimnasio.data.remote.aRequest
import com.example.gimnasio.util.movimientoDe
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

    // GET (alternativas) + GET (ocupaciones): sugiere una que NO esté ocupada
    suspend fun sugerirAlternativa(maquina: String, musculo: String): AlternativaDto? {
        val ocupadas = obtenerOcupaciones().filter { it.ocupada }.map { it.maquina }
        fun libre(lista: List<AlternativaDto>) =
            lista.firstOrNull { it.ejercicio != maquina && it.ejercicio !in ocupadas }

        // 1) Alternativa del mismo movimiento (peso muerto -> otra bisagra de cadera, etc.)
        val porMovimiento = listaSegura { api.getAlternativasPorMovimiento(movimientoDe(maquina)) }
        libre(porMovimiento)?.let { return it }

        // 2) Si no hay, cualquiera del mismo músculo
        return libre(listaSegura { api.getAlternativas(musculo) })
    }
}