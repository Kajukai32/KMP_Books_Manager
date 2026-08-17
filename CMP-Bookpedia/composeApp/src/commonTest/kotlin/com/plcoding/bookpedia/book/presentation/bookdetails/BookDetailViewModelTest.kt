package com.plcoding.bookpedia.book.presentation.bookdetails

import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.data.fake.FakeBookRepository
import com.plcoding.bookpedia.core.domain.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeBookRepository
    private val testBookId = "test-book-123"

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeBookRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun getBookDescription_setsDescriptionOnBook() = runTest {
        fakeRepo.bookDescription = "A great book about Kotlin"

        val book = Book(id = testBookId, title = "Kotlin Book")
        val vm = BookDetailViewModel(fakeRepo, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(book))
        testScheduler.advanceUntilIdle()

        assertEquals("A great book about Kotlin", vm.bookDetailViewModelState.value.book?.description)
        assertFalse(vm.bookDetailViewModelState.value.isLoading)
    }

    @Test
    fun getBookDescription_errorKeepsLoadingFalse() = runTest {
        fakeRepo.descriptionError = DataError.Remote.SERVER

        val book = Book(id = testBookId, title = "Kotlin Book")
        val vm = BookDetailViewModel(fakeRepo, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(book))
        testScheduler.advanceUntilIdle()

        assertFalse(vm.bookDetailViewModelState.value.isLoading)
    }

    @Test
    fun markAsFavorite_togglesFavoriteState() = runTest {
        fakeRepo.bookDescription = "desc"
        val book = Book(id = testBookId, title = "Favorite Test")
        val vm = BookDetailViewModel(fakeRepo, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(book))
        testScheduler.advanceUntilIdle()

        assertFalse(vm.bookDetailViewModelState.value.isFavorite)

        vm.onAction(BookDetailAction.OnFavClick)
        testScheduler.advanceUntilIdle()

        assertTrue(vm.bookDetailViewModelState.value.isFavorite)
    }

    @Test
    fun deleteFavorite_togglesFavoriteOff() = runTest {
        fakeRepo.bookDescription = "desc"
        val book = Book(id = testBookId, title = "Delete Fav")
        fakeRepo.markBookAsFavorite(book)

        val vm = BookDetailViewModel(fakeRepo, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        vm.onAction(BookDetailAction.OnSelectedBookChange(book))
        testScheduler.advanceUntilIdle()

        assertTrue(vm.bookDetailViewModelState.value.isFavorite)

        vm.onAction(BookDetailAction.OnFavClick)
        testScheduler.advanceUntilIdle()

        assertFalse(vm.bookDetailViewModelState.value.isFavorite)
    }

    @Test
    fun onSelectedBookChange_setsBook() = runTest {
        val vm = BookDetailViewModel(fakeRepo, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        val book = Book(id = testBookId, title = "My Book", authors = listOf("Author A"))
        vm.onAction(BookDetailAction.OnSelectedBookChange(book))
        testScheduler.advanceUntilIdle()

        assertEquals("My Book", vm.bookDetailViewModelState.value.book?.title)
        assertEquals(listOf("Author A"), vm.bookDetailViewModelState.value.book?.authors)
    }

    @Test
    fun isLoading_startsTrue() = runTest {
        val vm = BookDetailViewModel(fakeRepo, testBookId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookDetailViewModelState.collect {}
        }

        assertTrue(vm.bookDetailViewModelState.value.isLoading)
    }
}
