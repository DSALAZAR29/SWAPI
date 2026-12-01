package com.dsalazar.holocron.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Una sola instancia de Retrofit para toda la app. */
object RetrofitClient {

    // Única línea a cambiar si usas el espejo: "https://swapi.py4e.com/api/". Debe terminar en "/".
    private const val BASE_URL = "https://swapi.dev/api/"

    val api: StarWarsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StarWarsApiService::class.java)
    }
}