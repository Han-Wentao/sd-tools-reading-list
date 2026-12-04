package com.hanwentao.readinglist.cli

import com.hanwentao.readinglist.domain.Priority
import com.hanwentao.readinglist.domain.ReadingStatus
import com.hanwentao.readinglist.domain.UsageException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CliParserTest {
    @Test
    fun `add command parses required and optional options`() {
        val invocation = CliParser.parse(
            arrayOf(
                "--data",
                "library.json",
                "add",
                "--title",
                "Clean Code",
                "--author",
                "Robert C. Martin",
                "--pages",
                "464",
                "--priority",
                "high",
                "--tags",
                "software, craft",
            ),
        )

        assertEquals("library.json", invocation.dataFile.toString())
        val command = invocation.command as Command.Add
        assertEquals("Clean Code", command.title)
        assertEquals(464, command.totalPages)
        assertEquals(Priority.HIGH, command.priority)
        assertEquals(listOf("software", "craft"), command.tags)
    }

    @Test
    fun `update command parses progress and rating`() {
        val invocation = CliParser.parse(
            arrayOf("update", "book-1", "--status", "finished", "--page", "300", "--rating", "5"),
        )

        val command = invocation.command as Command.Update
        assertEquals("book-1", command.id)
        assertEquals(ReadingStatus.FINISHED, command.status)
        assertEquals(300, command.currentPage)
        assertEquals(5, command.rating)
        assertNull(invocation.dataFile)
    }

    @Test
    fun `unknown options are rejected with usage errors`() {
        assertThrows<UsageException> {
            CliParser.parse(arrayOf("add", "--title", "A", "--author", "B", "--pages", "10", "--wat", "no"))
        }
    }

    @Test
    fun `invalid enum values are rejected`() {
        assertThrows<UsageException> {
            CliParser.parse(arrayOf("list", "--status", "abandoned"))
        }
    }

    @Test
    fun `help used as an option value remains a title`() {
        val invocation = CliParser.parse(
            arrayOf("add", "--title", "help", "--author", "A", "--pages", "10"),
        )

        val command = invocation.command as Command.Add
        assertEquals("help", command.title)
    }
    @Test
    fun `global help and data option forms are parsed`() {
        assertTrue(CliParser.parse(arrayOf("--help")).command is Command.Help)
        assertTrue(CliParser.parse(arrayOf("help")).command is Command.Help)
        assertTrue(CliParser.parse(emptyArray()).command is Command.Help)

        val invocation = CliParser.parse(arrayOf("--data", "library.json", "show", "book-1"))
        assertEquals("library.json", invocation.dataFile.toString())
        assertEquals("book-1", (invocation.command as Command.Show).id)
    }

    @Test
    fun `remaining commands are parsed`() {
        assertEquals(ReadingStatus.READING, (CliParser.parse(arrayOf("list", "--status", "reading")).command as Command.ListBooks).status)
        assertEquals("book-2", (CliParser.parse(arrayOf("remove", "book-2")).command as Command.Remove).id)
        assertTrue(CliParser.parse(arrayOf("next")).command is Command.Next)
        assertTrue(CliParser.parse(arrayOf("stats")).command is Command.Stats)
    }

    @Test
    fun `global option and numeric errors are rejected`() {
        assertThrows<UsageException> { CliParser.parse(arrayOf("--data")) }
        assertThrows<UsageException> { CliParser.parse(arrayOf("--data", "library.json")) }
        assertThrows<UsageException> { CliParser.parse(arrayOf("--data", "\u0000", "list")) }
        assertThrows<UsageException> { CliParser.parse(arrayOf("add", "--title", "A", "--author", "B", "--pages", "zero")) }
        assertThrows<UsageException> { CliParser.parse(arrayOf("add", "--title", "A", "--author", "B", "--pages", "0")) }
        assertThrows<UsageException> { CliParser.parse(arrayOf("update", "book-1", "--page", "-1")) }
        assertThrows<UsageException> { CliParser.parse(arrayOf("update", "book-1", "--rating", "6")) }
    }

    @Test
    fun `duplicate options and missing values are rejected`() {
        assertThrows<UsageException> {
            CliParser.parse(arrayOf("add", "--title", "A", "--title", "B", "--author", "C", "--pages", "10"))
        }
        assertThrows<UsageException> {
            CliParser.parse(arrayOf("add", "--title", "--author", "C", "--pages", "10"))
        }
        assertThrows<UsageException> { CliParser.parse(arrayOf("show")) }
        assertThrows<UsageException> { CliParser.parse(arrayOf("next", "unexpected")) }
        assertFalse(CliParser.parse(arrayOf("add", "--title", "A", "--author", "B", "--pages", "10")).dataFile != null)
    }
}
