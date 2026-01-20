package com.ashish.data.network

import com.ashish.android.domain.entity.MovieDataModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MovieService {

    @GET("tv/on_the_air")
    suspend fun getMovieService(@Query("language") language: String = "en-US",
                                @Query("page") page: Int = 1): Response<MovieDataModel>
}