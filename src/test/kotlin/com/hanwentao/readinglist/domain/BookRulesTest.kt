package com.hanwentao.readinglist.domain

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BookRulesTest {
    private val validBook = Book(
        id = "book-1",
        title = "  Clean   Code ",
        author = " Robert C. Martin ",
        status = ReadingStatus.READING,
        priority = Priority.HIGH,
        totalPages = 400,
        currentPage = 25,
        tags = listOf("Software", "software", "Craft"),
        createdAt = "2026-01-02T03:04:05Z",
    )

    @Test
    fun `validation normalizes text and deduplicates tags`() {
        val result = BookRules.validate(validBook)

        assertEquals("Clean Code", result.title)
        assertEquals("Robert C. Martin", result.author)
        assertEquals(listOf("software", "craft"), result.tags)
    }

    @Test
    fun `finished books must be at the final page`() {
        val invalid = validBook.copy(status = ReadingStatus.FINISHED)

        val error = assertThrows<ValidationException> { BookRules.validate(invalid) }

        assertTrue(error.message!!.contains("final page"))
    }

    @Test
    fun `ratings are restricted to finished books`() {
        val invalid = validBook.copy(rating = 5)

        val error = assertThrows<ValidationException> { BookRules.validate(invalid) }

        assertTrue(error.message!!.contains("finished"))
    }

    @Test
    fun `invalid page values are rejected`() {
        assertThrows<ValidationException> {
            BookRules.validate(validBook.copy(totalPages = 10, currentPage = 11))
        }
    }

    @Test
    fun `invalid metadata is rejected`() {
        assertThrows<ValidationException> { BookRules.validate(validBook.copy(id = " ")) }
        assertThrows<ValidationException> { BookRules.validate(validBook.copy(totalPages = 0)) }
        assertThrows<ValidationException> {
            BookRules.validate(
                validBook.copy(rating = 6, status = ReadingStatus.FINISHED, currentPage = 400),
            )
        }
        assertThrows<ValidationException> { BookRules.validate(validBook.copy(createdAt = "not-a-date")) }
    }

    @Test
    fun `invalid tags are rejected`() {
        assertThrows<ValidationException> { BookRules.validate(validBook.copy(tags = listOf(" "))) }
        assertThrows<ValidationException> { BookRules.validate(validBook.copy(tags = listOf("a".repeat(31)))) }
        assertThrows<ValidationException> { BookRules.validate(validBook.copy(tags = listOf("bad/tag"))) }
    }
}
