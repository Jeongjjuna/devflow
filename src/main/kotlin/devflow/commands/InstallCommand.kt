package devflow.commands

import picocli.CommandLine.*
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.system.exitProcess

@Command(
    name = "install",
    mixinStandardHelpOptions = true,
    description = ["Install devflow to /usr/local/bin"]
)
class InstallCommand : Runnable {

    override fun run() {
        val jarSource = resolveRunningJar()

        val libDir = File("/usr/local/lib/devflow")
        val jarDest = File(libDir, "devflow.jar")
        val binFile = File("/usr/local/bin/devflow")

        println("Installing devflow...")

        runCatching { libDir.mkdirs() }.getOrElse {
            System.err.println("Error: failed to create ${libDir}: ${it.message}")
            exitProcess(1)
        }

        runCatching {
            Files.copy(jarSource.toPath(), jarDest.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }.getOrElse {
            System.err.println("Error: failed to copy jar to ${jarDest}: ${it.message}")
            System.err.println("Tip: try running with sudo")
            exitProcess(1)
        }

        runCatching {
            binFile.writeText(wrapperScript())
            binFile.setExecutable(true)
        }.getOrElse {
            System.err.println("Error: failed to create wrapper at ${binFile}: ${it.message}")
            System.err.println("Tip: try running with sudo")
            exitProcess(1)
        }

        println("Done!")
        println("Run: devflow --help")
    }

    private fun resolveRunningJar(): File {
        val uri = InstallCommand::class.java.protectionDomain?.codeSource?.location?.toURI()
            ?: run {
                System.err.println("Error: cannot determine running jar location")
                exitProcess(1)
            }
        val file = File(uri)
        if (!file.exists() || !file.name.endsWith(".jar")) {
            System.err.println("Error: install must be run from a jar file (java -jar devflow-all.jar install)")
            exitProcess(1)
        }
        return file
    }

    private fun wrapperScript(): String = """
        #!/bin/bash
        JAVA=${'$'}(/usr/libexec/java_home -v 17)/bin/java
        "${'$'}JAVA" -jar /usr/local/lib/devflow/devflow.jar "${'$'}@"
    """.trimIndent() + "\n"
}
