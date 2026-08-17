package com.plcoding.bookpedia.di.koin

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.plcoding.bookpedia.book.data.database.DataBaseFactory
import com.plcoding.bookpedia.book.data.database.FavoriteBookDataBase
import com.plcoding.bookpedia.book.data.network.KtorRemoteBookDataSource
import com.plcoding.bookpedia.book.data.network.RemoteBookDataSource
import com.plcoding.bookpedia.book.data.repository.DefaultBookRepository
import com.plcoding.bookpedia.book.presentation.bookdetails.BookDetailViewModel
import com.plcoding.bookpedia.book.presentation.booklist.BookListViewModel
import com.plcoding.bookpedia.book.presentation.booklist.SelectedBookViewModel
import com.plcoding.bookpedia.core.data.HttpClientFactory
import com.plcoding.bookpedia.core.domain.BookRepository
import kotlinx.coroutines.NonCancellable.get
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformModule: Module

val sharedModule = module {
    single {
        HttpClientFactory.create(engine = get())
    }

    singleOf(constructor = ::KtorRemoteBookDataSource).bind<RemoteBookDataSource>()
    singleOf(constructor = ::DefaultBookRepository).bind<BookRepository>()

    single {
        get<DataBaseFactory>().create().setDriver(BundledSQLiteDriver()).build()
    }

    single {
        get<FavoriteBookDataBase>().favoritesBookDao
    }

    viewModelOf(constructor = ::BookListViewModel)
    viewModelOf(constructor = ::SelectedBookViewModel)
    viewModel { params ->
        BookDetailViewModel(
            bookRepo = get(),
            bookId = params.get()
        )
    }


}