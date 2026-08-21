package com.plcoding.bookpedia.di.koin

import com.plcoding.bookpedia.book.data.database.FavoriteBookDataBase
import com.plcoding.bookpedia.book.data.database.dao.FavoriteBooksDAO
import com.plcoding.bookpedia.book.data.network.KtorRemoteBookDataSource
import com.plcoding.bookpedia.book.data.network.RemoteBookDataSource
import com.plcoding.bookpedia.book.data.repository.DefaultBookRepository
import com.plcoding.bookpedia.book.presentation.bookdetails.BookDetailViewModel
import com.plcoding.bookpedia.book.presentation.booklist.BookListViewModel
import com.plcoding.bookpedia.book.presentation.booklist.SelectedBookViewModel
import com.plcoding.bookpedia.core.domain.BookRepository
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class KoinModulesTest {

    private lateinit var koin: org.koin.core.Koin
    @BeforeTest
    fun setup() {
        koin = startKoin {
            modules(platformModule, sharedModule)
        }.koin
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun httpClient_resolves() {
        assertNotNull(koin.get<HttpClient>())
    }

    @Test
    fun remoteDataSource_bindsKtorImplementation() {
        val dataSource = koin.get<RemoteBookDataSource>()
        assertTrue(dataSource is KtorRemoteBookDataSource)
    }

    @Test
    fun repository_bindsDefaultImplementation() {
        val repository = koin.get<BookRepository>()
        assertTrue(repository is DefaultBookRepository)
    }

    @Test
    fun database_and_dao_resolve() {
        val db = koin.get<FavoriteBookDataBase>()
        assertSame(db.favoritesBookDao, koin.get<FavoriteBooksDAO>())
        db.close()
    }

    @Test
    fun viewModels_resolve() {
        assertNotNull(koin.get<BookListViewModel>())
        assertNotNull(koin.get<SelectedBookViewModel>())
        assertNotNull(koin.get<BookDetailViewModel> { parametersOf("OL123W") })
    }
}
