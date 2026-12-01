package com.dsalazar.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dsalazar.holocron.ui.detalle.DetalleScreen
import com.dsalazar.holocron.ui.home.HomeScreen
import com.dsalazar.holocron.ui.peliculas.PeliculasScreen
import com.dsalazar.holocron.ui.personajes.PersonajesScreen

private const val RUTA_HOME = "home"
private const val RUTA_PERSONAJES = "personajes"
private const val RUTA_PELICULAS = "peliculas"
private const val RUTA_DETALLE = "detalle/{id}"

@Composable
fun HolocronNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = RUTA_HOME, modifier = modifier) {

        composable(RUTA_HOME) {
            HomeScreen(
                onPersonajes = { navController.navigate(RUTA_PERSONAJES) },
                onPeliculas = { navController.navigate(RUTA_PELICULAS) }
            )
        }

        composable(RUTA_PERSONAJES) {
            PersonajesScreen(
                onPersonajeClick = { id -> navController.navigate("detalle/$id") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = RUTA_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: return@composable
            DetalleScreen(id = id, onVolver = { navController.popBackStack() })
        }

        composable(RUTA_PELICULAS) {
            PeliculasScreen(onVolver = { navController.popBackStack() })
        }
    }
}