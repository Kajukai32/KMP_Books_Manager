

package com.plcoding.bookpedia.book.data.database

import androidx.room.RoomDatabaseConstructor

expect class BookDataBaseConstructor : RoomDatabaseConstructor<FavoriteBookDataBase> {
    override fun initialize(): FavoriteBookDataBase
}