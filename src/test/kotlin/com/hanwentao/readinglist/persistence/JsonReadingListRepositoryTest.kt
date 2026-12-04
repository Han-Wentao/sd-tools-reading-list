package com.hanwentao.readinglist.persistence

import com.hanwentao.readinglist.domain.Book
import com.hanwentao.readinglist.domain.PersistenceException
import com.hanwentao.readinglist.domain.Priority
import com.hanwentao.readinglist.domain.ReadingStatus
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JsonReadingListRepositoryTest {
    @TempDir
    lateinit var temporaryDirectory: Path

    private val book = Book(
        id = "book-1",
        title = "Clean Code",
        author = "Robert C. Martin",
        status = ReadingStatus.READING,
        priority = Priority.HIGH,
        totalPages = 464,
        currentPage = 32,
        tags = listOf("software"),
        createdAt = "2026-01-02T03:04:05Z",
    )

    @Test
    fun `missing file loads as an empty library`() {
        val repository = JsonReadingListRepository(temporaryDirectory.resolve("missing.json"))

        assertTrue(repository.load().isEmpty())
    }

    @Test
    fun `saved books round trip through JSON`() {
        val file = temporaryDirectory.resolve("nested/library.json")
        val repository = JsonReadingListRepository(file)

        repository.save(listOf(book))

        assertTrue(Files.exists(file))
        assertEquals(listOf(book), repository.load())
    }

    @Test
    fun `malformed JSON is reported as a persistence error`() {
        val file = temporaryDirectory.resolve("broken.json")
        Files.writeString(file, "{not-json")
        val repository = JsonReadingListRepository(file)

        assertThrows<PersistenceException> { repository.load() }
    }
}
