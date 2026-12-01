package com.dsalazar.holocron.data.remote

import com.dsalazar.holocron.data.remote.dto.PageDto
import com.dsalazar.holocron.data.remote.dto.PeliculaDto
import com.dsalazar.holocron.data.remote.dto.PersonajeDto
import com.dsalazar.holocron.data.remote.dto.PlanetaDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Declara los 6 endpoints. SWAPI usa barra final en todas sus rutas. */
interface StarWarsApiService {

    @GET("people/")
    suspend fun getPersonajes(@Query("page") page: Int): PageDto<PersonajeDto>

    @GET("people/")
    suspend fun buscarPersonajes(@Query("search") texto: String): PageDto<PersonajeDto>

    @GET("people/{id}/")
    suspend fun getPersonaje(@Path("id") id: Int): PersonajeDto

    @GET("planets/{id}/")
    suspend fun getPlaneta(@Path("id") id: Int): PlanetaDto

    @GET("films/")
    suspend fun getPeliculas(): PageDto<PeliculaDto>

    @GET("films/{id}/")
    suspend fun getPelicula(@Path("id") id: Int): PeliculaDto
}