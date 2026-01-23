package com.ashish.android.movies.ui.route

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MovieDetailScreen(movieId: Int) {
    DetailScreen(movieId)

}
@Composable
fun DetailScreen(movieId: Int) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("This is Movie Detail Screen and movie ID is =  $movieId")

    }

}