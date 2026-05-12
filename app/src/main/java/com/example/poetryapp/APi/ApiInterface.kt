package com.example.poetryapp.APi

import com.example.poetryapp.Response.DeleteResponse
import com.example.poetryapp.Response.GetPoetryResponse
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiInterface {
    @GET("getpoetry.php")
    fun getPoetry(): Call<GetPoetryResponse>

    @FormUrlEncoded
    @POST("deletepoerty.php")
    fun deletepoetry(@Field("poetry_id") poetry_id: String): Call<DeleteResponse>

    @FormUrlEncoded
    @POST("addpoetry.php")
    fun addpoetry(
        @Field("poetry") poetryData: String,
        @Field("poet_name") poet_name: String
    ): Call<DeleteResponse>

    @FormUrlEncoded
    @POST("updatepoetry.php")
    fun updatepoetry(
        @Field("poetry_data") poetryData: String,
        @Field("id") id: String
    ): Call<DeleteResponse>
}
