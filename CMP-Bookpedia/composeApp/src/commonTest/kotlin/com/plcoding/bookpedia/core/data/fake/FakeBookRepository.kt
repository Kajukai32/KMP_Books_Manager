package com.plcoding.bookpedia.core.data.fake

import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.domain.BookRepository
import com.plcoding.bookpedia.core.domain.DataError
import com.plcoding.bookpedia.core.domain.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeBookRepository : BookRepository {

    private val favoriteBooks = MutableStateFlow<List<Book>>(emptyList())

    var searchResult: List<Book> = emptyList()
    var searchError: DataError.Remote? = null
    var bookDescription: String? = "Fake description"
    var descriptionError: DataError.Remote? = null

    override suspend fun searchBooks(query: String): Result<List<Book>, DataError.Remote> {
        return if (searchError != null) {
            Result.Error(searchError!!)
        } else {
            Result.Success(searchResult)
        }
    }

    override suspend fun getBookDescription(bookId: String): Result<String?, DataError.Remote> {
        return if (descriptionError != null) {
            Result.Error(descriptionError!!)
        } else {
            Result.Success(bookDescription)
        }
    }

    override fun getAllFavoriteBook(): Flow<List<Book>> {
        return favoriteBooks
    }

    override fun isBookFavorite(id: String): Flow<Boolean> {
        return favoriteBooks.map { books -> books.any { it.id == id } }
    }

    override suspend fun markBookAsFavorite(book: Book): Result<Unit, DataError.Local> {
        favoriteBooks.update { current -> current + book }
        return Result.Success(Unit)
    }

    override suspend fun deleteFromFavorites(id: String) {
        favoriteBooks.update { current -> current.filter { it.id != id } }
    }
}
