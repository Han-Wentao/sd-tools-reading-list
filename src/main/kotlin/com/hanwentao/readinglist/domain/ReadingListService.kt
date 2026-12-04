package com.hanwentao.readinglist.domain

import com.hanwentao.readinglist.persistence.ReadingListRepository
import java.time.Clock
import java.time.Instant
import java.util.PriorityQueue
import java.util.TreeMap
import java.util.UUID

data class ReadingStats(
    val totalBooks: Int,
    val byStatus: Map<ReadingStatus, Int>,
    val pagesRead: Int,
    val finishedPages: Int,
    val averageRating: Double?,
)

class ReadingListService(
    private val repository: ReadingListRepository,
    private val clock: Clock = Clock.systemUTC(),
    private val idProvider: () -> String = { UUID.randomUUID().toString() },
) {
    fun add(
        title: String,
        author: String,
        priority: Priority = Priority.NORMAL,
        totalPages: Int,
        tags: List<String> = emptyList(),
    ): Book {
        val books = repository.load()
        val candidate = BookRules.validate(
            Book(
                id = idProvider(),
                title = title,
                author = author,
                status = ReadingStatus.TO_READ,
                priority = priority,
                totalPages = totalPages,
                currentPage = 0,
                tags = tags,
                createdAt = Instant.now(clock).toString(),
            ),
        )
        val duplicate = books.any {
            it.title.equals(candidate.title, ignoreCase = true) &&
                it.author.equals(candidate.author, ignoreCase = true)
        }
        if (duplicate) {
            throw ValidationException("A book with that title and author is already in the list")
        }
        repository.save(books + candidate)
        return candidate
    }

    fun list(status: ReadingStatus? = null): List<Book> {
        return repository.load()
            .asSequence()
            .filter { status == null || it.status == status }
            .sortedWith(compareByDescending<Book> { it.priority }.thenBy { it.title })
            .toList()
    }

    fun get(id: String): Book = repository.load().firstOrNull { it.id == id }
        ?: throw BookNotFoundException(id)

    fun update(id: String, updates: BookUpdates): Book {
        val books = repository.load().toMutableList()
        val index = books.indexOfFirst { it.id == id }
        if (index < 0) {
            throw BookNotFoundException(id)
        }
        val current = books[index]
        val nextStatus = updates.status ?: current.status
        val nextTotalPages = updates.totalPages ?: current.totalPages
        val nextCurrentPage = when {
            nextStatus == ReadingStatus.FINISHED -> nextTotalPages
            updates.currentPage != null -> updates.currentPage
            else -> current.currentPage
        }
        val nextRating = if (nextStatus == ReadingStatus.FINISHED) {
            updates.rating ?: current.rating
        } else {
            null
        }
        val updated = BookRules.validate(
            current.copy(
                title = updates.title ?: current.title,
                author = updates.author ?: current.author,
                status = nextStatus,
                priority = updates.priority ?: current.priority,
                totalPages = nextTotalPages,
                currentPage = nextCurrentPage,
                rating = nextRating,
                tags = updates.tags ?: current.tags,
            ),
        )
        books[index] = updated
        repository.save(books)
        return updated
    }

    fun remove(id: String): Book {
        val books = repository.load().toMutableList()
        val index = books.indexOfFirst { it.id == id }
        if (index < 0) {
            throw BookNotFoundException(id)
        }
        val removed = books.removeAt(index)
        repository.save(books)
        return removed
    }

    fun next(): Book? {
        val queue = PriorityQueue(
            compareByDescending<Book> { it.priority }
                .thenBy { it.createdAt }
                .thenBy { it.title },
        )
        queue.addAll(repository.load().filter { it.status != ReadingStatus.FINISHED })
        return queue.poll()
    }

    fun stats(): ReadingStats {
        val books = repository.load()
        val counts = TreeMap<ReadingStatus, Int>()
        ReadingStatus.entries.forEach { counts[it] = 0 }
        books.forEach { counts[it.status] = counts.getValue(it.status) + 1 }
        val ratings = books.mapNotNull { it.rating }
        return ReadingStats(
            totalBooks = books.size,
            byStatus = counts,
            pagesRead = books.sumOf { it.currentPage },
            finishedPages = books.filter { it.status == ReadingStatus.FINISHED }.sumOf { it.totalPages },
            averageRating = ratings.takeIf { it.isNotEmpty() }?.average(),
        )
    }
}
