package com.example.ternakku.data.remote

import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ========================
    // AUTH ENDPOINTS
    // ========================
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<JsonElement>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<JsonElement>

    // ========================
    // HEWAN CRUDS ENDPOINTS (Protected by JWT Middleware)
    // ========================
    @GET("hewan")
    suspend fun getAllHewan(
        @Query("search") search: String? = null
    ): Response<JsonElement>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<JsonElement>

    @POST("hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<JsonElement>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<JsonElement>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<JsonElement>
}
