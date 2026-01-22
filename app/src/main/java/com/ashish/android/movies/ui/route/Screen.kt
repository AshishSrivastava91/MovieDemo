package com.ashish.android.movies.ui.route

import okhttp3.Route

sealed class Screen(val route: String) {
    data object MovieListScreen : Screen("movie_list_screen")
     data object MovieDetail : Screen("movie_detail/{movieId}") {
            fun createRoute(movieId: Int) = "movie_detail/$movieId"
        }
}