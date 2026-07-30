package com.plcoding.bookpedia.book.presentation.booklist

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ata class BookListState(
//    val searchQuery: String = "Kotlin",
//    val searchResult: List<Book> = emptyList(),
//    val favoriteBooks: List<Book> = emptyList(),
//    val selectedTAabIndex: Int = 0,
//    val isLoading: Boolean = false,
//    val errorMessage: UiText? = null,
// )

class BookListViewModel : ViewModel() {
    private val _bookListState = MutableStateFlow(
        BookListState()
    )
    val bookListState: StateFlow<BookListState> = _bookListState.asStateFlow()

    fun onAction(action: BookListAction) {
        when (action) {
            is BookListAction.OnBookClick -> {}

            is BookListAction.OnSearchQueryChange -> {
                _bookListState.update { currentState ->
                    currentState.copy(searchQuery = action.query)
                }
            }

            is BookListAction.OnTabSelected -> {
                _bookListState.update { currentState ->
                    currentState.copy(selectedTabIndex = action.index)
                }
            }
        }
    }
}
