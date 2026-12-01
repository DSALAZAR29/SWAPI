package com.dsalazar.holocron.ui.detalle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dsalazar.holocron.data.model.DetallePersonaje
import com.dsalazar.holocron.ui.components.ErrorView
import com.dsalazar.holocron.ui.components.LoadingView
import com.dsalazar.holocron.ui.components.textoLegible
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    // Al rotar, esto se ejecuta otra vez, pero el ViewModel ignora el mismo id.
    LaunchedEffect(id) { viewModel.cargar(id) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        when (val s = estado) {
            is DetalleUiState.Loading -> LoadingView()
            is DetalleUiState.Error -> ErrorView(mensaje = s.mensaje, onReintentar = viewModel::reintentar)
            is DetalleUiState.Success -> ContenidoDetalle(s.detalle)
        }
    }
}

@Composable
private fun ContenidoDetalle(d: DetallePersonaje) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = d.nombre,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(12.dp))
        // null en el modelo = dato desconocido; el texto "Desconocido" se decide aquí, en la UI.
        Dato("Altura", d.alturaCm?.let { "$it cm" } ?: "Desconocido")
        Dato("Peso", formatearMasa(d.masaKg))
        Dato("Año de nacimiento", d.anioNacimiento.textoLegible())
        Dato("Género", d.genero.textoLegible())
        Dato("Planeta natal", d.planetaNatal.textoLegible())
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Películas",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        if (d.peliculas.isEmpty()) {
            Text("Sin películas registradas", style = MaterialTheme.typography.bodyLarge)
        }
        d.peliculas.forEach { titulo ->
            Text(
                text = "• $titulo",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = valor, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun formatearMasa(masaKg: Double?): String {
    if (masaKg == null) return "Desconocido"
    val formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"))
    formato.maximumFractionDigits = 1
    return "${formato.format(masaKg)} kg"   // 77.0 -> "77 kg" ; 1358.0 -> "1.358 kg"
}