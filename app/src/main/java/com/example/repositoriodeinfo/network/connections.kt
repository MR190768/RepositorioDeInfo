package com.example.repositoriodeinfo.network

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import com.example.repositoriodeinfo.models.user
import com.example.repositoriodeinfo.models.resources

interface connections {
    companion object {
        private const val BASE_URL = "https://68e99f48f1eeb3f856e47608.mockapi.io/DPS/api/"
        val gson = GsonBuilder().setLenient().create()

        fun create(): connections {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
            return retrofit.create(connections::class.java)
        }
    }

    @GET("users")
    suspend fun getUsers(): List<user>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): user

    @POST("users")
    suspend fun createUser(@Body user: user): user

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body user: user): user

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Int)


    @GET("resources")
    suspend fun getResources(): List<resources>

    @GET("resources/{id}")
    suspend fun getResource(@Path("id") id: Int): resources

    @POST("resources")
    suspend fun createResource(@Body resource: resources): resources

    @PUT("resources/{id}")
    suspend fun updateResource(@Path("id") id: Int, @Body resource: resources): resources

    @DELETE("resources/{id}")
    suspend fun deleteResource(@Path("id") id: Int)

}