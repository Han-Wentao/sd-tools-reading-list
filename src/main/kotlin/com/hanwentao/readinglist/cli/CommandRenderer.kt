package com.hanwentao.readinglist.cli

import com.hanwentao.readinglist.domain.Book
import com.hanwentao.readinglist.domain.ReadingStats
import java.io.PrintStream

class CommandRenderer(private val out: PrintStream) {
    private companion object {
        const val STATUS_COLUMN_WIDTH = 14
        const val SHORT_ID_LENGTH = 8
    }

    fun added(book: Book) {
        out.println("Added ${shortId(book.id)}: ${book.title} by ${book.author}")
    }

    fun listed(books: List<Book>) {
        if (books.isEmpty()) {
            out.println("No books found.")
            return
        }
        out.println("ID       STATUS    PRIORITY  PROGRESS  TITLE")
        books.forEach { book ->
            out.printf(
                "%-8s %-9s %-9s %3d/%-5d %s%n",
                shortId(book.id),
                book.status,
                book.priority,
                book.currentPage,
                book.totalPages,
                book.title,
            )
        }
    }

    fun shown(book: Book) {
        out.println("ID:          ${book.id}")
        out.println("Title:       ${book.title}")
        out.println("Author:      ${book.author}")
        out.println("Status:      ${book.status}")
        out.println("Priority:    ${book.priority}")
        out.println("Progress:    ${book.currentPage}/${book.totalPages}")
        out.println("Rating:      ${book.rating ?: "-"}")
        out.println("Tags:        ${book.tags.ifEmpty { listOf("-") }.joinToString(", ")}")
        out.println("Created:     ${book.createdAt}")
    }

    fun updated(book: Book) {
        out.println("Updated ${shortId(book.id)}: ${book.title}")
    }

    fun removed(book: Book) {
        out.println("Removed ${shortId(book.id)}: ${book.title}")
    }

    fun next(book: Book?) {
        if (book == null) {
            out.println("No unfinished books.")
            return
        }
        out.println("Next: ${book.title} by ${book.author} (${book.priority}, ${book.status})")
    }

    fun stats(stats: ReadingStats) {
        out.println("Books:         ${stats.totalBooks}")
        stats.byStatus.forEach { (status, count) ->
            out.println("${status.name.padEnd(STATUS_COLUMN_WIDTH)} $count")
        }
        out.println("Pages read:    ${stats.pagesRead}")
        out.println("Finished pages:${stats.finishedPages.toString().padStart(5)}")
        out.println("Average rating:${stats.averageRating?.let { "%.2f".format(it) } ?: "-"}")
    }

    private fun shortId(id: String): String = id.take(SHORT_ID_LENGTH)
}
