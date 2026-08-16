package com.plcoding.bookpedia.book.presentation.booklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.core.domain.BookRepository
import com.plcoding.bookpedia.core.domain.onError
import com.plcoding.bookpedia.core.domain.onSuccess
import com.plcoding.bookpedia.core.presentation.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookListViewModel(
    private val repo: BookRepository
) : ViewModel() {
    private var cachedBooks = emptyList<Book>()
    private val _bookListState = MutableStateFlow(
        BookListState()
    )
    private var searchJob: Job? = null
    private var favoriteBooksJob: Job? = null
    val bookListState: StateFlow<BookListState> = _bookListState.onStart {

        if (cachedBooks.isEmpty()) {
            observeSearchQuery()
        }
        observeFavoriteBooks()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = _bookListState.value
    )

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


    private fun observeSearchQuery() {

        bookListState.map { it.searchQuery }.distinctUntilChanged()
            .debounce(timeoutMillis = 500L)
            .onEach { query ->
                when {
                    query.isBlank() -> _bookListState.update { state ->
                        state.copy(searchQuery = query, searchResult = cachedBooks)
                    }

                    query.length >= 2 -> {

                        searchJob?.let { job -> job.cancel() }

                        searchJob = searchBooks(query)
                    }
                }
            }.launchIn(viewModelScope)

    }

    private fun observeFavoriteBooks() {
        favoriteBooksJob?.cancel()
        favoriteBooksJob = repo.getAllFavoriteBook().onEach { books ->
            _bookListState.update { currentState ->
                currentState.copy(favoriteBooks = books)
            }
        }.launchIn(viewModelScope)
    }

    private fun searchBooks(query: String) = viewModelScope.launch {
        _bookListState.update { currentState ->
            currentState.copy(isLoading = true)
        }

        repo
            .searchBooks(query)
            .onSuccess { bookListResult ->
                _bookListState.update { currentState ->
                    currentState.copy(
                        searchResult = bookListResult,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
            .onError { errorResult ->
                _bookListState.update { currentState ->
                    currentState.copy(
                        searchResult = listOf(),
                        isLoading = false,
                        errorMessage = errorResult.toUiText()
                    )
                }
            }
    }
}






















