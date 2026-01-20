package com.ashish.data.di

import com.ashish.android.domain.repository.MovieRepository
import com.ashish.data.repository.MovieRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds
    fun bindMovieRepository(lbgRepositoryImpl: MovieRepositoryImpl): MovieRepository
}