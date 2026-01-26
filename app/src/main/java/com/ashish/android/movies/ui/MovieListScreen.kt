package com.ashish.android.movies.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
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
import kotlinx.coroutines.launch

@Composable
fun ListScreen( onMovieClick: (Int) -> Unit) {
    val moviesViewModel: MovieViewModel = hiltViewModel()
    val moviesListState by moviesViewModel.movies.collectAsStateWithLifecycle()
    val isPaginating by moviesViewModel.isPaginating.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    when(moviesListState){
        is Resource.Loading<*> -> FullScreenLoading()
        is Resource.Success<*> ->{
            val movieData  = (moviesListState as Resource.Success<MovieDataModel>).data
            MovieContent(movieData,onMovieClick,
                onUpdateClick = {
                    movieId -> scope.launch { moviesViewModel.updateMovieName(movieId) }
                },
                onLoadMore = { moviesViewModel.loadMoreMovies() },
                isPaginating = isPaginating
            )
        }
        is Resource.Error<*> ->{
            LaunchedEffect(moviesListState.message) {
                context.toast(moviesListState.message.toString())
            }
        }
    }
}

@Composable
fun MovieContent(
    movieData: MovieDataModel?,
    onMovieClick: (Int) -> Unit,
    onUpdateClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    isPaginating: Boolean
) {
    if (movieData == null) {
        Text("No data available")
        return
    }
    val listState = rememberLazyListState()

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

        LazyColumn(state = listState) {
            items(
                items = movieData.results.orEmpty(),
                key = { it.id }
            ) {
                show ->
                ShowItem(show, onMovieClick,onUpdateClick)
            }
            if (isPaginating) {
                item(key = "ProgressBar") {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        // Check if we need to load more
        val layoutInfo = listState.layoutInfo
        val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        val totalItems = layoutInfo.totalItemsCount

        if (lastVisibleItemIndex >= totalItems - 5 && totalItems > 0) {
            LaunchedEffect(lastVisibleItemIndex) {
                onLoadMore()
            }
        }
    }
}


@Composable
fun ShowItem(show: Show, onMovieClick: (Int) -> Unit, onUpdateClick: (Int) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .background(Color(0xFFEEEEEE))
            .clickable(
                interactionSource = interactionSource,
                indication = rememberRipple(),
                onClick = { onMovieClick(show.id) }
            )

    ) {
        Text(
            text = show.original_name,
            fontWeight = FontWeight.Bold
        )
        if (show.isUpdating) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Text(
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = rememberRipple(),
                    onClick = { onUpdateClick(show.id) }
                ),
                text = show.overview,
                color = Color.DarkGray
            )
        }
    }
}
