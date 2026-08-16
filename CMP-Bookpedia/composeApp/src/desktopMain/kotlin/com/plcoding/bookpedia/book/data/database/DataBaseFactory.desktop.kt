package com.plcoding.bookpedia.book.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File

actual class DataBaseFactory {
    actual fun create(): RoomDatabase.Builder<FavoriteBookDataBase> {
        val dbFile = File(System.getProperty("user.home"), FavoriteBookDataBase.DB_NAME)
        return Room.databaseBuilder<FavoriteBookDataBase>(
            name = dbFile.absolutePath
        )
    }
}
