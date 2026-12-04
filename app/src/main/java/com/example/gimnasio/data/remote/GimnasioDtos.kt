package com.example.gimnasio.data.remote

import com.google.gson.annotations.SerializedName

// Lo que LLEGA del servidor
data class OcupacionDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("maquina") val maquina: String = "",
    @SerializedName("musculo") val musculo: String = "",
    @SerializedName("sede") val sede: String = "",
    @SerializedName("reportadoPor") val reportadoPor: String = "",
    @SerializedName("ocupada") val ocupada: Boolean = false,
    @SerializedName("hora") val hora: String = ""
)

// Lo que se ENVÍA (POST / PUT): sin id, lo genera el servidor
data class OcupacionRequest(
    @SerializedName("maquina") val maquina: String,
    @SerializedName("musculo") val musculo: String,
    @SerializedName("sede") val sede: String,
    @SerializedName("reportadoPor") val reportadoPor: String,
    @SerializedName("ocupada") val ocupada: Boolean,
    @SerializedName("hora") val hora: String
)

data class AlternativaDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("musculo") val musculo: String = "",
    @SerializedName("movimiento") val movimiento: String = "",
    @SerializedName("ejercicio") val ejercicio: String = "",
    @SerializedName("equipo") val equipo: String = "",
    @SerializedName("series") val series: String = "",
    @SerializedName("descripcion") val descripcion: String = ""
)

fun OcupacionDto.aRequest(ocupada: Boolean = this.ocupada) = OcupacionRequest(
    maquina = maquina,
    musculo = musculo,
    sede = sede,
    reportadoPor = reportadoPor,
    ocupada = ocupada,
    hora = hora
)