package com.plcoding.bookpedia.book.presentation.bookdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plcoding.bookpedia.core.domain.BookRepository
import com.plcoding.bookpedia.core.domain.onError
import com.plcoding.bookpedia.core.domain.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookDetailViewModel(
    private val bookRepo: BookRepository,
    private val bookId: String
) : ViewModel() {

    private val _bookDetailViewModelState = MutableStateFlow(BookDetailState())
    val bookDetailViewModelState = _bookDetailViewModelState.asStateFlow().onStart {
        getBookDesc()
        bookfavoriteObserver()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        initialValue = _bookDetailViewModelState.value
    )

    fun onAction(action: BookDetailAction) {

        when (action) {
//            BookDetailAction.OnBackClick -> TODO()
            is BookDetailAction.OnFavClick -> {
                _bookDetailViewModelState.value.book?.let { book ->
                    viewModelScope.launch {
                        if (_bookDetailViewModelState.value.isFavorite) {
                            bookRepo.deleteFromFavorites(bookId)
                        } else {
                            bookRepo.markBookAsFavorite(book)
                        }
                    }
                }
            }

            is BookDetailAction.OnSelectedBookChange -> {
                _bookDetailViewModelState.update { currentState ->
                    currentState.copy(book = action.book)
                }
            }

            else -> Unit
        }

    }

    private fun bookfavoriteObserver() {
        bookRepo.isBookFavorite(bookId).onEach { isFavorite ->
            _bookDetailViewModelState.update { currentState ->
                currentState.copy(isFavorite = isFavorite)
            }
        }.launchIn(viewModelScope)
    }

    private fun getBookDesc() {

        viewModelScope.launch {
            bookRepo.getBookDescription(bookId)
                .onSuccess { fetchedDesc ->
                    _bookDetailViewModelState.update { currentState ->
                        currentState.copy(
                            book = currentState.book?.copy(description = fetchedDesc),
                            isLoading = false
                        )
                    }
                }
                .onError {
                    _bookDetailViewModelState.update { currentState ->
                        currentState.copy(isLoading = false)
                    }
                }
        }
    }
}