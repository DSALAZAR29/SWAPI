package com.dsalazar.holocron.data.repository

import android.util.Log
import com.dsalazar.holocron.data.mapper.idDesdeUrl
import com.dsalazar.holocron.data.mapper.toDetalle
import com.dsalazar.holocron.data.mapper.toPaginaPersonajes
import com.dsalazar.holocron.data.mapper.toPelicula
import com.dsalazar.holocron.data.model.DetallePersonaje
import com.dsalazar.holocron.data.model.PaginaPersonajes
import com.dsalazar.holocron.data.model.Pelicula
import com.dsalazar.holocron.data.model.Personaje
import com.dsalazar.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(private val api: StarWarsApiService) {

    /** Envuelve cualquier llamada en Result. La cancelación se relanza: no es un error. */
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d(TAG, "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d(TAG, "GET people/?search=$texto")
        api.buscarPersonajes(texto).toPaginaPersonajes().personajes
    }

    /** 1 petición del personaje y luego planeta + películas EN PARALELO. */
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        val dto = api.getPersonaje(id)
        coroutineScope {
            val planeta = async { api.getPlaneta(dto.homeworld.idDesdeUrl()) }
            val peliculas = dto.films.map { url -> async { api.getPelicula(url.idDesdeUrl()) } }
            val detalle = dto.toDetalle(
                planeta = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title }
            )
            Log.d(TAG, "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
            detalle
        }
    }

    /** El orden por episodio se garantiza aquí, no en el ViewModel ni en la UI. */
    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d(TAG, "GET films/")
        api.getPeliculas().results.map { it.toPelicula() }.sortedBy { it.episodio }
    }

    private companion object {
        const val TAG = "Holocron"
    }
}