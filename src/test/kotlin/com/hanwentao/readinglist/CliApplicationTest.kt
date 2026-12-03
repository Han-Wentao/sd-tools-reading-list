package com.hanwentao.readinglist

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class CliApplicationTest {
    @Test
    fun `help prints usage and succeeds`() {
        val output = ByteArrayOutputStream()
        val errors = ByteArrayOutputStream()
        val app = CliApplication(PrintStream(output), PrintStream(errors))

        val exitCode = app.run(arrayOf("help"))

        assertEquals(0, exitCode)
        assertContains(output.toString(), "Usage: reading-list")
        assertEquals("", errors.toString())
    }

    @Test
    fun `unknown command returns usage error`() {
        val output = ByteArrayOutputStream()
        val errors = ByteArrayOutputStream()
        val app = CliApplication(PrintStream(output), PrintStream(errors))

        val exitCode = app.run(arrayOf("unknown"))

        assertEquals(2, exitCode)
        assertEquals("", output.toString())
        assertContains(errors.toString(), "Unknown command")
    }
}
