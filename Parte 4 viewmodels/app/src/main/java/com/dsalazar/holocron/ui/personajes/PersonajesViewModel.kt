package com.dsalazar.holocron.ui.personajes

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

class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""   // vacío = lista paginada normal
    private var trabajo: Job? = null  // petición en curso (se cancela si llega otra)

    init { cargarPrimeraPagina() }

    private fun cargarPrimeraPagina() {
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1
            _uiState.value = repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { PersonajesUiState.Success(it.personajes, it.hayMas) },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    private fun ejecutarBusqueda(consulta: String) {
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            _uiState.value = repository.buscarPersonajes(consulta).fold(
                onSuccess = { lista ->
                    if (lista.isEmpty()) PersonajesUiState.Empty(consulta)
                    else PersonajesUiState.Success(lista, hayMas = false)
                },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    /** Pide la siguiente página y la CONCATENA. Si falla, conserva la lista. */
    fun cargarMas() {
        val actual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!actual.hayMas || actual.cargandoMas) return

        _uiState.value = actual.copy(cargandoMas = true, errorPaginacion = null)
        trabajo = viewModelScope.launch {
            val siguiente = paginaActual + 1
            val resultado = repository.obtenerPersonajes(siguiente)
            val estadoAhora = _uiState.value as? PersonajesUiState.Success ?: return@launch
            resultado.fold(
                onSuccess = { pagina ->
                    paginaActual = siguiente
                    val idsExistentes = estadoAhora.personajes.map { it.id }.toSet()
                    val nuevos = pagina.personajes.filter { it.id !in idsExistentes }
                    _uiState.value = estadoAhora.copy(
                        personajes = estadoAhora.personajes + nuevos,
                        hayMas = pagina.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null
                    )
                },
                onFailure = {
                    _uiState.value = estadoAhora.copy(
                        cargandoMas = false,
                        errorPaginacion = it.aMensajeUsuario()
                    )
                }
            )
        }
    }

    /** Texto en blanco = volver a la lista paginada; si no, búsqueda en el servidor. */
    fun buscar(texto: String) {
        ultimaConsulta = texto.trim()
        if (ultimaConsulta.isEmpty()) cargarPrimeraPagina() else ejecutarBusqueda(ultimaConsulta)
    }

    /** Repite la última operación de pantalla completa (lista o búsqueda). */
    fun reintentar() {
        if (ultimaConsulta.isEmpty()) cargarPrimeraPagina() else ejecutarBusqueda(ultimaConsulta)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}