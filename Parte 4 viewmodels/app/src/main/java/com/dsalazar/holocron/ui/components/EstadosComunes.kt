package com.dsalazar.holocron.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dsalazar.holocron.ui.theme.HolocronTheme
import retrofit2.HttpException
import java.io.IOException

/** Traduce una excepción técnica a un texto amable para el usuario. */
fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException ->
        if (code() == 404) "No encontramos ese registro en el Holocrón."
        else "El servidor tuvo un problema (${code()})."
    else -> "Ocurrió un error inesperado."
}

/** Texto de UI: el mapper dejó null/crudo; aquí se decide cómo se muestra. */
fun String.textoLegible(): String = when (trim().lowercase()) {
    "unknown" -> "Desconocido"
    "n/a", "none" -> "No aplica"
    "male" -> "Masculino"
    "female" -> "Femenino"
    "hermaphrodite" -> "Hermafrodita"
    else -> this
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorView(mensaje: String, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
fun EmptyView(mensaje: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0B10)
@Composable
private fun LoadingViewPreview() {
    HolocronTheme { LoadingView() }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0B10)
@Composable
private fun ErrorViewPreview() {
    HolocronTheme { ErrorView(mensaje = "Sin conexión. Revisa tu internet.", onReintentar = {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0B10)
@Composable
private fun EmptyViewPreview() {
    HolocronTheme { EmptyView(mensaje = "Ningún registro del Holocrón coincide con «xyz»") }
}