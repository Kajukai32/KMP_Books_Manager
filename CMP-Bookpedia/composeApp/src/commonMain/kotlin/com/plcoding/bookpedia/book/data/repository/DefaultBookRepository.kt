package com.plcoding.bookpedia.book.data.repository

import androidx.sqlite.SQLiteException
import com.plcoding.bookpedia.book.data.database.dao.FavoriteBooksDAO
import com.plcoding.bookpedia.book.data.mappers.toDomain
import com.plcoding.bookpedia.book.data.mappers.toEntity
import com.plcoding.bookpedia.book.data.network.RemoteBookDataSource
import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.domain.BookRepository
import com.plcoding.bookpedia.core.domain.DataError
import com.plcoding.bookpedia.core.domain.Result
import com.plcoding.bookpedia.core.domain.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map


class DefaultBookRepository(
    private val remoteBookDataSource: RemoteBookDataSource,
    private val favoriteBookDao: FavoriteBooksDAO
) : BookRepository {

    override suspend fun searchBooks(query: String): Result<List<Book>, DataError.Remote> {
        return remoteBookDataSource.searchBooks(query).map { dto ->
            dto.results.map { booksFromRemote ->
                booksFromRemote.toDomain()
            }

        }
    }

    override suspend fun getBookDescription(bookId: String): Result<String?, DataError.Remote> {
        val descFromLocal = favoriteBookDao.getFavoriteBook(bookId)?.description
        return if (descFromLocal != null) {
            Result.Success(descFromLocal)
        } else {
            remoteBookDataSource.getBookDetails(bookId).map { it.description }
        }

    }

    override fun getAllFavoriteBook(): Flow<List<Book>> {

        return favoriteBookDao.getFavoriteBooks().map { bookEntities ->
            bookEntities.map { book ->
                book.toDomain()
            }
        }
    }

    override fun isBookFavorite(id: String): Flow<Boolean> {
        return favoriteBookDao.getFavoriteBooks().map { list ->
            list.any { book ->
                book.id == id
            }
        }
    }

    override suspend fun markBookAsFavorite(book: Book): Result<Unit, DataError.Local> {

        return try {
            favoriteBookDao.upsertBookToFavorites(book.toEntity())
            Result.Success(Unit)
        } catch (e: SQLiteException) {
            Result.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun deleteFromFavorites(id: String) {
        favoriteBookDao.removeBookFromFavorites(id)
    }
}
