package com.example.a211477_drnazatul_Project2.data

import com.google.gson.annotations.SerializedName

// This matches the structural JSON response sent back by the Open Library Web API
data class BookResponse(
    @SerializedName("docs") val docs: List<BookDoc>
)

data class BookDoc(
    @SerializedName("title") val title: String,
    @SerializedName("author_name") val authorName: List<String>?,
    @SerializedName("first_publish_year") val publishYear: Int?,
    @SerializedName("key") val key: String
)