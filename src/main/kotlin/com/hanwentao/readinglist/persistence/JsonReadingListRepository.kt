package com.hanwentao.readinglist.persistence

import com.hanwentao.readinglist.domain.Book
import com.hanwentao.readinglist.domain.PersistenceException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

interface ReadingListRepository {
    fun load(): List<Book>
    fun save(books: List<Book>)
}

@Serializable
private data class LibrarySnapshot(
    val schemaVersion: Int = 1,
    val books: List<Book>,
)

class JsonReadingListRepository(
    private val file: Path,
) : ReadingListRepository {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = false
    }

    override fun load(): List<Book> {
        if (!Files.exists(file)) {
            return emptyList()
        }
        return try {
            val snapshot = json.decodeFromString<LibrarySnapshot>(Files.readString(file, StandardCharsets.UTF_8))
            if (snapshot.schemaVersion != 1) {
                throw PersistenceException("Unsupported library schema version: ${snapshot.schemaVersion}")
            }
            snapshot.books
        } catch (exception: PersistenceException) {
            throw exception
        } catch (exception: Exception) {
            throw PersistenceException("Could not read library data from $file", exception)
        }
    }

    override fun save(books: List<Book>) {
        try {
            val parent = file.toAbsolutePath().parent
            Files.createDirectories(parent)
            val temporaryFile = Files.createTempFile(parent, "reading-list-", ".json")
            Files.writeString(
                temporaryFile,
                json.encodeToString(LibrarySnapshot(books = books)),
                StandardCharsets.UTF_8,
            )
            try {
                Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING,
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING)
            }
        } catch (exception: PersistenceException) {
            throw exception
        } catch (exception: IOException) {
            throw PersistenceException("Could not save library data to $file", exception)
        }
    }
}
