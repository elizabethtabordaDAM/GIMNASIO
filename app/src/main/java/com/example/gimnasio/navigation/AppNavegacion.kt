package com.example.gimnasio.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gimnasio.data.actividades
import com.example.gimnasio.data.objetivos
import com.example.gimnasio.data.retosFlash
import com.example.gimnasio.ui.screens.*
import com.example.gimnasio.viewmodel.AuthViewModel
import com.example.gimnasio.viewmodel.GimnasioViewModel
import com.example.gimnasio.viewmodel.NutricionViewModel
import com.example.gimnasio.viewmodel.OcupacionViewModel

@Composable
fun AppNavegacion() {
    val authVm: AuthViewModel = viewModel()
    val estadoAuth by authVm.estado.collectAsState()

    if (estadoAuth.cargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val usuarioActual = estadoAuth.usuarioActual
    if (usuarioActual == null) {
        LoginScreen(
            estado = estadoAuth,
            onIniciarSesion = { correo, clave -> authVm.iniciarSesion(correo, clave) },
            onRegistrar = { nombre, correo, clave -> authVm.registrarUsuario(nombre, correo, clave) },
            onLimpiarError = { authVm.limpiarError() }
        )
        return
    }

    val navController = rememberNavController()
    val viewModel: GimnasioViewModel = viewModel()
    val ocupacionVm: OcupacionViewModel = viewModel()
    val nutricionVm: NutricionViewModel = viewModel()

    var mostrarConfirmacionCerrarSesion by remember { mutableStateOf(false) }

    val listaOcupacion by ocupacionVm.lista.collectAsState()
    val sugerencia by ocupacionVm.sugerencia.collectAsState()
    val estadoNutricion by nutricionVm.estado.collectAsState()
    val progresoRetos by viewModel.progresoRetos.collectAsState()
    val favoritos by viewModel.favoritos.collectAsState()
    val alternarFavorito: (Int) -> Unit = { indice -> viewModel.alternarFavorito(indice) }
    val registrosFiltrados by viewModel.registrosFiltrados.collectAsState()
    val todosLosRegistros by viewModel.registros.collectAsState()
    val estadisticas by viewModel.estadisticas.collectAsState()
    val filtroObjetivo by viewModel.filtroObjetivo.collectAsState()

    if (mostrarConfirmacionCerrarSesion) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionCerrarSesion = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Estás seguro de que deseas cerrar sesión?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacionCerrarSesion = false
                        authVm.cerrarSesion()
                    }
                ) {
                    Text("Sí, cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacionCerrarSesion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    NavHost(navController = navController, startDestination = "inicio") {
        composable("inicio") {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "👤 Hola, ${usuarioActual.nombre}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        TextButton(
                            onClick = { mostrarConfirmacionCerrarSesion = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Cerrar sesión", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    GIMNASIO(
                        onObjetivoClick = { indice -> navController.navigate("rutina/$indice") },
                        progresoRetos = progresoRetos,
                        favoritos = favoritos,
                        onFavoritoClick = alternarFavorito,
                        onVerFavoritos = { navController.navigate("favoritos") },
                        onVerDiario = { navController.navigate("diario") },
                        onVerOcupacion = { navController.navigate("ocupacion") },
                        onVerNutricion = { navController.navigate("nutricion") },
                        onVerRitmo = { navController.navigate("ritmo") }
                    )
                }
            }
        }

        composable("ritmo") {
            RitmoScreen(
                progresoRetos = progresoRetos,
                onActividadClick = { indice -> navController.navigate("actividad/$indice") },
                onRetoClick = { indice -> navController.navigate("reto/$indice") },
                onVolver = { navController.popBackStack() }
            )
        }
        composable("nutricion") {
            NutricionScreen(
                estado = estadoNutricion,
                onSeleccionarObjetivo = { cat, term, cons ->
                    nutricionVm.cargarRecomendacion(cat, term, cons)
                },
                onReintentar = { nutricionVm.reintentar() },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("ocupacion") {
            LaunchedEffect(Unit) { ocupacionVm.cargarOcupaciones() }
            OcupacionScreen(
                estado = listaOcupacion,
                onActualizar = { ocupacionVm.cargarOcupaciones() },
                onCambiarEstado = { ocupacionVm.cambiarEstado(it) },
                onEliminar = { ocupacionVm.eliminar(it) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("alternativa") {
            AlternativaScreen(
                estado = sugerencia,
                onReintentar = { ocupacionVm.reintentarSugerencia() },
                onVerOcupacion = { navController.navigate("ocupacion") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("diario") {
            DiarioScreen(
                registros = registrosFiltrados,
                estadisticas = estadisticas,
                filtroObjetivo = filtroObjetivo,
                onFiltroChange = { viewModel.cambiarFiltro(it) },
                onNuevo = { navController.navigate("diario_nuevo") },
                onEditar = { id -> navController.navigate("diario_editar/$id") },
                onEliminar = { viewModel.eliminarRegistro(it) },
                onAlternarCompletado = { viewModel.alternarCompletado(it) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("diario_nuevo") {
            FormularioRegistroScreen(
                registroInicial = null,
                onGuardar = {
                    viewModel.guardarRegistro(it)
                    navController.popBackStack()
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "diario_editar/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            val registro = todosLosRegistros.find { it.id == id }
            if (registro != null) {
                FormularioRegistroScreen(
                    registroInicial = registro,
                    onGuardar = {
                        viewModel.actualizarRegistro(it)
                        navController.popBackStack()
                    },
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = "rutina/{indice}",
            arguments = listOf(navArgument("indice") { type = NavType.IntType })
        ) { backStackEntry ->
            val indice = backStackEntry.arguments?.getInt("indice") ?: 0
            RutinaScreen(
                objetivo = objetivos[indice],
                esFavorito = favoritos.contains(indice),
                onFavoritoClick = { alternarFavorito(indice) },
                onDiaClick = { indiceDia -> navController.navigate("dia/$indice/$indiceDia") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "reto/{indice}",
            arguments = listOf(navArgument("indice") { type = NavType.IntType })
        ) { backStackEntry ->
            val indice = backStackEntry.arguments?.getInt("indice") ?: 0
            RetoScreen(
                reto = retosFlash[indice],
                racha = progresoRetos.sum(),
                diasCompletados = progresoRetos[indice],
                onCompletarDia = { viewModel.completarDiaReto(indice) },
                onReiniciar = { viewModel.reiniciarReto(indice) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("favoritos") {
            FavoritosScreen(
                favoritos = favoritos,
                onRutinaClick = { indice -> navController.navigate("rutina/$indice") },
                onQuitarFavorito = alternarFavorito,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "actividad/{indice}",
            arguments = listOf(navArgument("indice") { type = NavType.IntType })
        ) { backStackEntry ->
            val indice = backStackEntry.arguments?.getInt("indice") ?: 0
            ActividadScreen(
                actividad = actividades[indice],
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "dia/{objetivo}/{dia}",
            arguments = listOf(
                navArgument("objetivo") { type = NavType.IntType },
                navArgument("dia") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val iObjetivo = backStackEntry.arguments?.getInt("objetivo") ?: 0
            val iDia = backStackEntry.arguments?.getInt("dia") ?: 0
            DiaScreen(
                objetivo = objetivos[iObjetivo],
                dia = objetivos[iObjetivo].dias[iDia],
                onVolver = { navController.popBackStack() },
                onMaquinaOcupada = { nombre ->
                    ocupacionVm.reportarYSugerir(nombre)
                    navController.navigate("alternativa") { launchSingleTop = true }
                }
            )
        }
    }
}