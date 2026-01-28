package com.ashish.android.movies.ui.route

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    data object MovieListScreen : Screen()

    @Serializable
    data class MovieDetail(val movieId: Int) : Screen()
}