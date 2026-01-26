package com.ashish.android.domain.repository

import com.ashish.android.domain.entity.MovieDataModel
import com.ashish.domain.utils.Result
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getMovies(page: Int): Flow<Result<MovieDataModel>>
}