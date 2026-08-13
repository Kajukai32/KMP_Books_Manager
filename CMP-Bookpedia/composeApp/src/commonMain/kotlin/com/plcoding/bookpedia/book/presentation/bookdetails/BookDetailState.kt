package com.plcoding.bookpedia.book.presentation.bookdetails

import com.plcoding.bookpedia.book.domain.model.Book

data class BookDetailState(
    val isLoading: Boolean = true,
    val isFavorite: Boolean = false,
    val book: Book? = null
)