package com.dsalazar.holocron.ui.personajes

import com.dsalazar.holocron.data.model.Personaje

/** Todo lo que la pantalla de personajes puede mostrar. */
sealed interface PersonajesUiState {
    data object Loading : PersonajesUiState

    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PersonajesUiState

    data class Empty(val consulta: String) : PersonajesUiState

    data class Error(val mensaje: String) : PersonajesUiState
}