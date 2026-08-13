package com.plcoding.bookpedia.book.presentation.bookdetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cmp_bookpedia.composeapp.generated.resources.Res
import cmp_bookpedia.composeapp.generated.resources.desc_not_available
import cmp_bookpedia.composeapp.generated.resources.languages
import cmp_bookpedia.composeapp.generated.resources.pages
import cmp_bookpedia.composeapp.generated.resources.rating
import cmp_bookpedia.composeapp.generated.resources.synopsis
import com.plcoding.bookpedia.book.presentation.bookdetails.components.BlurredImageBackGround
import com.plcoding.bookpedia.book.presentation.bookdetails.components.BookDetailChip
import com.plcoding.bookpedia.book.presentation.bookdetails.components.ChipSize
import com.plcoding.bookpedia.book.presentation.bookdetails.components.TitleContent
import com.plcoding.bookpedia.core.presentation.SandYellow
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round

@Composable
fun BookDetailScreenRoot(
    viewmodel: BookDetailViewModel,
    onBackClick: () -> Unit

) {
    val state by viewmodel.bookDetailViewModelState.collectAsStateWithLifecycle()

    BookDetailScreen(
        state = state,
        onAction = { action ->
            when (action) {
                BookDetailAction.OnBackClick -> onBackClick()
                BookDetailAction.OnFavClick -> Unit
                is BookDetailAction.OnSelectedBookChange -> Unit
            }
            viewmodel.onAction(action)
        })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookDetailScreen(
    state: BookDetailState,
    onAction: (BookDetailAction) -> Unit
) {

    val scrollState = rememberScrollState()
    BlurredImageBackGround(

        imageUrl = state.book?.imageUrl,
        isFavorite = state.isFavorite,
        onFavoriteClick = {
            onAction(BookDetailAction.OnFavClick)
        },
        onBackClick = {
            onAction(BookDetailAction.OnBackClick)
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        if (state.book != null) {
            Column(
                modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 24.dp).verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.book.title,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = state.book.authors.joinToString(),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.book.averageRating?.let { rating ->

                        TitleContent(
                            modifier = Modifier,
                            title = stringResource(Res.string.rating),
                        ) {

                            BookDetailChip(
                                modifier = Modifier,
                                chipContent = {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(text = "${round(rating * 10) / 10.0}")
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = stringResource(Res.string.rating),
                                            tint = SandYellow
                                        )

                                    }
                                },
                                size = ChipSize.SMALL
                            )
                        }
                    }
                    state.book.numberOfPages?.let { numberOfPages ->
                        TitleContent(
                            modifier = Modifier,
                            title = stringResource(Res.string.pages),
                        ) {
                            BookDetailChip(
                                modifier = Modifier,
                                size = ChipSize.REGULAR,
                            ) {
                                Text(text = numberOfPages.toString())
                            }
                        }
                    }

                }

                if (state.book.languages.isNotEmpty()) {
                    TitleContent(
                        modifier = Modifier.padding(vertical = 8.dp),
                        title = stringResource(Res.string.languages),
                    ) {
                        FlowRow(
                            modifier = Modifier.wrapContentSize(Alignment.Center),
                            horizontalArrangement = Arrangement.Center
                        ) {

                            state.book.languages.forEach { lang ->
                                BookDetailChip(
                                    modifier = Modifier.padding(2.dp),
                                    size = ChipSize.SMALL,
                                ) {
                                    Text(
                                        text = lang.uppercase(),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                        }
                    }
                }
                Text(
                    text = stringResource(Res.string.synopsis),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .fillMaxWidth()
                        .padding(
                            top = 24.dp,
                            bottom = 8.dp
                        )
                )
                if (state.isLoading) {
                    CircularProgressIndicator()
//                    Box(
//                        modifier = Modifier.fillMaxWidth().weight(1f),
//                        contentAlignment = Alignment.Center
//                    ) {
//                    }
                } else {
                    Text(
                        text = if (state.book.description.isNullOrBlank()) {
                            stringResource(Res.string.desc_not_available)
                        } else {
                            state.book.description
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Justify,
                        color = if (state.book.description.isNullOrBlank()) {
                            Color.Black.copy(alpha = 0.3f)
                        } else {
                            Color.Black
                        }, modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}