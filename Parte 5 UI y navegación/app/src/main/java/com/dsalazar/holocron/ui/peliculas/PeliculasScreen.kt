package com.dsalazar.holocron.ui.peliculas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dsalazar.holocron.ui.components.ErrorView
import com.dsalazar.holocron.ui.components.LoadingView

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onVolver) { Text("← Volver") }
            Text("Películas", style = MaterialTheme.typography.titleLarge)
        }
        when (val s = estado) {
            is PeliculasUiState.Loading -> LoadingView()
            is PeliculasUiState.Error -> ErrorView(mensaje = s.mensaje, onReintentar = viewModel::reintentar)
            is PeliculasUiState.Success ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(s.peliculas, key = { it.id }) { pelicula ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Director: ${pelicula.director}", style = MaterialTheme.typography.bodyMedium)
                                Text("Estreno: ${pelicula.fechaEstreno}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
        }
    }
}