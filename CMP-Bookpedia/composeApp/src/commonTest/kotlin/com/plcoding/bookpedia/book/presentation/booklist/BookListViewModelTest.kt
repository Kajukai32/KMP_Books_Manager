package com.plcoding.bookpedia.book.presentation.booklist

import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.data.fake.FakeBookRepository
import com.plcoding.bookpedia.core.domain.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
class BookListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeBookRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeBookRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = BookListViewModel(fakeRepo)

    @Test
    fun searchQuery_belowMinLength_doesNotTriggerSearch() = runTest {
        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }

        vm.onAction(BookListAction.OnSearchQueryChange("Ko"))
        advanceTimeBy(600)

        assertTrue(vm.bookListState.value.searchResult.isEmpty())
        assertEquals("Ko", vm.bookListState.value.searchQuery)
    }

    @Test
    fun searchQuery_meetsMinLength_triggersSearch() = runTest {
        fakeRepo.searchResult = listOf(
            Book(id = "1", title = "Kotlin in Action"),
            Book(id = "2", title = "Kotlin Coroutines")
        )

        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }

        vm.onAction(BookListAction.OnSearchQueryChange("Kotlin"))
        advanceTimeBy(600)

        assertEquals(2, vm.bookListState.value.searchResult.size)
        assertEquals("Kotlin in Action", vm.bookListState.value.searchResult[0].title)
        assertFalse(vm.bookListState.value.isLoading)
    }

    @Test
    fun searchQuery_blankResetsToCachedBooks() = runTest {
        fakeRepo.searchResult = listOf(Book(id = "1", title = "Kotlin"))

        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }

        vm.onAction(BookListAction.OnSearchQueryChange("Kotlin"))
        advanceTimeBy(600)

        assertEquals(1, vm.bookListState.value.searchResult.size)

        vm.onAction(BookListAction.OnSearchQueryChange(""))
        advanceTimeBy(600)

        assertEquals("", vm.bookListState.value.searchQuery)
    }

    @Test
    fun searchError_setsErrorMessage() = runTest {
        fakeRepo.searchError = DataError.Remote.SERVER

        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }

        vm.onAction(BookListAction.OnSearchQueryChange("ServerError"))
        advanceTimeBy(600)

        assertTrue(vm.bookListState.value.searchResult.isEmpty())
        assertFalse(vm.bookListState.value.isLoading)
    }

    @Test
    fun onTabSelected_updatesSelectedTabIndex() = runTest {
        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }
        vm.onAction(BookListAction.OnTabSelected(1))
        advanceTimeBy(600)
        assertEquals(1, vm.bookListState.value.selectedTabIndex)
    }

    @Test
    fun markAsFavorite_appearsInFavoriteBooks() = runTest {
        val book = Book(id = "fav1", title = "My Favorite Book")
        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }



        fakeRepo.markBookAsFavorite(book)
        testScheduler.advanceUntilIdle()

        assertTrue(vm.bookListState.value.favoriteBooks.any { it.id == "fav1" })
    }

    @Test
    fun deleteFavorite_removesFromFavoriteBooks() = runTest {
        val book = Book(id = "del1", title = "Delete Me")
        fakeRepo.markBookAsFavorite(book)

        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }

        fakeRepo.deleteFromFavorites("del1")
        testScheduler.advanceUntilIdle()

        assertTrue(vm.bookListState.value.favoriteBooks.none { it.id == "del1" })
    }

    @Test
    fun searchQuery_debouncesRapidChanges() = runTest {
        fakeRepo.searchResult = listOf(Book(id = "1", title = "Only this"))

        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }

        vm.onAction(BookListAction.OnSearchQueryChange("Kot"))
        advanceTimeBy(100)
        vm.onAction(BookListAction.OnSearchQueryChange("Kotl"))
        advanceTimeBy(100)
        vm.onAction(BookListAction.OnSearchQueryChange("Kotlin"))
        advanceTimeBy(600)

        assertEquals(1, vm.bookListState.value.searchResult.size)
    }

    @Test
    fun searchQuery_cancelsPreviousJobOnNewQuery() = runTest {
        fakeRepo.searchResult = listOf(Book(id = "1", title = "Kotlin"))

        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.bookListState.collect {}
        }

        vm.onAction(BookListAction.OnSearchQueryChange("Kotlin"))
        advanceTimeBy(100)
        vm.onAction(BookListAction.OnSearchQueryChange("Kotlin Coroutines"))
        advanceTimeBy(600)

        assertEquals("Kotlin Coroutines", vm.bookListState.value.searchQuery)
    }
}
