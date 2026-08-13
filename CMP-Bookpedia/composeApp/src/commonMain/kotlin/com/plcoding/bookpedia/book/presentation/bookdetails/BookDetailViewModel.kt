package com.plcoding.bookpedia.book.presentation.bookdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.plcoding.bookpedia.app.Route
import com.plcoding.bookpedia.core.domain.BookRepository
import com.plcoding.bookpedia.core.domain.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookDetailViewModel(
    private val bookRepo: BookRepository,
    private val savedSateHandle: SavedStateHandle
) : ViewModel() {
    private val bookId = savedSateHandle.toRoute<Route.BookDetailsScreen>().id

    private val _bookDetailViewModelState = MutableStateFlow(BookDetailState())
    val bookDetailViewModelState = _bookDetailViewModelState.asStateFlow().onStart {
        getBookDesc()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        initialValue = _bookDetailViewModelState.value
    )

    fun onAction(action: BookDetailAction) {

        when (action) {
//            BookDetailAction.OnBackClick -> TODO()
//            BookDetailAction.OnFavClick -> TODO()
            is BookDetailAction.OnSelectedBookChange -> {
                _bookDetailViewModelState.update { currentState ->
                    currentState.copy(book = action.book)
                }
            }

            else -> Unit
        }

    }

    private fun getBookDesc() {

        viewModelScope.launch {
            bookRepo.getBookDescription(bookId).onSuccess { fetchedDesc ->

                _bookDetailViewModelState.update { currentState ->
                    currentState.copy(
                        book = currentState.book?.copy(description = fetchedDesc),
                        isLoading = false
                    )
                }
            }
        }
    }
}