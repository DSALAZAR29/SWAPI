package com.dsalazar.holocron.data.mapper

import com.dsalazar.holocron.data.model.DetallePersonaje
import com.dsalazar.holocron.data.model.PaginaPersonajes
import com.dsalazar.holocron.data.model.Pelicula
import com.dsalazar.holocron.data.model.Personaje
import com.dsalazar.holocron.data.remote.dto.PageDto
import com.dsalazar.holocron.data.remote.dto.PeliculaDto
import com.dsalazar.holocron.data.remote.dto.PersonajeDto

/** SWAPI no trae id: se extrae de la URL (".../people/1/" -> 1). */
fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

/** "1,358" -> 1358.0 ; "unknown" -> null. */
fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

/** "172" -> 172 ; "unknown" -> null. */
fun String.aIntONull(): Int? = replace(",", "").toIntOrNull()

fun PersonajeDto.toPersonaje(): Personaje =
    Personaje(id = url.idDesdeUrl(), nombre = name, genero = gender)

/** hayMas depende de que la API traiga un enlace en "next". */
fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes =
    PaginaPersonajes(personajes = results.map { it.toPersonaje() }, hayMas = next != null)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje =
    DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.aIntONull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear,
        genero = gender,
        planetaNatal = planeta,
        peliculas = peliculas
    )

fun PeliculaDto.toPelicula(): Pelicula =
    Pelicula(
        id = url.idDesdeUrl(),
        episodio = episodeId,
        titulo = title,
        director = director,
        fechaEstreno = releaseDate
    )