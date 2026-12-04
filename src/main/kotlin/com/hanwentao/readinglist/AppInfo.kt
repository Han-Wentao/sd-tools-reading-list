package com.hanwentao.readinglist

object AppInfo {
    const val NAME = "reading-list"
    const val VERSION = "0.1.0"

    val usage: String = """
        Usage: reading-list <command> [options]

        Commands:
          add       Add a book to the reading list
          list      List books
          show      Show one book
          update    Change a book
          remove    Remove a book
          next      Recommend the next unfinished book
          stats     Show reading statistics
          help      Show this help

        Run "reading-list help" for command details.
    """.trimIndent()
}
