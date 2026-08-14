package com.plcoding.bookpedia.book.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.plcoding.bookpedia.book.domain.model.Book

@Entity
data class BookEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String,
    val title: String,
    val description: String?,
    val imageUrl: String,
    val languages: List<String>,
    val authors: List<String> ,
    val fistPublishYear: String?,
    val ratingAverage: Double?,
    val ratingsCount: Int?,
    val numberPagesMedian: Int?,
    val numberOfEditions: Int,
)
