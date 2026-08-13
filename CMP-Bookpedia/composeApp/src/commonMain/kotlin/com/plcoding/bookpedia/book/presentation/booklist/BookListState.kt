package com.plcoding.bookpedia.book.presentation.booklist

import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.presentation.UiText

data class BookListState(
    val searchQuery: String = "Kotlin",
    val searchResult: List<Book> = emptyList(),
    val favoriteBooks: List<Book> = emptyList(),
    val selectedTabIndex: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: UiText? = null,
)

//val books = (1..20).map { index ->
//    Book(
//        id = "Book$index",
//        title = "Book number $index",
//        imageUrl = "Https = //$index",
//        authors = listOf("Author $index"),
//        description = "desc $index",
//        averageRating = index.toDouble(),
//        numberEditions = 1,
//        numberOfPages = 100,
//        firstPublishYear = null
//    )
//}
