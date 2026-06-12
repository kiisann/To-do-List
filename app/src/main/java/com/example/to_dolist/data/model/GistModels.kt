package com.example.to_dolist.data.model

import com.google.gson.annotations.SerializedName

data class GistFileContent(
    @SerializedName("content")
    val content: String
)

data class GistUpdateRequest(
    @SerializedName("files")
    val files: Map<String, GistFileContent>
)
