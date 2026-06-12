package com.example.to_dolist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.to_dolist.data.model.TodoItem

@Entity(tableName = "todo_items")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val isCompleted: Boolean,
    val isPriority: Boolean,
    val imageUrl: String?,
    val dueDate: String? = null   // Kolom baru — nullable, default NULL
)

fun TodoEntity.toDomainModel(): TodoItem = TodoItem(
    id = id,
    title = title,
    isCompleted = isCompleted,
    isPriority = isPriority,
    imageUrl = imageUrl,
    dueDate = dueDate
)

fun TodoItem.toEntity(): TodoEntity = TodoEntity(
    id = id,
    title = title,
    isCompleted = isCompleted,
    isPriority = isPriority,
    imageUrl = imageUrl,
    dueDate = dueDate
)
