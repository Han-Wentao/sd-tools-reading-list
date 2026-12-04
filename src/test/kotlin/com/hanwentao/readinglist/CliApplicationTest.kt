package com.hanwentao.readinglist

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CliApplicationTest {
    @TempDir
    lateinit var temporaryDirectory: Path

    @Test
    fun `help prints usage and succeeds`() {
        val output = ByteArrayOutputStream()
        val errors = ByteArrayOutputStream()
        val app = CliApplication(PrintStream(output), PrintStream(errors), emptyMap())

        val exitCode = app.run(arrayOf("help"))

        assertEquals(0, exitCode)
        assertContains(output.toString(), "Usage: reading-list")
        assertEquals("", errors.toString())
    }

    @Test
    fun `add and list commands persist through the data file`() {
        val dataFile = temporaryDirectory.resolve("library.json")
        val output = ByteArrayOutputStream()
        val errors = ByteArrayOutputStream()
        val app = CliApplication(PrintStream(output), PrintStream(errors), emptyMap())

        val addExit = app.run(
            arrayOf(
                "--data",
                dataFile.toString(),
                "add",
                "--title",
                "Clean Code",
                "--author",
                "Robert C. Martin",
                "--pages",
                "464",
            ),
        )
        val listExit = app.run(arrayOf("--data", dataFile.toString(), "list"))
        val bookId = Regex("\"id\"\\s*:\\s*\"([^\"]+)\"").find(Files.readString(dataFile))!!.groupValues[1]

        assertEquals(0, addExit)
        assertEquals(0, listExit)
        assertContains(output.toString(), "Added")
        assertContains(output.toString(), bookId)
        assertContains(output.toString(), "Clean Code")
        assertEquals("", errors.toString())
    }

    @Test
    fun `commands read and update the same persisted library`() {
        val dataFile = temporaryDirectory.resolve("workflow.json")
        val output = ByteArrayOutputStream()
        val errors = ByteArrayOutputStream()
        val app = CliApplication(PrintStream(output), PrintStream(errors), emptyMap())

        fun resetOutput() {
            output.reset()
            errors.reset()
        }

        assertEquals(
            0,
            app.run(
                arrayOf(
                    "--data", dataFile.toString(),
                    "add",
                    "--title", "Refactoring",
                    "--author", "Martin Fowler",
                    "--pages", "448",
                    "--priority", "high",
                    "--tags", "software, design",
                ),
            ),
        )
        val id = Regex("\"id\"\\s*:\\s*\"([^\"]+)\"").find(Files.readString(dataFile))!!.groupValues[1]
        assertContains(output.toString(), id)

        resetOutput()
        assertEquals(0, app.run(arrayOf("--data", dataFile.toString(), "next")))
        assertContains(output.toString(), "Next: Refactoring")

        resetOutput()
        assertEquals(0, app.run(arrayOf("--data", dataFile.toString(), "show", id)))
        assertContains(output.toString(), "Status:      TO_READ")
        assertContains(output.toString(), "Tags:        software, design")

        resetOutput()
        assertEquals(
            0,
            app.run(arrayOf("--data", dataFile.toString(), "update", id, "--status", "finished", "--rating", "4")),
        )
        assertContains(output.toString(), "Updated")

        resetOutput()
        assertEquals(0, app.run(arrayOf("--data", dataFile.toString(), "stats")))
        assertContains(output.toString(), "Books:         1")
        assertContains(output.toString(), "Average rating:4.00")

        resetOutput()
        assertEquals(0, app.run(arrayOf("--data", dataFile.toString(), "next")))
        assertContains(output.toString(), "No unfinished books.")

        resetOutput()
        assertEquals(0, app.run(arrayOf("--data", dataFile.toString(), "remove", id)))
        assertContains(output.toString(), "Removed")

        resetOutput()
        assertEquals(0, app.run(arrayOf("--data", dataFile.toString(), "list")))
        assertContains(output.toString(), "No books found.")
        assertEquals("", errors.toString())
    }

    @Test
    fun `configured data location is used when no global option is supplied`() {
        val dataFile = temporaryDirectory.resolve("configured.json")
        val output = ByteArrayOutputStream()
        val app = CliApplication(
            PrintStream(output),
            PrintStream(ByteArrayOutputStream()),
            mapOf("READING_LIST_DATA" to dataFile.toString()),
        )

        val exitCode = app.run(arrayOf("add", "--title", "Dune", "--author", "Frank Herbert", "--pages", "412"))

        assertEquals(0, exitCode)
        assertTrue(Files.exists(dataFile))
        assertContains(output.toString(), "Added")
    }

    @Test
    fun `known application and persistence failures return explicit exit codes`() {
        val dataFile = temporaryDirectory.resolve("broken.json")
        val errors = ByteArrayOutputStream()
        val app = CliApplication(PrintStream(ByteArrayOutputStream()), PrintStream(errors), emptyMap())

        assertEquals(3, app.run(arrayOf("--data", dataFile.toString(), "show", "missing")))
        assertContains(errors.toString(), "Book not found")

        Files.writeString(dataFile, "{broken")
        errors.reset()
        assertEquals(4, app.run(arrayOf("--data", dataFile.toString(), "list")))
        assertContains(errors.toString(), "Could not parse library data")
    }

    @Test
    fun `unknown command returns usage error`() {
        val output = ByteArrayOutputStream()
        val errors = ByteArrayOutputStream()
        val app = CliApplication(PrintStream(output), PrintStream(errors), emptyMap())

        val exitCode = app.run(arrayOf("unknown"))

        assertEquals(2, exitCode)
        assertEquals("", output.toString())
        assertContains(errors.toString(), "Unknown command")
    }
}
