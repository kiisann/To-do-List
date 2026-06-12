package com.example.to_dolist.data.repository

import android.util.Log
import com.example.to_dolist.BuildConfig
import com.example.to_dolist.data.api.GithubApiClient
import com.example.to_dolist.data.api.RetrofitClient
import com.example.to_dolist.data.local.TodoDao
import com.example.to_dolist.data.local.TodoEntity
import com.example.to_dolist.data.local.toDomainModel
import com.example.to_dolist.data.local.toEntity
import com.example.to_dolist.data.model.GistFileContent
import com.example.to_dolist.data.model.GistUpdateRequest
import com.example.to_dolist.data.model.TodoItem
import com.example.to_dolist.data.model.toDomainModel
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class TodoRepository(private val todoDao: TodoDao) {

    private val gson = Gson()
    private val TAG = "TodoRepository"

    val todos: Flow<List<TodoItem>> = todoDao.getAllTodos().map { entities ->
        entities.map { it.toDomainModel() }
    }

    suspend fun initializeData() {
        val count = todoDao.getCount()
        if (count == 0) {
            val dtos = RetrofitClient.apiService.fetchTodos(RetrofitClient.GIST_RAW_URL)
            val entities = dtos.map { dto ->
                TodoEntity(
                    id = 0,
                    title = dto.title,
                    isCompleted = dto.isCompleted,
                    isPriority = dto.isPriority,
                    imageUrl = dto.imageUrl
                )
            }
            todoDao.insertAll(entities)
        }
    }

    suspend fun addTodo(title: String, isPriority: Boolean, dueDate: String?) {
        todoDao.insertOne(
            TodoEntity(id = 0, title = title, isCompleted = false, isPriority = isPriority, imageUrl = null, dueDate = dueDate)
        )
        syncToGist()
    }

    suspend fun updateTodo(todo: TodoItem) {
        todoDao.updateTodo(todo.toEntity())
        syncToGist()
    }

    suspend fun deleteTodo(todo: TodoItem) {
        todoDao.deleteTodo(todo.toEntity())
        syncToGist()
    }

    private suspend fun syncToGist() {
        try {
            val currentTodos = todoDao.getAllTodos().first()
            val domainTodos = currentTodos.map { it.toDomainModel() }
            val jsonContent = gson.toJson(domainTodos)

            val request = GistUpdateRequest(
                files = mapOf(BuildConfig.GIST_FILENAME to GistFileContent(content = jsonContent))
            )

            val response = GithubApiClient.githubApiService.updateGist(
                gistId = BuildConfig.GIST_ID,
                request = request
            )

            if (response.isSuccessful) {
                Log.d(TAG, "Gist synced (${domainTodos.size} todos)")
            } else {
                Log.e(TAG, "Sync failed: HTTP ${response.code()} — ${response.message()}")
                if (response.code() == 401) Log.e(TAG, "Invalid token. Update GITHUB_TOKEN in local.properties")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sync error: ${e.message}")
        }
    }
}
