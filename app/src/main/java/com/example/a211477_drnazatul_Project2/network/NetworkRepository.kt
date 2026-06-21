package com.example.a211477_drnazatul_Project2.data

import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NetworkRepository {

    private val apiService: OpenLibraryApiService

    init {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(OpenLibraryApiService::class.java)
    }

    fun fetchEducationalResources(keyword: String, onResult: (List<BookDoc>?) -> Unit) {
        apiService.searchBooks(keyword).enqueue(object : Callback<BookResponse> {
            override fun onResponse(call: Call<BookResponse>, response: Response<BookResponse>) {
                if (response.isSuccessful) {
                    onResult(response.body()?.docs)
                } else {
                    Log.e("NetworkRepository", "API Error response code: ${response.code()}")
                    onResult(null)
                }
            }

            override fun onFailure(call: Call<BookResponse>, t: Throwable) {
                Log.e("NetworkRepository", "Network failure when calling API", t)
                onResult(null)
            }
        })
    }
}