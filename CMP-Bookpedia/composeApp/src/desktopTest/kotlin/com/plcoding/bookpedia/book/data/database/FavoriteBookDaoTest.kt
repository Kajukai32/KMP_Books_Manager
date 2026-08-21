package com.plcoding.bookpedia.book.data.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.plcoding.bookpedia.book.data.database.entities.BookEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteBookDaoTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var db: FavoriteBookDataBase
    private lateinit var dbFile: File

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        dbFile = File(System.getProperty("java.io.tmpdir"), "test_book_${System.nanoTime()}.db")
        db = Room.databaseBuilder<FavoriteBookDataBase>(
            name = dbFile.absolutePath
        ).setDriver(BundledSQLiteDriver()).build()
    }

    @AfterTest
    fun tearDown() {
        db.close()
        dbFile.delete()
        Dispatchers.resetMain()
    }

    private fun testEntity(
        id: String = "OL123W",
        title: String = "Test Book",
        description: String? = "A test description"
    ) = BookEntity(
        id = id,
        title = title,
        description = description,
        imageUrl = "https://example.com/cover.jpg",
        languages = listOf("eng"),
        authors = listOf("Author A"),
        fistPublishYear = "2020",
        ratingAverage = 4.5,
        ratingsCount = 100,
        numberPagesMedian = 300,
        numberOfEditions = 2,
    )

    @Test
    fun upsertAndGetFavorite_returnsCorrectBook() = runTest {
        db.favoritesBookDao.upsertBookToFavorites(testEntity())

        val result = db.favoritesBookDao.getFavoriteBook("OL123W")

        assertEquals("Test Book", result?.title)
        assertEquals("A test description", result?.description)
    }

    @Test
    fun upsertAndGetFavorite_nonexistentId_returnsNull() = runTest {
        val result = db.favoritesBookDao.getFavoriteBook("nonexistent")
        assertNull(result)
    }

    @Test
    fun upsertOverwritesExisting() = runTest {
        db.favoritesBookDao.upsertBookToFavorites(testEntity(title = "Original"))
        db.favoritesBookDao.upsertBookToFavorites(testEntity(title = "Updated"))

        val result = db.favoritesBookDao.getFavoriteBook("OL123W")
        assertEquals("Updated", result?.title)
    }

    @Test
    fun getAllFavorites_returnsAllBooks() = runTest {
        db.favoritesBookDao.upsertBookToFavorites(testEntity(id = "OL1W", title = "Book 1"))
        db.favoritesBookDao.upsertBookToFavorites(testEntity(id = "OL2W", title = "Book 2"))
        db.favoritesBookDao.upsertBookToFavorites(testEntity(id = "OL3W", title = "Book 3"))

        val results = db.favoritesBookDao.getFavoriteBooks().first()

        assertEquals(3, results.size)
    }

    @Test
    fun getAllFavorites_emptyTable_returnsEmptyList() = runTest {
        val results = db.favoritesBookDao.getFavoriteBooks().first()
        assertTrue(results.isEmpty())
    }

    @Test
    fun removeBookFromFavorites_deletesBook() = runTest {
        db.favoritesBookDao.upsertBookToFavorites(testEntity(id = "OL1W"))
        db.favoritesBookDao.upsertBookToFavorites(testEntity(id = "OL2W"))

        db.favoritesBookDao.removeBookFromFavorites("OL1W")

        val results = db.favoritesBookDao.getFavoriteBooks().first()
        assertEquals(1, results.size)
        assertEquals("OL2W", results.first().id)
    }

    @Test
    fun removeBookFromFavorites_nonexistentId_doesNotCrash() = runTest {
        db.favoritesBookDao.removeBookFromFavorites("nonexistent")

        val results = db.favoritesBookDao.getFavoriteBooks().first()
        assertTrue(results.isEmpty())
    }
}
