package com.example.gimnasio.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gimnasio.data.actividades
import com.example.gimnasio.data.estadosEnergia
import com.example.gimnasio.data.retosFlash
import com.example.gimnasio.ui.components.ActividadCard
import com.example.gimnasio.ui.components.RetoFlashCard
import com.example.gimnasio.ui.components.SemaforoItem
import com.example.gimnasio.ui.components.TituloSeccion

/**
 * Pantalla "A tu ritmo": reúne lo que antes estaba al final del Inicio
 * (selector de energía, actividades suaves y Retos Flash).
 */
@Composable
fun RitmoScreen(
    progresoRetos: List<Int>,
    onActividadClick: (Int) -> Unit,
    onRetoClick: (Int) -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TituloSeccion("A tu ritmo ⚡", "Entrena según cómo te sientes hoy")

        // ----- Semáforo de energía -----
        TituloSeccion(
            "¿Cómo va esa energía?",
            "Hoy entrenas para ti. Tu entrenamiento se adapta a cómo te sientes"
        )

        var energiaSeleccionada by rememberSaveable { mutableStateOf(-1) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            estadosEnergia.forEachIndexed { indice, estado ->
                SemaforoItem(
                    estado = estado,
                    seleccionado = energiaSeleccionada == indice,
                    onClick = { energiaSeleccionada = indice },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (energiaSeleccionada != -1) {
            val elegido = estadosEnergia[energiaSeleccionada]
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = elegido.color.copy(alpha = 0.18f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(
                    text = elegido.mensaje,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(28.dp))

        // ----- Actividades para entrenar a tu ritmo -----
        TituloSeccion(
            "¿Poco tiempo?",
            "¡Muévete al ritmo que quieras! Elige tu opción ideal y entrena feliz. 💃 →"
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(actividades) { indice, actividad ->
                ActividadCard(actividad, onClick = { onActividadClick(indice) })
            }
        }
        Spacer(modifier = Modifier.height(28.dp))

        // ----- Retos Flash -----
        TituloSeccion("Retos Flash ⚡", "¿Sin tiempo? Mantén tu racha con un micro-reto")
        for (indice in retosFlash.indices) {
            RetoFlashCard(
                reto = retosFlash[indice],
                diasCompletados = progresoRetos.getOrElse(indice) { 0 },
                onClick = { onRetoClick(indice) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("Volver")
        }
    }
}