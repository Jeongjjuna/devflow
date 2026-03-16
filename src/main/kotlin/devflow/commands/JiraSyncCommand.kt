package devflow.commands

import picocli.CommandLine.*

@Command(
    name = "jira-sync",
    mixinStandardHelpOptions = true,
    description = ["Sync current branch info with Jira ticket"]
)
class JiraSyncCommand : Runnable {

    @Parameters(index = "0", description = ["Branch name (e.g. feature/PAY-123-description)"])
    lateinit var branch: String

    override fun run() {
        println("Running jira-sync for branch: $branch")
    }
}
