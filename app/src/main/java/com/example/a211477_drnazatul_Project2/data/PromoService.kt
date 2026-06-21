package com.example.a211477_drnazatul_Project2.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// 1. Data model turning the JSON from the internet into a clean Kotlin Object
data class PromoResponse(
    val code: String,
    val courseTitle: String,
    val discountPercentage: Int,
    val description: String,
    val validUntil: String
)

// 2. Interface mapping out the HTTP endpoint
interface PromoApiService {
    // We append the scanned code directly to the URL endpoint to get tailored details
    @GET("promos/{code}.json")
    suspend fun getPromoDetails(@Path("code") code: String): PromoResponse
}

// 3. Retrofit Client Instance pointing to a placeholder base URL
object RetrofitClient {
    // Using an open mock backend tool like mocky or jsonplaceholder to return data
    private const val BASE_URL = "https://run.mocky.io/v3/"

    val instance: PromoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PromoApiService::class.java)
    }
}