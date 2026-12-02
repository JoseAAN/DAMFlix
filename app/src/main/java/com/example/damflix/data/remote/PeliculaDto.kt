package com.example.damflix.data.remote

import android.net.Network
import com.example.damflix.model.PeliculaCloud
import com.google.gson.annotations.SerializedName

data class PeliculaDto(
    @SerializedName("id") val remoteId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("premiered") val premiered: String?, //Formato "YYYY-MM-DD"
    @SerializedName("network") val network: NetworkDto?,
    @SerializedName("image") val image: ImageDto?
)

data class NetworkDto(
    @SerializedName("name") val  name: String?
)

data class ImageDto(
    @SerializedName("medium") val medium: String?,
    @SerializedName("original") val original: String?
)

//Wrapper para el endpoint de búsqueda
data class SearchResultDto(
    @SerializedName("score") val score: Double,
    @SerializedName("show") val show: PeliculaDto
)

fun PeliculaDto.toDomain(): PeliculaCloud{
    val anioEstreno = this.premiered?.take(4)?.toIntOrNull() ?:2024
    val cadenaOProductora = this.network?.name ?: "Producción Streaming"

    return PeliculaCloud(
        titulo = this.name.trim(),
        director = cadenaOProductora,
        anio = anioEstreno,
        esVista = false,
        esFavorita = false,
        posterUrl = this.image?.medium.orEmpty()
    )
}


