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
        println("""
  _____  _____  _____   ___       _______  ____  _   _  _____
 |  __ \|_   _||  __ \ / _ \     / ____\ \/ /  \| | / // ____|
 | |__) | | |  | |__) | |_| |   | (___  \  /| . ` || |
 |  _  /  | |  |  _  /|  _  |    \___ \  || |\ || |
 | | \ \ _| |_ | | \ \| | | |    ____) | || | \  || |____
 |_|  \_\|_____||_|  \_|_| |_|   |_____/ /_/|_|  \_| \_____|
        """.trimIndent())
        println()
        println("branch : $branch")
    }
}
