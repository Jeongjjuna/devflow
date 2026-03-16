package devflow.commands

import picocli.CommandLine.*

@Command(
    name = "release-note",
    mixinStandardHelpOptions = true,
    description = ["Generate release notes from merged PRs"]
)
class ReleaseNoteCommand : Runnable {

    override fun run() {
        println("Generating release notes...")
    }
}
