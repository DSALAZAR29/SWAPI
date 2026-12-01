package com.dsalazar.holocron.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dsalazar.holocron.HolocronApp
import com.dsalazar.holocron.data.repository.StarWarsRepository
import com.dsalazar.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)
    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    private var trabajo: Job? = null

    init { cargar() }

    fun reintentar() {
        cargar()
    }

    private fun cargar() {
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            _uiState.value = PeliculasUiState.Loading
            // El orden por episodio ya lo garantiza el Repository: aquí no se reordena.
            _uiState.value = repository.obtenerPeliculas().fold(
                onSuccess = { PeliculasUiState.Success(it) },
                onFailure = { PeliculasUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PeliculasViewModel(app.container.repository)
            }
        }
    }
}