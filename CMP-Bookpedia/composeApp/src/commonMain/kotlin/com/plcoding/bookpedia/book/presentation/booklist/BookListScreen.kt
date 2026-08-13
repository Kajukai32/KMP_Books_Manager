package com.plcoding.bookpedia.book.presentation.booklist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cmp_bookpedia.composeapp.generated.resources.Res
import cmp_bookpedia.composeapp.generated.resources.book_list_tab_label_favorites
import cmp_bookpedia.composeapp.generated.resources.book_list_tab_label_search_result
import cmp_bookpedia.composeapp.generated.resources.favorite_books_list_empty
import cmp_bookpedia.composeapp.generated.resources.search_result_empty
import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.book.presentation.booklist.components.BookList
import com.plcoding.bookpedia.book.presentation.booklist.components.MyBookSearchBar
import com.plcoding.bookpedia.core.presentation.DarkBlue
import com.plcoding.bookpedia.core.presentation.DesertWhite
import com.plcoding.bookpedia.core.presentation.SandYellow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun BookListScreenRoot(
    viewModel: BookListViewModel = koinViewModel(),
    onBookClick: (Book) -> Unit,
    modifier: Modifier = Modifier
) {

    val state = viewModel.bookListState.collectAsStateWithLifecycle()

    BookListScreen(
        state = state.value,
        onAction = { action ->
            when (action) {
                is BookListAction.OnBookClick -> onBookClick(action.book)
                else -> Unit
            }
            viewModel.onAction(action)

        }
    )
}

@Composable
fun BookListScreen(
    state: BookListState,
    onAction: (BookListAction) -> Unit,
) {

    val keyBoardController = LocalSoftwareKeyboardController.current
    val pageState = rememberPagerState { 2 }
    val searchResultLazyListState = rememberLazyListState()
    val favBooksLazyListState = rememberLazyListState()

    LaunchedEffect(state.searchResult) {
        searchResultLazyListState.animateScrollToItem(index = 0)
    }
    LaunchedEffect(state.selectedTabIndex) {
        pageState.animateScrollToPage(state.selectedTabIndex)
    }
    LaunchedEffect(pageState.currentPage) {

        onAction(BookListAction.OnTabSelected(pageState.currentPage))
    }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBlue).statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MyBookSearchBar(
            searchQuery = state.searchQuery,

            onSearchQueryChange = { newValue ->
                onAction(BookListAction.OnSearchQueryChange(newValue))
            },
            onImeSearch = {
                keyBoardController?.let { kbc -> kbc.hide() }
            },
            modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth().padding(16.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            color = DesertWhite,
            shape = RoundedCornerShape(
                topStart = 32.dp,
                topEnd = 32.dp,
            )
        ) {

            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TabRow(
                    selectedTabIndex = state.selectedTabIndex,
                    modifier = Modifier.padding(vertical = 12.dp).widthIn(max = 700.dp)
                        .fillMaxWidth(), indicator = { tabPosition ->
//                        TabRowDefaults.PrimaryIndicator( <- this one just cover the tab content instead of the entire tab
                        TabRowDefaults.SecondaryIndicator(
                            color = SandYellow,
                            modifier = Modifier.tabIndicatorOffset(tabPosition[state.selectedTabIndex])
                        )

                    }
                ) {
                    Tab(
                        selected = state.selectedTabIndex == 0,
                        onClick = {
                            onAction(BookListAction.OnTabSelected(0))
                        }, selectedContentColor = SandYellow,
                        unselectedContentColor = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = stringResource(Res.string.book_list_tab_label_search_result),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    Tab(
                        selected = state.selectedTabIndex == 1,
                        onClick = {
                            onAction(BookListAction.OnTabSelected(1))
                        }, selectedContentColor = SandYellow,
                        unselectedContentColor = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = stringResource(Res.string.book_list_tab_label_favorites),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalPager(
                    state = pageState,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) { pageIndex ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        when (pageIndex) {
                            0 -> {
                                if (state.isLoading) {
                                    CircularProgressIndicator()
                                } else {
                                    when {
                                        state.errorMessage != null -> {
                                            Text(
                                                text = state.errorMessage.asString(),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }


                                        state.searchResult.isEmpty() -> {
                                            Text(
                                                text = stringResource(Res.string.search_result_empty),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.headlineSmall,
                                            )
                                        }

                                        else -> {
                                            BookList(
                                                modifier = Modifier.fillMaxSize(),
                                                scrollState = searchResultLazyListState,
                                                books = state.searchResult,
                                                onBookClick = { book ->
                                                    onAction(BookListAction.OnBookClick(book))
                                                })
                                        }


                                    }


                                }

                            }

                            1 -> {
                                if (state.isLoading) {
                                    CircularProgressIndicator()
                                } else {
                                    if (state.favoriteBooks.isEmpty()) {
                                        Text(
                                            text = stringResource(Res.string.favorite_books_list_empty),
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.headlineSmall,
                                        )
                                    } else {
                                        BookList(
                                            books = state.favoriteBooks,
                                            onBookClick = { book ->
                                                onAction(
                                                    BookListAction.OnBookClick(
                                                        book
                                                    )
                                                )
                                            }, modifier = Modifier.fillMaxSize(),
                                            scrollState = favBooksLazyListState
                                        )
                                    }
                                }
                            }
                        }
                    }

                }

            }

        }
    }
}



































