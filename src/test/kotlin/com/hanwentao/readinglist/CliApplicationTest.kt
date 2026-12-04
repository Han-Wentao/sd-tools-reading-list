package com.hanwentao.readinglist

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Path
import kotlin.test.assertContains
import kotlin.test.assertEquals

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

        assertEquals(0, addExit)
        assertEquals(0, listExit)
        assertContains(output.toString(), "Added")
        assertContains(output.toString(), "Clean Code")
        assertEquals("", errors.toString())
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
