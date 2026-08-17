package com.plcoding.bookpedia.app

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.plcoding.bookpedia.book.presentation.bookdetails.BookDetailAction
import com.plcoding.bookpedia.book.presentation.bookdetails.BookDetailScreenRoot
import com.plcoding.bookpedia.book.presentation.bookdetails.BookDetailViewModel
import com.plcoding.bookpedia.book.presentation.booklist.BookListScreenRoot
import com.plcoding.bookpedia.book.presentation.booklist.BookListViewModel
import com.plcoding.bookpedia.book.presentation.booklist.SelectedBookViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf


@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        NavHost(
            navController = navController, startDestination = Route.BookGraph
        ) {
            navigation<Route.BookGraph>(startDestination = Route.BookList) {

                composable<Route.BookList>(
//                    typeMap = TODO(),
//                    deepLinks = TODO(),
//                    enterTransition = TODO(),
                    exitTransition = { slideOutHorizontally() },
                    popEnterTransition = { slideInHorizontally() },
//                    popExitTransition = TODO(),
//                    sizeTransform = TODO()
                ) {
                    val viewModel = koinViewModel<BookListViewModel>()
                    val sharedVM = it.sharedKoinViewModel<SelectedBookViewModel>(navController)

                    LaunchedEffect(true) {
                        sharedVM.onSelectedBook(null)
                    }

                    BookListScreenRoot(
                        viewModel = viewModel,
                        onBookClick = { book ->
                            sharedVM.onSelectedBook(book)
                            navController.navigate(
                                Route.BookDetailsScreen(book.id)
                            )
                        }
                    )
                }
                composable<Route.BookDetailsScreen>(
//                    typeMap = TODO(),
//                    deepLinks = TODO(),
                    enterTransition = {
                        slideInHorizontally { initialOffSet ->
                            initialOffSet

                        }
                    },
                    exitTransition = {
                        slideOutHorizontally { initialOffSet ->
                            initialOffSet

                        }
                    },
//                    popEnterTransition = TODO(),
//                    popExitTransition = TODO(),
//                    sizeTransform = TODO()
                ) {
                    val sharedVM = it.sharedKoinViewModel<SelectedBookViewModel>(navController)
                    val bookId = it.toRoute<Route.BookDetailsScreen>().id
                    val viewModel = koinViewModel<BookDetailViewModel> { parametersOf(bookId) }
                    val selectedBook by sharedVM.selectedBook.collectAsStateWithLifecycle()

                    LaunchedEffect(selectedBook) {
                        selectedBook?.let { nonNullBook ->
                            viewModel.onAction(BookDetailAction.OnSelectedBookChange(nonNullBook))

                        }
                    }

                    BookDetailScreenRoot(
                        viewmodel = viewModel,
                        onBackClick = { navController.navigateUp() }
                    )

                }
            }


        }
    }

}

@Composable
private inline fun <reified T : ViewModel> NavBackStackEntry.sharedKoinViewModel(navController: NavController): T {
    val navGraphRoute = destination.parent?.route ?: return koinViewModel<T>()
    val parentEntry = remember(this) {
        navController.getBackStackEntry(navGraphRoute)
    }
    return koinViewModel(viewModelStoreOwner = parentEntry)

}

