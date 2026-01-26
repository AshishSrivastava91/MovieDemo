package com.ashish.android.movies.ui.route

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ashish.android.domain.entity.MovieDataModel
import com.ashish.android.movies.ui.ListScreen
import com.ashish.android.movies.ui.MovieDetailScreen

@Composable
fun MovieNavHost(){
    val navController = rememberNavController()
    NavHost(navController, startDestination = Screen.MovieListScreen){
        composable<Screen.MovieListScreen>{
            ListScreen(onMovieClick = { movieId ->
                navController.navigate(MovieDataModel(movieId))
            })
        }
        composable<Screen.MovieDetail> { backStackEntry ->
            val screen = backStackEntry.toRoute<Screen.MovieDetail>()
            MovieDetailScreen(screen.movieId)
        }
    }
}