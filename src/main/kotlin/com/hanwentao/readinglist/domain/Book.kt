package com.hanwentao.readinglist.domain

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.Locale

@Serializable
enum class ReadingStatus {
    TO_READ,
    READING,
    FINISHED,
}

@Serializable
enum class Priority {
    LOW,
    NORMAL,
    HIGH,
}

@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val status: ReadingStatus,
    val priority: Priority,
    val totalPages: Int,
    val currentPage: Int,
    val rating: Int? = null,
    val tags: List<String> = emptyList(),
    val createdAt: String,
)

data class BookUpdates(
    val title: String? = null,
    val author: String? = null,
    val status: ReadingStatus? = null,
    val priority: Priority? = null,
    val totalPages: Int? = null,
    val currentPage: Int? = null,
    val rating: Int? = null,
    val tags: List<String>? = null,
)

object BookRules {
    private const val MAX_TITLE_LENGTH = 200
    private const val MAX_AUTHOR_LENGTH = 120
    private const val MAX_PAGES = 100_000
    private const val MAX_TAGS = 20
    private const val MAX_TAG_LENGTH = 30

    fun validate(book: Book): Book {
        val normalizedTitle = requireText(book.title, "title", MAX_TITLE_LENGTH)
        val normalizedAuthor = requireText(book.author, "author", MAX_AUTHOR_LENGTH)
        ensure(book.id.isNotBlank()) { "Book id must not be blank" }
        ensure(book.totalPages in 1..MAX_PAGES) { "totalPages must be between 1 and $MAX_PAGES" }
        ensure(book.currentPage in 0..book.totalPages) { "currentPage must be between 0 and totalPages" }
        ensure(book.status != ReadingStatus.FINISHED || book.currentPage == book.totalPages) {
            "A finished book must be marked at its final page"
        }
        ensure(book.rating == null || book.rating in 1..5) { "rating must be between 1 and 5" }
        ensure(book.rating == null || book.status == ReadingStatus.FINISHED) {
            "Only finished books can have a rating"
        }
        validateCreatedAt(book.createdAt)

        val normalizedTags = book.tags
            .map(::normalizeTag)
            .distinct()
            .take(MAX_TAGS)

        return book.copy(
            title = normalizedTitle,
            author = normalizedAuthor,
            tags = normalizedTags,
        )
    }

    private fun requireText(value: String, field: String, maxLength: Int): String {
        val normalized = value.trim().replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) {
            throw ValidationException("$field must not be blank")
        }
        if (normalized.length > maxLength) {
            throw ValidationException("$field must not exceed $maxLength characters")
        }
        return normalized
    }

    private fun normalizeTag(value: String): String {
        val normalized = value.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), "-")
        ensure(normalized.isNotEmpty()) { "tags must not contain blank values" }
        ensure(normalized.length <= MAX_TAG_LENGTH) { "each tag must not exceed $MAX_TAG_LENGTH characters" }
        ensure(normalized.matches(Regex("[a-z0-9][a-z0-9-]*"))) {
            "tags may contain only letters, numbers and hyphens"
        }
        return normalized
    }

    private fun validateCreatedAt(value: String) {
        try {
            Instant.parse(value)
        } catch (_: DateTimeParseException) {
            throw ValidationException("createdAt must be an ISO-8601 instant")
        }
    }

    private inline fun ensure(condition: Boolean, message: () -> String) {
        if (!condition) {
            throw ValidationException(message())
        }
    }
}
