package com.example.mywebserviceapp

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("api/data")
    fun getData(): Call<ApiResponse>

    @POST("api/data")
    fun sendData(@Body request: UserRequest): Call<ApiResponse>

    @PUT("api/data/{id}")
    fun updateData(@Path("id") id: Int, @Body request: UserRequest): Call<ApiResponse>

    @DELETE("api/data/{id}")
    fun deleteData(@Path("id") id: Int): Call<ApiResponse>
}

data class UserData(
    val id: Int,
    val name: String,
    val email: String,
    val jurusan: String
)

data class ApiResponse(
    val message: String,
    val data: List<UserData>? = null
)

data class UserRequest(
    val name: String,
    val email: String,
    val jurusan: String
)
