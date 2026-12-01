package com.dsalazar.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dsalazar.holocron.ui.components.EmptyView
import com.dsalazar.holocron.ui.components.ErrorView
import com.dsalazar.holocron.ui.components.LoadingView
import com.dsalazar.holocron.ui.components.textoLegible

@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    // El texto escrito es estado de un elemento de UI; la búsqueda la ejecuta el ViewModel.
    var texto by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onVolver) { Text("← Volver") }
            Text("Personajes", style = MaterialTheme.typography.titleLarge)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Buscar personaje") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.buscar(texto) }),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { viewModel.buscar(texto) }) { Text("Buscar") }
        }

        when (val s = estado) {
            is PersonajesUiState.Loading -> LoadingView()
            is PersonajesUiState.Error ->
                ErrorView(mensaje = s.mensaje, onReintentar = viewModel::reintentar)
            is PersonajesUiState.Empty ->
                EmptyView("Ningún registro del Holocrón coincide con «${s.consulta}»")
            is PersonajesUiState.Success ->
                ListaPersonajes(
                    estado = s,
                    onPersonajeClick = onPersonajeClick,
                    onCargarMas = viewModel::cargarMas
                )
        }
    }
}

@Composable
private fun ListaPersonajes(
    estado: PersonajesUiState.Success,
    onPersonajeClick: (Int) -> Unit,
    onCargarMas: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(estado.personajes, key = { it.id }) { personaje ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onPersonajeClick(personaje.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(personaje.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Género: ${personaje.genero.textoLegible()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (estado.hayMas) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    estado.errorPaginacion?.let { mensaje ->
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    if (estado.cargandoMas) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    } else {
                        Button(onClick = onCargarMas) {
                            Text(if (estado.errorPaginacion != null) "Reintentar" else "Cargar más")
                        }
                    }
                }
            }
        }
    }
}