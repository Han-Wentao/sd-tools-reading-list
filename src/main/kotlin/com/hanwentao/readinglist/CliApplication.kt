package com.hanwentao.readinglist

import com.hanwentao.readinglist.cli.CliParser
import com.hanwentao.readinglist.cli.Command
import com.hanwentao.readinglist.cli.CommandRenderer
import com.hanwentao.readinglist.domain.AppException
import com.hanwentao.readinglist.domain.BookUpdates
import com.hanwentao.readinglist.domain.ReadingListService
import com.hanwentao.readinglist.domain.UsageException
import com.hanwentao.readinglist.persistence.JsonReadingListRepository
import java.io.PrintStream
import java.nio.file.InvalidPathException
import java.nio.file.Path

class CliApplication(
    private val out: PrintStream = System.out,
    private val err: PrintStream = System.err,
    private val environment: Map<String, String> = System.getenv(),
) {
    fun run(args: Array<String>): Int {
        return try {
            val invocation = CliParser.parse(args)
            if (invocation.command == Command.Help) {
                out.println(AppInfo.usage)
                return 0
            }
            val dataFile = resolveDataFile(invocation)
            val service = ReadingListService(JsonReadingListRepository(dataFile))
            val renderer = CommandRenderer(out)
            when (val command = invocation.command) {
                Command.Help -> out.println(AppInfo.usage)
                is Command.Add -> renderer.added(
                    service.add(
                        title = command.title,
                        author = command.author,
                        priority = command.priority,
                        totalPages = command.totalPages,
                        tags = command.tags,
                    ),
                )
                is Command.ListBooks -> renderer.listed(service.list(command.status))
                is Command.Show -> renderer.shown(service.get(command.id))
                is Command.Update -> renderer.updated(
                    service.update(
                        command.id,
                        BookUpdates(
                            title = command.title,
                            author = command.author,
                            status = command.status,
                            priority = command.priority,
                            totalPages = command.totalPages,
                            currentPage = command.currentPage,
                            rating = command.rating,
                            tags = command.tags,
                        ),
                    ),
                )
                is Command.Remove -> renderer.removed(service.remove(command.id))
                Command.Next -> renderer.next(service.next())
                Command.Stats -> renderer.stats(service.stats())
            }
            0
        } catch (exception: AppException) {
            err.println("Error: ${exception.message}")
            exception.exitCode
        }
    }

    private fun resolveDataFile(invocation: com.hanwentao.readinglist.cli.ParsedInvocation): Path {
        val configuredPath = environment["READING_LIST_DATA"]?.takeIf { it.isNotBlank() }
        val defaultPath = Path.of(System.getProperty("user.home"), ".reading-list", "library.json")
        return try {
            invocation.dataFile ?: configuredPath?.let(Path::of) ?: defaultPath
        } catch (exception: InvalidPathException) {
            throw UsageException("Invalid data file path: ${exception.input}", exception)
        }
    }
}
