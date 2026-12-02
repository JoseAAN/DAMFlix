package com.example.damflix.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface PeliculaApiService {
    //Catálo inicial: https://api.tvmaze.com/shows
    @GET("shows")
    suspend fun obtenerCatalogoRemoto(): List<PeliculaDto>

    //Busqueda por título
    @GET
    suspend fun buscarProducciones(@Query("q") consulta: String): List<SearchResultDto>
}