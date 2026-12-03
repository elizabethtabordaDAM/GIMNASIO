package com.example.gimnasio.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://6b117e7e1d9340df4e96fa6b.mockapi.io/"

    val api: GimnasioApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GimnasioApiService::class.java)
}