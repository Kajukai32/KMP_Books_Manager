package com.plcoding.bookpedia.book.data.network

import com.plcoding.bookpedia.core.data.HttpClientFactory
import com.plcoding.bookpedia.core.domain.DataError
import com.plcoding.bookpedia.core.domain.Result
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KtorRemoteBookDataSourceTest {

    private var capturedRequest: HttpRequestData? = null

    private fun dataSource(
        status: HttpStatusCode = HttpStatusCode.OK,
        json: String = "{}",
        throwError: Exception? = null
    ) = KtorRemoteBookDataSource(
        HttpClientFactory.create(MockEngine { request ->
            capturedRequest = request
            if (throwError != null) throw throwError
            respond(
                content = json,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        })
    )

    // --- searchBooks ---

    @Test
    fun searchBooks_success_parsesDocs() = runTest {
        val result = dataSource(
            json = """
                {"docs": [{
                    "key": "/works/OL123W", "title": "Test Book",
                    "language": ["eng"], "cover_i": 123,
                    "author_name": ["Author A"], "first_publish_year": 2020,
                    "ratings_average": 4.5, "ratings_count": 100,
                    "number_of_pages_median": 300, "edition_count": 2
                }]}
            """.trimIndent()
        ).searchBooks(query = "kotlin", resultLimit = 5)

        assertTrue(result is Result.Success)
        val book = result.data.results.first()
        assertEquals("/works/OL123W", book.id)
        assertEquals("Test Book", book.title)
        assertEquals(4.5, book.averageRating)
        assertEquals("/search.json", capturedRequest?.url?.encodedPath)
        assertEquals("kotlin", capturedRequest?.url?.parameters?.get("q"))
        assertEquals("5", capturedRequest?.url?.parameters?.get("limit"))
    }

    @Test
    fun searchBooks_nullLimit_omitsLimitParam() = runTest {
        dataSource(json = """{"docs": []}""").searchBooks(query = "kotlin", resultLimit = null)
        assertNull(capturedRequest?.url?.parameters?.get("limit"))
    }

    @Test
    fun searchBooks_serverError_returnsServerError() = runTest {
        val result = dataSource(status = HttpStatusCode.InternalServerError)
            .searchBooks(query = "kotlin")
        assertEquals(DataError.Remote.SERVER, (result as Result.Error).error)
    }

    @Test
    fun searchBooks_rateLimited_returnsTooManyRequests() = runTest {
        val result = dataSource(status = HttpStatusCode.TooManyRequests)
            .searchBooks(query = "kotlin")
        assertEquals(DataError.Remote.TOO_MANY_REQUESTS, (result as Result.Error).error)
    }

    @Test
    fun searchBooks_timeout_returnsRequestTimeout() = runTest {
        val result = dataSource(throwError = SocketTimeoutException("timed out"))
            .searchBooks(query = "kotlin")
        assertEquals(DataError.Remote.REQUEST_TIMEOUT, (result as Result.Error).error)
    }

    @Test
    fun searchBooks_dnsFailure_returnsNoInternet() = runTest {
        val result = dataSource(throwError = UnresolvedAddressException())
            .searchBooks(query = "kotlin")
        assertEquals(DataError.Remote.NO_INTERNET_CONNECTION, (result as Result.Error).error)
    }

    @Test
    fun searchBooks_malformedJson_returnsSerializationError() = runTest {
        val result = dataSource(json = "{ not valid json !!")
            .searchBooks(query = "kotlin")
        assertEquals(DataError.Remote.SERIALIZATION_ERROR, (result as Result.Error).error)
    }

    @Test
    fun searchBooks_missingTitle_returnsSerializationError() = runTest {
        val result = dataSource(json = """{"docs": [{"key": "/works/OL1"}]}""")
            .searchBooks(query = "kotlin")
        assertEquals(DataError.Remote.SERIALIZATION_ERROR, (result as Result.Error).error)
    }

    // --- getBookDetails ---

    @Test
    fun getBookDetails_stringDescription_parses() = runTest {
        val result = dataSource(json = """{"description": "A great book"}""")
            .getBookDetails("OL123W")
        assertEquals("A great book", (result as Result.Success).data.description)
        assertEquals("/works/OL123W.json", capturedRequest?.url?.encodedPath)
    }

    @Test
    fun getBookDetails_objectDescription_parsesValue() = runTest {
        val result = dataSource(
            json = """{"description": {"type": "/type/text", "value": "Rich text"}}"""
        ).getBookDetails("OL123W")
        assertEquals("Rich text", (result as Result.Success).data.description)
    }

    @Test
    fun getBookDetails_missingDescription_returnsNull() = runTest {
        val result = dataSource(json = "{}").getBookDetails("OL123W")
        assertNull((result as Result.Success).data.description)
    }
}
