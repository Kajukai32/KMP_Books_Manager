package com.plcoding.bookpedia.book.domain.model

data class Book(
    val id: String = "",
    val title: String = "",
    val authors: List<String> = listOf(),
    val description: String? = null,
    val imageUrl: String = "",
    val languages: List<String> = listOf(),
    val firstPublishYear: String? = null,
    val averageRating: Double? = 0.0,
    val ratingCount: Int? = null,
    val numberOfPages: Int? = null,
    val numberEditions: Int = 0,
)
