package com.ashish.android.movies.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashish.android.domain.entity.MovieDataModel
import com.ashish.android.domain.usecase.MovieUseCase
import com.ashish.domain.utils.DispatcherProvider
import com.ashish.domain.utils.Resource
import com.ashish.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieViewModel @Inject constructor(
    val movieUseCase: MovieUseCase,
    val dispatcherProvider: DispatcherProvider
) : ViewModel() {

    private val _movies = MutableStateFlow<Resource<MovieDataModel>>(Resource.Loading())
    val movies: StateFlow<Resource<MovieDataModel>> get() = _movies.asStateFlow()

    fun getMovies() {
        if (_movies.value is Resource.Success) return
        _movies.value = Resource.Loading()
        viewModelScope.launch(dispatcherProvider.main) {
            movieUseCase.invoke().flowOn(dispatcherProvider.io)
                .catch { _movies.value = Resource.Error(it.message.toString()) }
                .collect { response ->
                    when (response) {
                        is Result.Loading -> _movies.value = Resource.Loading()
                        is Result.Error -> _movies.value = Resource.Error(response.message)
                        is Result.Success -> _movies.value = Resource.Success(response.data)
                    }

                }
        }
    }

    fun updateMovieName(movieId: Int) {
        viewModelScope.launch(dispatcherProvider.main) {
            _movies.update { currentState ->
                if (currentState is Resource.Success) {
                    val updatedResults = currentState.data!!.results?.map {
                        if (it.id == movieId) it.copy(isUpdating = true) else it
                    }
                    Resource.Success(currentState.data!!.copy(results = updatedResults))
                } else {
                    currentState
                }
            }

            delay(1000) // Simulate network delay

            // Now, update the item with the new name and reset the loading state
            _movies.update { currentState ->
                if (currentState is Resource.Success && currentState.data != null) {
                    val updatedResults = currentState.data!!.results?.map {
                        if (it.id == movieId) {
                            it.copy(
                                original_name = "${it.original_name} (Updated)",
                                isUpdating = false
                            )
                        } else {
                            it
                        }
                    }
                    Resource.Success(currentState.data!!.copy(results = updatedResults))
                } else {
                    // If not in a success state or data is null, return the state unchanged.
                    currentState
                }
            }
        }
    }
}
