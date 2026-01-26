package com.ashish.android.domain.usecase

import com.ashish.android.domain.entity.MovieDataModel
import com.ashish.android.domain.repository.MovieRepository
import com.ashish.domain.utils.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MovieUseCase @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke(page: Int): Flow<Result<MovieDataModel>> {
        return repository.getMovies(page)
    }
}