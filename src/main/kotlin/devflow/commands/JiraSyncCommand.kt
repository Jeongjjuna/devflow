package devflow.commands

import devflow.jira.JiraClient
import devflow.jira.JiraConfig
import devflow.parser.BranchParser
import picocli.CommandLine.*
import kotlin.system.exitProcess

@Command(
    name = "jira-sync",
    mixinStandardHelpOptions = true,
    description = ["Sync current branch info with Jira ticket"]
)
class JiraSyncCommand : Runnable {

    @Parameters(index = "0", description = ["Summary text to store in the Jira issue description"])
    lateinit var summary: String

    override fun run() {
        val baseUrl = System.getenv("JIRA_BASE_URL")
            ?: run { System.err.println("Error: JIRA_BASE_URL not set"); exitProcess(1) }
        val email = System.getenv("JIRA_EMAIL")
            ?: run { System.err.println("Error: JIRA_EMAIL not set"); exitProcess(1) }
        val apiToken = System.getenv("JIRA_API_TOKEN")
            ?: run { System.err.println("Error: JIRA_API_TOKEN not set"); exitProcess(1) }

        val branch = runCatching {
            ProcessBuilder("git", "branch", "--show-current")
                .redirectErrorStream(true)
                .start()
                .inputStream.bufferedReader().readText().trim()
        }.getOrElse { e ->
            System.err.println("Error: failed to get current branch: ${e.message}")
            exitProcess(1)
        }

        if (branch.isEmpty()) {
            System.err.println("Error: could not determine current branch (detached HEAD?)")
            exitProcess(1)
        }

        val issueKey = BranchParser.extractIssueKey(branch).getOrElse { e ->
            System.err.println("Error: ${e.message}")
            exitProcess(1)
        }

        println("Branch  : $branch")
        println("Issue   : $issueKey")
        println("Summary : $summary")
        println("Updating Jira description...")

        val config = JiraConfig(baseUrl, email, apiToken)
        JiraClient(config).updateDescription(issueKey, summary).fold(
            onSuccess = { println("Done: description updated for $issueKey") },
            onFailure = { e -> System.err.println("Error: ${e.message}"); exitProcess(1) }
        )
    }
}
