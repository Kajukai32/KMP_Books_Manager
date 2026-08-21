package com.plcoding.bookpedia.book.data.mappers

import com.plcoding.bookpedia.book.data.database.entities.BookEntity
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
        firstPublishYear = firstPublishYear?.toString(),
        averageRating = averageRating,
        ratingCount = ratingCount,
        numberOfPages = numberPagesMedian,
        numberEditions = numberEditions ?: 1
    )
}


fun Book.toEntity(): BookEntity {
    return BookEntity(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        languages = languages,
        authors = authors,
        fistPublishYear = firstPublishYear,
        ratingAverage = averageRating,
        ratingsCount = ratingCount,
        numberPagesMedian = numberOfPages,
        numberOfEditions = numberEditions
    )

}

fun BookEntity.toDomain(): Book {
    return Book(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        languages = languages,
        authors = authors,
        firstPublishYear = fistPublishYear,
        averageRating = ratingAverage,
        ratingCount = ratingsCount,
        numberOfPages = numberPagesMedian,
        numberEditions = numberOfEditions
    )

}