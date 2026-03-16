package devflow

import devflow.cli.DevflowCommand
import picocli.CommandLine
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val exitCode = CommandLine(DevflowCommand()).execute(*args)
    exitProcess(exitCode)
}
