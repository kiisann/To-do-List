package com.example.to_dolist.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    const val GIST_RAW_URL =
        "https://gist.githubusercontent.com/kiisann/2f86324411472cca8e66c6609f73d971/raw/todolist.json"

    private const val BASE_URL = "https://gist.githubusercontent.com/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
