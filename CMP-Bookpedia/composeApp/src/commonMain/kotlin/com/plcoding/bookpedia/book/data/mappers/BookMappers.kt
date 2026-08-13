package com.plcoding.bookpedia.book.data.mappers

import com.plcoding.bookpedia.book.data.dto.SearchedBookDto
import com.plcoding.bookpedia.book.domain.model.Book

fun SearchedBookDto.toDomain(): Book {

    return Book(
        id = id.substringAfterLast("/"),
        title = title,
        authors = authorNames ?: listOf(),
        description = null,
        imageUrl = if (coverKey != null) {
            "https://covers.openlibrary.org/b/olid/${coverKey}-L.jpg"
        } else if (coverAlternativeKey != null) {
            "https://covers.openlibrary.org/b/id/${coverAlternativeKey}-L.jpg"
        } else {
            ""
        },
        languages = languages ?: listOf(),
        firstPublishYear = firstPublishYear.toString(),
        averageRating = averageRating,
        ratingCount = ratingCount,
        numberOfPages = numberPagesMedian,
        numberEditions = numberEditions ?: 1
    )
}