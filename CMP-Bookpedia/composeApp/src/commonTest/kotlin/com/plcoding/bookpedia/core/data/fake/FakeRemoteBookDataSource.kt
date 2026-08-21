package com.plcoding.bookpedia.core.data.fake

import com.plcoding.bookpedia.book.data.dto.BookWorkDTO
import com.plcoding.bookpedia.book.data.dto.SearchResponseDto
import com.plcoding.bookpedia.book.data.dto.SearchedBookDto
import com.plcoding.bookpedia.book.data.network.RemoteBookDataSource
import com.plcoding.bookpedia.core.domain.DataError
import com.plcoding.bookpedia.core.domain.Result

class FakeRemoteBookDataSource : RemoteBookDataSource {

    var searchResponse: Result<SearchResponseDto, DataError.Remote> =
        Result.Success(SearchResponseDto(results = emptyList()))
    var bookDetailsResponse: Result<BookWorkDTO, DataError.Remote> =
        Result.Success(BookWorkDTO(description = null))

    var searchCallCount = 0
        private set
    var bookDetailsCallCount = 0
        private set

    override suspend fun searchBooks(
        query: String,
        resultLimit: Int?
    ): Result<SearchResponseDto, DataError.Remote> {
        searchCallCount++
        return searchResponse
    }

    override suspend fun getBookDetails(bookId: String): Result<BookWorkDTO, DataError.Remote> {
        bookDetailsCallCount++
        return bookDetailsResponse
    }
}
