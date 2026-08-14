package com.plcoding.bookpedia.book.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.plcoding.bookpedia.book.data.database.entities.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteBooksDAO {

    @Upsert
    suspend fun upsertBookToFavorites(book: BookEntity)

    @Query("SELECT * FROM BookEntity")
    fun getFavoriteBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM BookEntity WHERE id = :id")
    suspend fun getFavoriteBook(id: String): BookEntity?

    @Query("DELETE FROM BookEntity WHERE id = :id")
    suspend fun removeBookFromFavorites(id: String)
}