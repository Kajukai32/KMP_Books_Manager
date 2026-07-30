package com.plcoding.bookpedia

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.plcoding.bookpedia.book.domain.model.Book
import com.plcoding.bookpedia.book.presentation.booklist.BookListScreen
import com.plcoding.bookpedia.book.presentation.booklist.BookListState
import com.plcoding.bookpedia.book.presentation.booklist.BookListViewModel
import com.plcoding.bookpedia.book.presentation.booklist.books
import com.plcoding.bookpedia.book.presentation.booklist.components.MyBookItem
import com.plcoding.bookpedia.book.presentation.booklist.components.MyBookSearchBar


//@Preview
//@Composable
//fun BookSearchBarPreview(modifier: Modifier = Modifier) {
//
//    MaterialTheme {
//
//        MyBookSearchBar(
//            modifier = modifier.fillMaxWidth(),
//            onSearchQueryChange = {},
//            onImeSearch = {},
//            searchQuery = ""
//        )
//    }
//}

//@Preview
//@Composable
//fun BookItemPreview(modifier: Modifier = Modifier) {
//
//    val bookPreview = Book(
//        id = 1,
//        title = "Todo oscuro sin estrellas",
//        authors = listOf("Kafka"),
//        description = null,
//        imageUrl = "imageUrl",
//        languages = listOf(),
//        firstPublishDate = "",
//        averageRating = 3.1,
//        ratingCount = 15,
//        numberOfPages = 2,
//        numberEditions = 19
//    )
//    MaterialTheme {
//
//        MyBookItem(
//            book = bookPreview,
//            onClick = {}
//        )
//    }
//}



@Preview
@Composable
fun BookListScreenPreview(modifier: Modifier = Modifier) {

    BookListScreen(
        state = BookListState(
            searchResult = books
        ), onAction = {}
    )
}




























