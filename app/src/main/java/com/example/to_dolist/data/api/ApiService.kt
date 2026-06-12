package com.example.to_dolist.data.api

import com.example.to_dolist.data.model.TodoItemDto
import retrofit2.http.GET
import retrofit2.http.Url

interface ApiService {
    @GET
    suspend fun fetchTodos(@Url url: String): List<TodoItemDto>
}
