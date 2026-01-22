package com.ashish.android.movies.ui.route

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ashish.android.movies.ui.ListScreen

@Composable
fun MovieNavHost(){
    val navController = rememberNavController()
    NavHost(navController, startDestination = Screen.MovieListScreen.route){
        composable(Screen.MovieListScreen.route){
            ListScreen(onMovieClick = { movieId ->
                navController.navigate(route = Screen.MovieDetail.createRoute(movieId))
            })
        }

        composable(
            route = Screen.MovieDetail.route,
            arguments = listOf(
                navArgument("movieId") { type = NavType.IntType }
            )
        ) {
            val movieId = it.arguments?.getInt("movieId") ?: return@composable
            MovieDetailScreen(movieId)
        }
    }
}