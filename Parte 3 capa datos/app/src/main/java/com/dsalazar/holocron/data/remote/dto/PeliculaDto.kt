package com.dsalazar.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PeliculaDto(
    val title: String,
    @SerializedName("episode_id") val episodeId: Int,
    val director: String,
    @SerializedName("release_date") val releaseDate: String,
    val url: String
)