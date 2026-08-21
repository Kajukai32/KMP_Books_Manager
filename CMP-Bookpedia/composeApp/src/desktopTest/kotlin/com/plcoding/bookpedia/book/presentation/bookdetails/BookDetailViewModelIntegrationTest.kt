package com.plcoding.bookpedia.book.presentation.bookdetails

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.plcoding.bookpedia.book.data.database.FavoriteBookDataBase
import com.plcoding.bookpedia.book.data.dto.BookWorkDTO
import com.plcoding.bookpedia.book.data.repository.DefaultBookRepository
import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.data.fake.FakeRemoteBookDataSource
import com.plcoding.bookpedia.core.domain.DataError
import com.plcoding.bookpedia.core.domain.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailViewModelIntegrationTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var db: FavoriteBookDataBase
    private lateinit var dbFile: File
    private lateinit var fakeRemote: FakeRemoteBookDataSource
    private lateinit var repository: DefaultBookRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        dbFile = File(System.getProperty("java.io.tmpdir"), "test_vm_${System.nanoTime()}.db")
        db = Room.databaseBuilder<FavoriteBookDataBase>(
            name = dbFile.absolutePath
        ).setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(testDispatcher)
            .build()
        fakeRemote = FakeRemoteBookDataSource()
        repository = DefaultBookRepository(fakeRemote, db.favoritesBookDao)
    }

    @AfterTest
    fun tearDown() {
        db.close()
        dbFile.delete()
        Dispatchers.resetMain()
    }

    private val testBookId = "OL123W"

    private fun testBook(
        id: String = testBookId,
        title: String = "Integration Test Book"
    ) = Book(
        id = id,
        title = title,
        imageUrl = "https://example.com/cover.jpg",
        languages = listOf("eng"),
        authors = listOf("Author A"),
        firstPublishYear = "2020",
        averageRating = 4.5,
        ratingCount = 100,
        numberOfPages = 300,
        numberEditions = 2,
    )

    // --- Description ---

    @Test
    fun getBookDescription_fetchesFromRemote() = runTest {
        fakeRemote.bookDetailsResponse = Result.Success(
            BookWorkDTO(description = "A great book about testing")
        )

        val vm = BookDetailViewModel(repository, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(testBook()))
        testScheduler.advanceUntilIdle()

        assertEquals("A great book about testing", vm.bookDetailViewModelState.value.book?.description)
        assertFalse(vm.bookDetailViewModelState.value.isLoading)
        assertEquals(1, fakeRemote.bookDetailsCallCount)
    }

    @Test
    fun getBookDescription_usesLocalWhenAvailable() = runTest {
        val bookWithDesc = testBook().copy(description = "Local description")
        repository.markBookAsFavorite(bookWithDesc)

        val vm = BookDetailViewModel(repository, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(testBook()))
        testScheduler.advanceUntilIdle()

        assertEquals("Local description", vm.bookDetailViewModelState.value.book?.description)
        assertEquals(0, fakeRemote.bookDetailsCallCount)
    }

    @Test
    fun getBookDescription_remoteError_setsLoadingFalse() = runTest {
        fakeRemote.bookDetailsResponse = Result.Error(DataError.Remote.SERVER)

        val vm = BookDetailViewModel(repository, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(testBook()))
        testScheduler.advanceUntilIdle()

        assertFalse(vm.bookDetailViewModelState.value.isLoading)
    }

    // --- Favorites through real DAO ---

    @Test
    fun markAsFavorite_persistsToDatabase() = runTest {
        fakeRemote.bookDetailsResponse = Result.Success(BookWorkDTO(description = null))

        val vm = BookDetailViewModel(repository, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(testBook()))
        testScheduler.advanceUntilIdle()

        vm.onAction(BookDetailAction.OnFavClick)
        testScheduler.advanceUntilIdle()

        assertTrue(vm.bookDetailViewModelState.value.isFavorite)
        val entity = db.favoritesBookDao.getFavoriteBook(testBookId)
        assertEquals("Integration Test Book", entity?.title)
    }

    @Test
    fun deleteFavorite_removesFromDatabase() = runTest {
        repository.markBookAsFavorite(testBook())

        val vm = BookDetailViewModel(repository, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(testBook()))
        testScheduler.advanceUntilIdle()

        assertTrue(vm.bookDetailViewModelState.value.isFavorite)

        vm.onAction(BookDetailAction.OnFavClick)
        testScheduler.advanceUntilIdle()

        assertFalse(vm.bookDetailViewModelState.value.isFavorite)
        val entity = db.favoritesBookDao.getFavoriteBook(testBookId)
        assertEquals(null, entity)
    }

    @Test
    fun favoriteObservable_updatesWhenBookMarkedExternally() = runTest {
        val vm = BookDetailViewModel(repository, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(testBook()))
        testScheduler.advanceUntilIdle()

        assertFalse(vm.bookDetailViewModelState.value.isFavorite)

        repository.markBookAsFavorite(testBook())
        testScheduler.advanceUntilIdle()

        assertTrue(vm.bookDetailViewModelState.value.isFavorite)
    }
}
