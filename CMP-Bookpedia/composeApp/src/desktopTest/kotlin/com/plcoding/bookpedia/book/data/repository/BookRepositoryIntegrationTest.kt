package com.plcoding.bookpedia.book.data.repository

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.plcoding.bookpedia.book.data.database.FavoriteBookDataBase
import com.plcoding.bookpedia.book.data.dto.BookWorkDTO
import com.plcoding.bookpedia.book.data.dto.SearchResponseDto
import com.plcoding.bookpedia.book.data.dto.SearchedBookDto
import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.data.fake.FakeRemoteBookDataSource
import com.plcoding.bookpedia.core.domain.DataError
import com.plcoding.bookpedia.core.domain.Result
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookRepositoryIntegrationTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var db: FavoriteBookDataBase
    private lateinit var dbFile: File
    private lateinit var fakeRemote: FakeRemoteBookDataSource
    private lateinit var repository: DefaultBookRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        dbFile = File(System.getProperty("java.io.tmpdir"), "test_repo_${System.nanoTime()}.db")
        db = Room.databaseBuilder<FavoriteBookDataBase>(
            name = dbFile.absolutePath
        ).setDriver(BundledSQLiteDriver()).build()
        fakeRemote = FakeRemoteBookDataSource()
        repository = DefaultBookRepository(fakeRemote, db.favoritesBookDao)
    }

    @AfterTest
    fun tearDown() {
        db.close()
        dbFile.delete()
        Dispatchers.resetMain()
    }

    private fun testBook(
        id: String = "OL123W",
        title: String = "Test Book",
        description: String? = null
    ) = Book(
        id = id,
        title = title,
        description = description,
        imageUrl = "https://example.com/cover.jpg",
        languages = listOf("eng"),
        authors = listOf("Author A"),
        firstPublishYear = "2020",
        averageRating = 4.5,
        ratingCount = 100,
        numberOfPages = 300,
        numberEditions = 2,
    )

    private fun testSearchedBookDto(
        id: String = "/works/OL123W",
        title: String = "Test Book"
    ) = SearchedBookDto(
        id = id,
        title = title,
        authorNames = listOf("Author A"),
        coverKey = "cover123",
        languages = listOf("eng"),
        firstPublishYear = 2020,
        averageRating = 4.5,
        ratingCount = 100,
        numberPagesMedian = 300,
        numberEditions = 2,
    )

    // --- searchBooks ---

    @Test
    fun searchBooks_delegatesToRemote_andReturnsResults() = runTest {
        fakeRemote.searchResponse = Result.Success(
            SearchResponseDto(results = listOf(testSearchedBookDto()))
        )

        val result = repository.searchBooks("kotlin")

        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success).data.size)
        assertEquals("Test Book", result.data.first().title)
        assertEquals(1, fakeRemote.searchCallCount)
    }

    @Test
    fun searchBooks_remoteError_propagatesError() = runTest {
        fakeRemote.searchResponse = Result.Error(DataError.Remote.SERVER)

        val result = repository.searchBooks("kotlin")

        assertTrue(result is Result.Error)
        assertEquals(DataError.Remote.SERVER, (result as Result.Error).error)
    }

    // --- getBookDescription ---

    @Test
    fun getBookDescription_localFirst_returnsLocalDescription() = runTest {
        val book = testBook(id = "OL123W", title = "Local Book", description = "Local desc")
        repository.markBookAsFavorite(book)

        val result = repository.getBookDescription("OL123W")

        assertTrue(result is Result.Success)
        assertEquals("Local desc", (result as Result.Success).data)
        assertEquals(0, fakeRemote.bookDetailsCallCount)
    }

    @Test
    fun getBookDescription_notInLocal_fallsBackToRemote() = runTest {
        fakeRemote.bookDetailsResponse = Result.Success(BookWorkDTO(description = "Remote desc"))

        val result = repository.getBookDescription("OL456W")

        assertTrue(result is Result.Success)
        assertEquals("Remote desc", (result as Result.Success).data)
        assertEquals(1, fakeRemote.bookDetailsCallCount)
    }

    @Test
    fun getBookDescription_notInLocal_remoteError_propagatesError() = runTest {
        fakeRemote.bookDetailsResponse = Result.Error(DataError.Remote.SERVER)

        val result = repository.getBookDescription("OL456W")

        assertTrue(result is Result.Error)
        assertEquals(DataError.Remote.SERVER, (result as Result.Error).error)
    }

    // --- favorites ---

    @Test
    fun markAsFavorite_andQuery_returnsBook() = runTest {
        val book = testBook(id = "OL1W", title = "Fav Book")

        repository.markBookAsFavorite(book)

        val favorites = repository.getAllFavoriteBook().first()
        assertEquals(1, favorites.size)
        assertEquals("Fav Book", favorites.first().title)
    }

    @Test
    fun deleteFromFavorites_removesBook() = runTest {
        repository.markBookAsFavorite(testBook(id = "OL1W"))
        repository.markBookAsFavorite(testBook(id = "OL2W"))

        repository.deleteFromFavorites("OL1W")

        val favorites = repository.getAllFavoriteBook().first()
        assertEquals(1, favorites.size)
        assertEquals("OL2W", favorites.first().id)
    }

    @Test
    fun isBookFavorite_trueWhenPresent() = runTest {
        repository.markBookAsFavorite(testBook(id = "OL1W"))

        val isFavorite = repository.isBookFavorite("OL1W").first()

        assertTrue(isFavorite)
    }

    @Test
    fun isBookFavorite_falseWhenAbsent() = runTest {
        val isFavorite = repository.isBookFavorite("nonexistent").first()

        assertEquals(false, isFavorite)
    }

    @Test
    fun isBookFavorite_updatesAfterDelete() = runTest {
        repository.markBookAsFavorite(testBook(id = "OL1W"))

        repository.deleteFromFavorites("OL1W")

        val isFavorite = repository.isBookFavorite("OL1W").first()
        assertEquals(false, isFavorite)
    }
}
