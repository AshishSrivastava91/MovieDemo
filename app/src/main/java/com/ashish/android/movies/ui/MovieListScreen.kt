package com.ashish.android.movies.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ashish.android.domain.entity.MovieDataModel
import com.ashish.android.domain.entity.Show
import com.ashish.android.movies.viewmodel.MovieViewModel
import com.ashish.domain.utils.Resource
import com.ashish.domain.utils.toast

@Composable
fun ListScreen( onMovieClick: (Int) -> Unit) {
    val moviesViewModel: MovieViewModel = hiltViewModel()
    val moviesListState by moviesViewModel.movies.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        moviesViewModel.getMovies()
    }

    when(moviesListState){
        is Resource.Loading<*> -> FullScreenLoading()
        is Resource.Success<*> ->{
            val movieData  = (moviesListState as Resource.Success<MovieDataModel>).data
            MovieContent(movieData)
        }
        is Resource.Error<*> ->{
            LaunchedEffect(Unit) {
                context.toast(moviesListState.message.toString())
            }
        }
    }
}

@Composable
fun MovieContent(movieData: MovieDataModel?) {
    if (movieData == null) {
        Text("No data available")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Text(
            text = "Page: ${movieData.page}",
            modifier = Modifier.padding(10.dp),
            color = Color.Red,
            fontWeight = FontWeight.Bold
        )

        LazyColumn {
            items(movieData.results.orEmpty()) {
                show ->
                ShowItem(show)
            }
        }
    }
}


@Composable
fun ShowItem(show: Show) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .background(Color(0xFFEEEEEE))
    ) {
        Text(
            text = show.original_name,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = show.overview,
            color = Color.DarkGray
        )
    }
}
