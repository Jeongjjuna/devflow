package devflow.commands

import picocli.CommandLine.*
import kotlin.system.exitProcess

@Command(
    name = "branch-diff",
    mixinStandardHelpOptions = true,
    description = ["Show diff between current branch and a base branch"]
)
class BranchDiffCommand : Runnable {

    @Option(names = ["--base"], description = ["Base branch to compare against (default: main)"], defaultValue = "main")
    lateinit var base: String

    override fun run() {
        fun git(vararg args: String): String = runCatching {
            ProcessBuilder(*args)
                .redirectErrorStream(true)
                .start()
                .inputStream.bufferedReader().readText().trim()
        }.getOrElse { e ->
            System.err.println("Error: git command failed: ${e.message}")
            exitProcess(1)
        }

        val branch = git("git", "branch", "--show-current")
        if (branch.isEmpty()) {
            System.err.println("Error: could not determine current branch (detached HEAD?)")
            exitProcess(1)
        }

        val commits = git("git", "log", "$base..HEAD", "--oneline")
        val changedFiles = git("git", "diff", "--name-status", "$base...HEAD")
        val diff = git("git", "diff", "$base...HEAD")

        println("=== Branch ===")
        println(branch)
        println()
        println("=== Commits ===")
        println(commits.ifEmpty { "(no commits)" })
        println()
        println("=== Changed Files ===")
        println(changedFiles.ifEmpty { "(no changed files)" })
        println()
        println("=== Diff ===")
        println(diff.ifEmpty { "(no diff)" })
    }
}
