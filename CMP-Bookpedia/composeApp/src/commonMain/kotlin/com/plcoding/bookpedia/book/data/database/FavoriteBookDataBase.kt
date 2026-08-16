package com.plcoding.bookpedia.book.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.plcoding.bookpedia.book.data.database.dao.FavoriteBooksDAO
import com.plcoding.bookpedia.book.data.database.entities.BookEntity

@Database(entities = [BookEntity::class], exportSchema = false, version = 1)
@ConstructedBy(BookDataBaseConstructor::class)
@TypeConverters(StringListTypeConverter::class)
abstract class FavoriteBookDataBase : RoomDatabase() {

    abstract val favoritesBookDao: FavoriteBooksDAO

    companion object {
        const val DB_NAME = "book.db"

    }
}