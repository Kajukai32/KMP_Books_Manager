package com.plcoding.bookpedia.book.presentation.bookdetails

import com.plcoding.bookpedia.book.domain.model.Book

sealed interface BookDetailAction {
    data object OnBackClick : BookDetailAction
    data object OnFavClick : BookDetailAction
    data class OnSelectedBookChange(val book: Book) : BookDetailAction
}