package devflow.cli

import devflow.commands.*
import picocli.CommandLine.*

@Command(
    name = "devflow",
    mixinStandardHelpOptions = true,
    version = ["devflow 1.0"],
    description = ["Developer Workflow Automation CLI"],
    subcommands = [
        InstallCommand::class,
        JiraSyncCommand::class,
        PrDescriptionCommand::class,
        ReleaseNoteCommand::class,
        CommitSummaryCommand::class,
        BranchDiffCommand::class
    ]
)
class DevflowCommand : Runnable {
    override fun run() {
        println("Devflow CLI — run with --help to see available commands")
    }
}
