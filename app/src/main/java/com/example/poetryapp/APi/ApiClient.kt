package com.example.poetryapp.APi

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private var RETROFIT: Retrofit? = null

    fun getclient(): Retrofit {
        if (RETROFIT == null) {
            val okHttpClient = OkHttpClient.Builder().build()
            val gson = GsonBuilder().create()
            RETROFIT = Retrofit.Builder()
                .baseUrl("https://your-api-url.com/") // Replace with actual base URL
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
        }
        return RETROFIT!!
    }
}
