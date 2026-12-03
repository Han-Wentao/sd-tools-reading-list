package com.hanwentao.readinglist

import java.io.PrintStream

class CliApplication(
    private val out: PrintStream = System.out,
    private val err: PrintStream = System.err,
) {
    fun run(args: Array<String>): Int {
        if (args.isEmpty() || args.first() == "help" || args.first() == "--help") {
            out.println(AppInfo.usage)
            return 0
        }
        err.println("Unknown command: ${args.first()}")
        err.println("Run \"reading-list help\" for available commands.")
        return 2
    }
}
