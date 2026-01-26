package com.ashish.data.repository

import com.ashish.android.domain.entity.MovieDataModel
import com.ashish.android.domain.repository.MovieRepository
import com.ashish.data.network.MovieService
import com.ashish.data.utils.NetworkBoundResource
import com.ashish.domain.utils.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val movieService: MovieService,
    private val networkBoundResource: NetworkBoundResource): MovieRepository {

        override suspend fun getMovies(page: Int): Flow<Result<MovieDataModel>> {
        return networkBoundResource.downloadData { movieService.getMovieService(page = page) }
    }
}