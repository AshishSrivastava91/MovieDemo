package com.ashish.android.domain.entity

import kotlinx.serialization.Serializable

@Serializable
data class MovieDataModel(
    val page: Int? = 0,
    val results: List<Show>? = listOf(),
    val total_pages: Int? = 0,
    val total_results: Int? = 0
)

@Serializable
data class Show(
    val adult: Boolean,
    val backdrop_path: String?,
    val genre_ids: List<Int>,
    val id: Int,
    val origin_country: List<String>,
    val original_language: String,
    val original_name: String,
    val overview: String,
    val popularity: Double,
    val poster_path: String?,
    val first_air_date: String,
    val name: String,
    val vote_average: Double,
    val vote_count: Int,
    val isUpdating: Boolean = false
)