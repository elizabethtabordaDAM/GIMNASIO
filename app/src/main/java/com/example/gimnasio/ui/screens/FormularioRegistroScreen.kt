package com.example.gimnasio.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gimnasio.camera.CapturaFotoPizarra
import com.example.gimnasio.data.RegistroEntrenamientoEntity
import com.example.gimnasio.data.objetivos
import com.example.gimnasio.ui.components.ChipObjetivo
import com.example.gimnasio.ui.components.FotoRutina
import com.example.gimnasio.ui.components.TituloSeccion
import com.example.gimnasio.util.FotosRutina
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// =====================================================
//  PANTALLA 2: FORMULARIO (registrar y editar)
// =====================================================
@Composable
fun FormularioRegistroScreen(
    registroInicial: RegistroEntrenamientoEntity?,   // null = registro nuevo
    onGuardar: (RegistroEntrenamientoEntity) -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val fechaHoy = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }

    var indiceObjetivo by rememberSaveable { mutableStateOf(registroInicial?.indiceObjetivo ?: -1) }
    var fecha by rememberSaveable { mutableStateOf(registroInicial?.fecha ?: fechaHoy) }
    var duracion by rememberSaveable { mutableStateOf(registroInicial?.duracionMinutos?.toString() ?: "") }
    var nota by rememberSaveable { mutableStateOf(registroInicial?.nota ?: "") }
    var intentoGuardar by rememberSaveable { mutableStateOf(false) }
    // Evita guardar dos veces si se toca el botón rápido
    var guardando by rememberSaveable { mutableStateOf(false) }

    // Foto de la pizarra
    val fotoOriginal = registroInicial?.fotoArchivo
    var fotoArchivo by rememberSaveable { mutableStateOf(fotoOriginal) }
    var mostrandoCamara by rememberSaveable { mutableStateOf(false) }

    // Borra una foto solo si se tomó durante esta edición (no la que ya estaba guardada)
    fun descartarSiEsNueva(nombre: String?) {
        if (nombre != null && nombre != fotoOriginal) FotosRutina.eliminar(context, nombre)
    }

    // Validaciones básicas
    val duracionNumero = duracion.toIntOrNull()
    val errorObjetivo = indiceObjetivo == -1
    val errorFecha = !fechaValida(fecha)
    val errorDuracion = duracionNumero == null || duracionNumero !in 1..300

    // Pantalla de cámara (reemplaza el formulario mientras se toma la foto)
    if (mostrandoCamara) {
        BackHandler { mostrandoCamara = false }
        CapturaFotoPizarra(
            onFotoGuardada = { nueva ->
                descartarSiEsNueva(fotoArchivo)   // si ya había una nueva, se reemplaza
                fotoArchivo = nueva
                mostrandoCamara = false
            },
            onCancelar = { mostrandoCamara = false }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TituloSeccion(
            if (registroInicial == null) "Registrar entrenamiento" else "Editar entrenamiento",
            "Completa los datos de tu sesión"
        )

        Text("¿Qué Deseas Entrenar el Día de Hoy?", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(objetivos) { indice, objetivo ->
                ChipObjetivo(objetivo.nombre, indiceObjetivo == indice) {
                    indiceObjetivo = indice
                }
            }
        }
        if (intentoGuardar && errorObjetivo) {
            Text(
                "Elige un objetivo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = fecha,
            onValueChange = { fecha = it },
            label = { Text("Fecha (dd/mm/aaaa)") },
            singleLine = true,
            isError = intentoGuardar && errorFecha,
            supportingText = {
                if (intentoGuardar && errorFecha) Text("Usa una fecha válida: dd/mm/aaaa")
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = duracion,
            onValueChange = { nuevo -> duracion = nuevo.filter { it.isDigit() }.take(3) },
            label = { Text("Duración (minutos)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = intentoGuardar && errorDuracion,
            supportingText = {
                if (intentoGuardar && errorDuracion) Text("Escribe un número entre 1 y 300")
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nota,
            onValueChange = { nota = it },
            label = { Text("Nota (opcional)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        // ---------- Foto de la pizarra ----------
        Text("Foto de la pizarra (opcional)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Tómale foto a la rutina del día de tu clase y quedará guardada en este registro.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val fotoActual = fotoArchivo
        if (fotoActual != null) {
            FotoRutina(
                nombreArchivo = fotoActual,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { mostrandoCamara = true }) { Text("📷 Retomar foto") }
                TextButton(
                    onClick = {
                        descartarSiEsNueva(fotoActual)
                        fotoArchivo = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Quitar foto") }
            }
        } else {
            OutlinedButton(
                onClick = { mostrandoCamara = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("📷 Tomar foto de la pizarra")
            }
        }

        Button(
            onClick = {
                if (guardando) return@Button
                intentoGuardar = true
                if (!errorObjetivo && !errorFecha && !errorDuracion) {
                    guardando = true
                    onGuardar(
                        RegistroEntrenamientoEntity(
                            id = registroInicial?.id ?: 0,
                            indiceObjetivo = indiceObjetivo,
                            fecha = fecha.trim(),
                            duracionMinutos = duracionNumero ?: 0,
                            nota = nota.trim(),
                            completado = registroInicial?.completado ?: false,
                            fotoArchivo = fotoArchivo
                        )
                    )
                    // Si se reemplazó o quitó la foto original, se borra el archivo viejo
                    if (fotoOriginal != null && fotoOriginal != fotoArchivo) {
                        FotosRutina.eliminar(context, fotoOriginal)
                    }
                }
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(if (registroInicial == null) "Guardar registro" else "Guardar cambios")
        }

        OutlinedButton(
            onClick = {
                descartarSiEsNueva(fotoArchivo)   // no deja fotos huérfanas al cancelar
                onVolver()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}

/** Acepta solo fechas reales con formato dd/MM/yyyy (rechaza "hola" o 31/02/2026). */
private fun fechaValida(texto: String): Boolean {
    if (texto.isBlank()) return false
    return try {
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formato.isLenient = false
        formato.parse(texto.trim()) != null && texto.trim().length == 10
    } catch (_: Exception) {
        false
    }
}