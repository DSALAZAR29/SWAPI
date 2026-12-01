package com.dsalazar.holocron.di

import com.dsalazar.holocron.data.remote.RetrofitClient
import com.dsalazar.holocron.data.repository.StarWarsRepository

/** Crea y comparte las dependencias: RetrofitClient -> ApiService -> Repository. */
class AppContainer {
    val repository: StarWarsRepository by lazy { StarWarsRepository(RetrofitClient.api) }
}