package com.plcoding.bookpedia.book.data.mappers

import com.plcoding.bookpedia.book.data.dto.SearchedBookDto
import com.plcoding.bookpedia.book.domain.model.Book
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BookMappersTest {

    private fun dto(
        id: String = "/works/OL123W",
        title: String = "Test Book",
        coverKey: String? = null,
        coverAlternativeKey: Int? = null,
        authorNames: List<String>? = listOf("Author A"),
        languages: List<String>? = listOf("eng"),
        firstPublishYear: Int? = 2020,
        numberEditions: Int? = 2
    ) = SearchedBookDto(
        id = id,
        title = title,
        coverKey = coverKey,
        coverAlternativeKey = coverAlternativeKey,
        authorNames = authorNames,
        languages = languages,
        firstPublishYear = firstPublishYear,
        numberEditions = numberEditions
    )

    // --- SearchedBookDto.toDomain ---

    @Test
    fun toDomain_stripsWorkPrefixFromId() {
        val book = dto(id = "/works/OL123W").toDomain()
        assertEquals("OL123W", book.id)
    }

    @Test
    fun toDomain_usesCoverEditionUrl_whenCoverKeyPresent() {
        val book = dto(coverKey = "OL837M", coverAlternativeKey = 123).toDomain()
        assertEquals("https://covers.openlibrary.org/b/olid/OL837M-L.jpg", book.imageUrl)
    }

    @Test
    fun toDomain_fallsBackToCoverIdUrl_whenNoCoverKey() {
        val book = dto(coverKey = null, coverAlternativeKey = 123).toDomain()
        assertEquals("https://covers.openlibrary.org/b/id/123-L.jpg", book.imageUrl)
    }

    @Test
    fun toDomain_emptyImageUrl_whenNoCovers() {
        val book = dto(coverKey = null, coverAlternativeKey = null).toDomain()
        assertEquals("", book.imageUrl)
    }

    @Test
    fun toDomain_nullLists_defaultToEmpty() {
        val book = dto(authorNames = null, languages = null).toDomain()
        assertEquals(emptyList(), book.authors)
        assertEquals(emptyList(), book.languages)
    }

    @Test
    fun toDomain_nullEditions_defaultsToOne() {
        val book = dto(numberEditions = null).toDomain()
        assertEquals(1, book.numberEditions)
    }

    @Test
    fun toDomain_nullFirstPublishYear_returnsNull() {
        val book = dto(firstPublishYear = null).toDomain()
        assertNull(book.firstPublishYear)
    }

    @Test
    fun toDomain_mapsRatingFields() {
        val book = dto().toDomain()
        assertEquals("2020", book.firstPublishYear)
        assertEquals(listOf("Author A"), book.authors)
    }

    // --- Book <-> BookEntity round trip ---

    private val fullBook = Book(
        id = "OL123W",
        title = "Test Book",
        authors = listOf("Author A", "Author B"),
        description = "A test description",
        imageUrl = "https://example.com/cover.jpg",
        languages = listOf("eng", "spa"),
        firstPublishYear = "2020",
        averageRating = 4.5,
        ratingCount = 100,
        numberOfPages = 300,
        numberEditions = 2
    )

    @Test
    fun entityRoundTrip_preservesAllFields() {
        val restored = fullBook.toEntity().toDomain()
        assertEquals(fullBook, restored)
    }
}
