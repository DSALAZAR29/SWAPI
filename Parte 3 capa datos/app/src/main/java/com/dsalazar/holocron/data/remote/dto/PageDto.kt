package com.dsalazar.holocron.data.remote.dto

/** Forma común de todas las listas de SWAPI. */
data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)