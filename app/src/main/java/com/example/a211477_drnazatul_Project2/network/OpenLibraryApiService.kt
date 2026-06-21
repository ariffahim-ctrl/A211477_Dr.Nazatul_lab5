package com.example.a211477_drnazatul_Project2.data

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService {
    // Hits https://openlibrary.org/search.json?q={keyword}
    @GET("search.json")
    fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 3 // Grab just the top 3 matches to keep it fast
    ): Call<BookResponse>
}