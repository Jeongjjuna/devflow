package devflow.commands

import picocli.CommandLine.*

@Command(
    name = "commit-summary",
    mixinStandardHelpOptions = true,
    description = ["Summarize recent commits on the current branch"]
)
class CommitSummaryCommand : Runnable {

    override fun run() {
        println("Summarizing commits...")
    }
}
