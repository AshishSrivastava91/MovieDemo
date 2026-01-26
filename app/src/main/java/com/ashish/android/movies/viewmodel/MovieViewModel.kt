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
    private val movieUseCase: MovieUseCase,
    private val dispatcherProvider: DispatcherProvider
) : ViewModel() {

    private val _movies = MutableStateFlow<Resource<MovieDataModel>>(Resource.Loading())
    val movies: StateFlow<Resource<MovieDataModel>> get() = _movies.asStateFlow()

    private val _isPaginating = MutableStateFlow(false)
    val isPaginating: StateFlow<Boolean> = _isPaginating.asStateFlow()

    private var currentPage = 1
    private var canLoadMore = true

    init {
        getMovies()
    }

    fun getMovies() {
        // This function is now only for the initial load.
        if (_movies.value is Resource.Success) return

        viewModelScope.launch(dispatcherProvider.main) {
            _movies.value = Resource.Loading()
            movieUseCase.invoke(page = 1) // Assumes use case takes a page number.
                .flowOn(dispatcherProvider.io)
                .catch { _movies.value = Resource.Error(it.message.toString()) }
                .collect { response ->
                    when (response) {
                        is Result.Success -> {
                            canLoadMore = (response.data.page ?: 1) < (response.data.total_pages ?: 1)
                            currentPage = 1
                            _movies.value = Resource.Success(response.data)
                        }
                        is Result.Error -> _movies.value = Resource.Error(response.message)
                        else -> {}
                    }
                }
        }
    }

    fun loadMoreMovies() {
        if (_isPaginating.value || !canLoadMore) return

        viewModelScope.launch(dispatcherProvider.main) {
            _isPaginating.value = true
            val nextPage = currentPage + 1

            movieUseCase.invoke(page = nextPage)
                .flowOn(dispatcherProvider.io)
                .catch { _isPaginating.value = false }
                .collect { response ->
                    when (response) {
                        is Result.Success -> {
                            val currentData = (_movies.value as? Resource.Success)?.data
                            canLoadMore = (response.data.page ?: 1) < (response.data.total_pages ?: 1)
                            currentPage = nextPage

                            val currentResults = currentData?.results.orEmpty()
                            val newResults = response.data.results.orEmpty()
                            val combinedList = currentResults + newResults

                            // Update the state with the appended list.
                            _movies.value = Resource.Success(
                                response.data.copy(results = combinedList, page = nextPage)
                            )
                        }
                        // Errors during pagination are ignored to not disrupt the user.
                        else -> {}
                    }
                    _isPaginating.value = false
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
                    currentState
                }
            }
        }
    }
}
