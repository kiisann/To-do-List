package com.example.to_dolist.data.model

data class TodoItem(
    val id: Int,
    val title: String,
    val isCompleted: Boolean,
    val isPriority: Boolean,
    val imageUrl: String?,
    val dueDate: String?      // Format: "yyyy-MM-dd", null jika tidak ada deadline
)
