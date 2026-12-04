package com.hanwentao.readinglist

object AppInfo {
    const val NAME = "reading-list"
    const val VERSION = "1.0.1"

    val usage: String = """
        Usage: reading-list [--data <file>] <command> [options]

        Commands:
          add       Add a book
          list      List books, optionally filtered by status
          show      Show one book by id
          update    Change a book and its progress
          remove    Remove a book by id
          next      Recommend the highest-priority unfinished book
          stats     Show totals for status and pages
          help      Show this help

        Add options:
          --title <text>       Required title
          --author <text>      Required author
          --pages <number>     Required total page count
          --priority <level>   low, normal or high (default: normal)
          --tags <list>        Comma-separated tags

        List options:
          --status <status>    to-read, reading or finished

        Update options:
          --title <text>       New title
          --author <text>      New author
          --status <status>    to-read, reading or finished
          --priority <level>   low, normal or high
          --pages <number>     New total page count
          --page <number>      Current page
          --rating <1-5>       Rating for a finished book
          --tags <list>        Replace tags

        Examples:
          reading-list add --title "Clean Code" --author "Robert C. Martin" --pages 464 --priority high
          reading-list list --status reading
          reading-list update <id> --page 120
          reading-list update <id> --status finished --rating 5
          reading-list next

        Set READING_LIST_DATA to change the JSON library location.
    """.trimIndent()
}
