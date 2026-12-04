package com.example.gimnasio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gimnasio.data.remote.OcupacionDto
import com.example.gimnasio.ui.components.TituloSeccion
import com.example.gimnasio.ui.theme.Rojo
import com.example.gimnasio.ui.theme.Verde
import com.example.gimnasio.viewmodel.ListaUiState

@Composable
fun OcupacionScreen(
    estado: ListaUiState,
    onActualizar: () -> Unit,
    onCambiarEstado: (OcupacionDto) -> Unit,
    onEliminar: (OcupacionDto) -> Unit,
    onVolver: () -> Unit
) {
    var porEliminar by remember { mutableStateOf<OcupacionDto?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloSeccion("Ocupación en vivo 🚦", "Reportes de máquinas en la sede") }

        item {
            Button(
                onClick = onActualizar,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("🔄 Actualizar") }
        }

        if (estado.cargando) {
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        estado.error?.let { mensaje ->
            item {
                Column {
                    Text(mensaje, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = onActualizar) { Text("Reintentar") }
                }
            }
        }

        if (!estado.cargando && estado.error == null && estado.ocupaciones.isEmpty()) {
            item {
                Text(
                    "No hay reportes todavía. Entra a un día de rutina y toca \"Equipo no disponible\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(estado.ocupaciones, key = { it.id }) { o ->
            OcupacionItem(
                ocupacion = o,
                habilitado = estado.procesandoId == null,
                onCambiarEstado = { onCambiarEstado(o) },
                onEliminar = { porEliminar = o }
            )
        }

        item {
            Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        }
    }

    porEliminar?.let { o ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar reporte") },
            text = { Text("¿Eliminar el reporte de \"${o.maquina}\"?") },
            confirmButton = {
                TextButton(onClick = { onEliminar(o); porEliminar = null }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun OcupacionItem(
    ocupacion: OcupacionDto,
    habilitado: Boolean,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    ocupacion.maquina,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (ocupacion.ocupada) "🔴 Ocupada" else "🟢 Libre",
                    color = if (ocupacion.ocupada) Rojo else Verde,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "${ocupacion.musculo} · ${ocupacion.sede} · ${ocupacion.hora}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Reportado por ${ocupacion.reportadoPor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onCambiarEstado, enabled = habilitado) {
                    Text(if (ocupacion.ocupada) "Marcar libre" else "Marcar ocupada")
                }
                Button(onClick = onEliminar, enabled = habilitado) { Text("Eliminar") }
            }
        }
    }
}