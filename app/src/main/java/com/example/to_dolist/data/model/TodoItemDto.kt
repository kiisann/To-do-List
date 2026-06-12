package com.example.to_dolist.data.model

import com.google.gson.annotations.SerializedName

data class TodoItemDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("isCompleted")
    val isCompleted: Boolean,

    @SerializedName("isPriority")
    val isPriority: Boolean,

    @SerializedName("imageUrl")
    val imageUrl: String?,

    @SerializedName("dueDate")
    val dueDate: String? = null
)

fun TodoItemDto.toDomainModel(): TodoItem = TodoItem(
    id = id,
    title = title,
    isCompleted = isCompleted,
    isPriority = isPriority,
    imageUrl = imageUrl,
    dueDate = dueDate
)
