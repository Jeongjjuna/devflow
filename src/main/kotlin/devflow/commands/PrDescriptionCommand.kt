package devflow.commands

import picocli.CommandLine.*

@Command(
    name = "pr-description",
    mixinStandardHelpOptions = true,
    description = ["Generate PR description from commits and Jira ticket"]
)
class PrDescriptionCommand : Runnable {

    override fun run() {
        println("[실행완료] Generating PR description...")
    }
}
