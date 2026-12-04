package com.hanwentao.readinglist.cli

import com.hanwentao.readinglist.domain.Priority
import com.hanwentao.readinglist.domain.ReadingStatus
import com.hanwentao.readinglist.domain.UsageException
import java.nio.file.InvalidPathException
import java.nio.file.Path

sealed interface Command {
    data object Help : Command
    data class Add(
        val title: String,
        val author: String,
        val priority: Priority,
        val totalPages: Int,
        val tags: List<String>,
    ) : Command
    data class ListBooks(val status: ReadingStatus?) : Command
    data class Show(val id: String) : Command
    data class Update(
        val id: String,
        val title: String?,
        val author: String?,
        val status: ReadingStatus?,
        val priority: Priority?,
        val totalPages: Int?,
        val currentPage: Int?,
        val rating: Int?,
        val tags: List<String>?,
    ) : Command
    data class Remove(val id: String) : Command
    data object Next : Command
    data object Stats : Command
}

data class ParsedInvocation(
    val command: Command,
    val dataFile: Path?,
)

object CliParser {
    private val helpCommands = setOf("help", "--help")

    fun parse(rawArgs: Array<String>): ParsedInvocation {
        if (rawArgs.isEmpty() || rawArgs[0] in helpCommands) {
            return ParsedInvocation(Command.Help, dataFile = null)
        }
        val globalOptions = parseGlobalOptions(rawArgs)
        val commandName = rawArgs[globalOptions.commandIndex]
        val arguments = rawArgs.drop(globalOptions.commandIndex + 1)
        val command = when (commandName) {
            "add" -> parseAdd(arguments)
            "list" -> parseList(arguments)
            "show" -> parseShow(arguments)
            "update" -> parseUpdate(arguments)
            "remove" -> parseRemove(arguments)
            "next" -> parseNoArgs(arguments, Command.Next)
            "stats" -> parseNoArgs(arguments, Command.Stats)
            else -> usageError("Unknown command: $commandName")
        }
        return ParsedInvocation(command, globalOptions.dataFile)
    }

    private fun parseGlobalOptions(rawArgs: Array<String>): GlobalOptions {
        if (rawArgs[0] != "--data") {
            return GlobalOptions(dataFile = null, commandIndex = 0)
        }
        if (rawArgs.size < 2 || rawArgs[1].startsWith("--")) {
            usageError("--data requires a file path")
        }
        if (rawArgs.size < 3) {
            usageError("Expected a command after --data")
        }
        return GlobalOptions(dataFile = parsePath(rawArgs[1]), commandIndex = 2)
    }

    private fun parseAdd(arguments: List<String>): Command.Add {
        val options = parseOptions(
            arguments,
            allowed = setOf("--title", "--author", "--priority", "--pages", "--tags"),
            expectedPositionals = 0,
        )
        return Command.Add(
            title = options.required("--title"),
            author = options.required("--author"),
            priority = options.optional("--priority")?.let { parseEnum<Priority>(it, "priority") } ?: Priority.NORMAL,
            totalPages = options.required("--pages").let { parsePositiveInt(it, "pages") },
            tags = options.optional("--tags")?.let(::parseTags) ?: emptyList(),
        )
    }

    private fun parseList(arguments: List<String>): Command.ListBooks {
        val options = parseOptions(arguments, setOf("--status"), expectedPositionals = 0)
        return Command.ListBooks(options.optional("--status")?.let { parseEnum<ReadingStatus>(it, "status") })
    }

    private fun parseShow(arguments: List<String>): Command.Show {
        val options = parseOptions(arguments, emptySet(), expectedPositionals = 1)
        return Command.Show(options.positionals.single())
    }

    private fun parseRemove(arguments: List<String>): Command.Remove {
        val options = parseOptions(arguments, emptySet(), expectedPositionals = 1)
        return Command.Remove(options.positionals.single())
    }

    private fun parseUpdate(arguments: List<String>): Command.Update {
        val allowed = setOf(
            "--title",
            "--author",
            "--status",
            "--priority",
            "--pages",
            "--page",
            "--rating",
            "--tags",
        )
        val options = parseOptions(arguments, allowed, expectedPositionals = 1)
        return Command.Update(
            id = options.positionals.single(),
            title = options.optional("--title"),
            author = options.optional("--author"),
            status = options.optional("--status")?.let { parseEnum<ReadingStatus>(it, "status") },
            priority = options.optional("--priority")?.let { parseEnum<Priority>(it, "priority") },
            totalPages = options.optional("--pages")?.let { parsePositiveInt(it, "pages") },
            currentPage = options.optional("--page")?.let { parseNonNegativeInt(it, "page") },
            rating = options.optional("--rating")?.let { parseRating(it) },
            tags = options.optional("--tags")?.let(::parseTags),
        )
    }

    private fun parseNoArgs(arguments: List<String>, command: Command): Command {
        parseOptions(arguments, emptySet(), expectedPositionals = 0)
        return command
    }

    private fun parseOptions(
        arguments: List<String>,
        allowed: Set<String>,
        expectedPositionals: Int,
    ): ParsedOptions {
        val options = linkedMapOf<String, String>()
        val positionals = mutableListOf<String>()
        var index = 0
        while (index < arguments.size) {
            val token = arguments[index]
            if (token.startsWith("--")) {
                if (token !in allowed) {
                    usageError("Unknown option: $token")
                }
                if (options.containsKey(token)) {
                    usageError("Option specified more than once: $token")
                }
                if (index + 1 >= arguments.size || arguments[index + 1].startsWith("--")) {
                    usageError("$token requires a value")
                }
                options[token] = arguments[index + 1]
                index += 2
            } else {
                positionals += token
                index += 1
            }
        }
        if (positionals.size != expectedPositionals) {
            usageError("Expected $expectedPositionals positional argument(s), got ${positionals.size}")
        }
        return ParsedOptions(options, positionals)
    }

    private fun parsePositiveInt(value: String, name: String): Int {
        val parsed = value.toIntOrNull() ?: usageError("$name must be an integer")
        if (parsed <= 0) {
            usageError("$name must be greater than zero")
        }
        return parsed
    }

    private fun parseNonNegativeInt(value: String, name: String): Int {
        val parsed = value.toIntOrNull() ?: usageError("$name must be an integer")
        if (parsed < 0) {
            usageError("$name must be zero or greater")
        }
        return parsed
    }

    private fun parseRating(value: String): Int {
        val parsed = value.toIntOrNull() ?: usageError("rating must be an integer")
        if (parsed !in 1..5) {
            usageError("rating must be between 1 and 5")
        }
        return parsed
    }

    private fun parseTags(value: String): List<String> {
        return value.split(',').map(String::trim).filter(String::isNotEmpty)
    }

    private inline fun <reified T : Enum<T>> parseEnum(value: String, name: String): T {
        val normalized = value.trim().uppercase().replace('-', '_')
        return enumValues<T>().firstOrNull { it.name == normalized }
            ?: usageError("Invalid $name: $value")
    }

    private fun parsePath(value: String): Path {
        return try {
            Path.of(value)
        } catch (exception: InvalidPathException) {
            throw UsageException("Invalid data file path: ${exception.input}", exception)
        }
    }

    private fun usageError(message: String): Nothing = throw UsageException(message)

    private data class GlobalOptions(
        val dataFile: Path?,
        val commandIndex: Int,
    )

    private data class ParsedOptions(
        val values: Map<String, String>,
        val positionals: List<String>,
    ) {
        fun required(name: String): String = optional(name) ?: usageError("Missing required option: $name")

        fun optional(name: String): String? = values[name]
    }
}
