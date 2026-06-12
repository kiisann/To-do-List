package com.example.to_dolist.data.api

import com.example.to_dolist.data.model.GistUpdateRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.Path
interface GithubApiService {
    @PATCH("gists/{gist_id}")
    suspend fun updateGist(
        @Path("gist_id") gistId: String,
        @Body request: GistUpdateRequest
    ): Response<ResponseBody>
}
