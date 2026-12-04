package com.hanwentao.readinglist.domain

import com.hanwentao.readinglist.persistence.ReadingListRepository
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReadingListServiceTest {
    private val clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC)
    private val repository = InMemoryReadingListRepository()
    private val ids = ArrayDeque(listOf("first", "second", "third"))
    private val service = ReadingListService(repository, clock) { ids.removeFirst() }

    @Test
    fun `add persists a validated book`() {
        val book = service.add(
            title = "Clean Code",
            author = "Robert C. Martin",
            totalPages = 464,
            priority = Priority.HIGH,
            tags = listOf("Software"),
        )

        assertEquals("first", book.id)
        assertEquals(1, repository.load().size)
        assertEquals(listOf("software"), book.tags)
    }

    @Test
    fun `duplicate title and author are rejected`() {
        service.add("Clean Code", "Robert C. Martin", totalPages = 464)

        val error = org.junit.jupiter.api.assertThrows<ValidationException> {
            service.add(" clean code ", "Robert C. Martin", totalPages = 464)
        }

        assertTrue(error.message!!.contains("already"))
    }

    @Test
    fun `next uses priority queue then oldest creation time`() {
        val low = service.add("Low", "A", totalPages = 100, priority = Priority.LOW)
        val highOld = service.add("High first", "B", totalPages = 100, priority = Priority.HIGH)
        service.add("High second", "C", totalPages = 100, priority = Priority.HIGH)

        val next = service.next()

        assertNotNull(next)
        assertEquals("High first", next.title)
        assertEquals(Priority.HIGH, next.priority)
        assertTrue(next.createdAt <= highOld.createdAt)
        assertEquals(Priority.LOW, low.priority)
    }

    @Test
    fun `finishing a book sets progress rating and statistics`() {
        val book = service.add("Finished", "A", totalPages = 300)
        val updated = service.update(
            book.id,
            BookUpdates(status = ReadingStatus.FINISHED, rating = 4),
        )

        assertEquals(300, updated.currentPage)
        assertEquals(4, updated.rating)
        val stats = service.stats()
        assertEquals(1, stats.totalBooks)
        assertEquals(1, stats.byStatus.getValue(ReadingStatus.FINISHED))
        assertEquals(300, stats.finishedPages)
        assertEquals(4.0, stats.averageRating)
    }

    @Test
    fun `remove returns the removed item and get reports missing ids`() {
        val book = service.add("Removed", "A", totalPages = 100)
        val removed = service.remove(book.id)

        assertEquals(book.id, removed.id)
        assertNull(repository.load().firstOrNull())
        org.junit.jupiter.api.assertThrows<BookNotFoundException> { service.get(book.id) }
    }

    private class InMemoryReadingListRepository : ReadingListRepository {
        private var books: List<Book> = emptyList()

        override fun load(): List<Book> = books

        override fun save(books: List<Book>) {
            this.books = books.toList()
        }
    }
}
