package com.example.to_dolist.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_items")
    fun getAllTodos(): Flow<List<TodoEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(todos: List<TodoEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOne(todo: TodoEntity)
    @Update
    suspend fun updateTodo(todo: TodoEntity)
    @Delete
    suspend fun deleteTodo(todo: TodoEntity)
    @Query("SELECT COUNT(*) FROM todo_items")
    suspend fun getCount(): Int
}
