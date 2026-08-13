package com.plcoding.bookpedia.core.domain

import com.plcoding.bookpedia.book.domain.model.Book


interface BookRepository {

    suspend fun searchBooks(query: String): Result<List<Book>, DataError.Remote>
    suspend fun getBookDescription(bookId: String): Result<String?, DataError.Remote>
}