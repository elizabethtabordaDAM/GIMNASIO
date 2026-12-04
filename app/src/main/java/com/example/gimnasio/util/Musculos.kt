package com.example.gimnasio.util

fun musculoDe(ejercicio: String): String {
    val n = ejercicio.lowercase()
    return when {
        "hombro" in n || "militar" in n || "elevaciones laterales" in n || "handstand" in n -> "Hombro"
        "tríceps" in n || "fondos" in n -> "Tríceps"
        "curl" in n || "bíceps" in n -> "Bíceps"
        "glúteo" in n || "hip thrust" in n || "abducc" in n -> "Glúteo"
        "remo" in n || "dominada" in n || "face pull" in n -> "Espalda"
        "press" in n || "flexion" in n -> "Pecho"
        "sentadilla" in n || "prensa" in n || "zancada" in n ||
                "peso muerto" in n || "kettlebell" in n -> "Pierna"
        "plancha" in n || "abdominal" in n || "elevación de piernas" in n ||
                "escalador" in n || "bird dog" in n -> "Core"
        else -> "General"
    }
}

fun usaMaquina(ejercicio: String): Boolean {
    val n = ejercicio.lowercase()
    val sinMaquina = listOf(
        // Cardio y peso corporal
        "burpee", "saltar", "salto", "cuerda", "trotar", "trote", "caminata",
        "bicicleta", "plancha", "abdominal", "elevación de pierna", "elevacion de pierna",
        "escalador", "bird dog", "flexion", "flexión", "zancada",
        // Calentamiento, movilidad y respiración
        "saludo al sol", "saluda al sol", "respiracion", "respiración",
        "vuelta a la calma", "vuelta a la cama", "círculo", "circulo",
        "estiramiento", "perro boca abajo", "paloma", "cuervo", "handstand",
        // Peso corporal y posturas que antes mostraban el botón por error
        "puente de", "postura", "intervalos", "relajar"
    )
    return sinMaquina.none { it in n }
}

/**
 * Tipo de movimiento del ejercicio. Sirve para sugerir una alternativa que de verdad
 * reemplace ese ejercicio (ej.: un peso muerto se reemplaza por otra bisagra de cadera,
 * no por una sentadilla aunque las dos sean de pierna).
 */
fun movimientoDe(ejercicio: String): String {
    val n = ejercicio.lowercase()
    return when {
        "peso muerto" in n || "swing" in n || "kettlebell" in n -> "Peso muerto"
        "prensa" in n -> "Prensa"
        "sentadilla" in n -> "Sentadilla"
        "face pull" in n || "dominada" in n -> "Jalón"
        "remo" in n -> "Remo"
        "elevaciones laterales" in n -> "Elevación lateral"
        "hombro" in n || "militar" in n -> "Press de hombro"
        "hip thrust" in n -> "Hip thrust"
        "patada de glúteo" in n || "abducc" in n -> "Glúteo aislado"
        "curl" in n -> "Curl"
        "fondos" in n -> "Fondos"
        "tríceps" in n -> "Extensión de tríceps"
        "press" in n -> "Press de pecho"
        else -> musculoDe(ejercicio)
    }
}

/** Quita tildes y pasa a minúsculas para comparar textos sin importar los acentos. */
fun normalizarTexto(texto: String): String =
    java.text.Normalizer.normalize(texto.lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

/**
 * Palabras que identifican una alternativa válida para cada tipo de movimiento.
 * Se usan para filtrar del lado de la app, así la sugerencia sigue siendo coherente
 * aunque el servidor devuelva más resultados de los pedidos.
 */
fun palabrasClaveMovimiento(movimiento: String): List<String> = when (movimiento) {
    "Peso muerto" -> listOf("peso muerto", "rumano", "bisagra", "buenos dias", "swing", "hiperextension", "kettlebell")
    "Sentadilla" -> listOf("sentadilla", "goblet", "hack", "zancada", "split", "bulgara", "prensa")
    "Prensa" -> listOf("prensa", "sentadilla", "hack")
    "Jalón" -> listOf("jalon", "dominada", "face pull", "pulldown", "remo")
    "Remo" -> listOf("remo", "jalon", "row")
    "Elevación lateral" -> listOf("elevacion lateral", "elevaciones laterales", "lateral", "deltoide")
    "Press de hombro" -> listOf("hombro", "militar", "arnold", "press")
    "Hip thrust" -> listOf("hip thrust", "puente", "gluteo")
    "Glúteo aislado" -> listOf("patada", "abduccion", "gluteo")
    "Curl" -> listOf("curl", "biceps", "martillo")
    "Fondos" -> listOf("fondos", "triceps", "press cerrado")
    "Extensión de tríceps" -> listOf("triceps", "extension", "frances")
    "Press de pecho" -> listOf("press", "pecho", "apertura", "flexion", "fondos")
    else -> emptyList()
}