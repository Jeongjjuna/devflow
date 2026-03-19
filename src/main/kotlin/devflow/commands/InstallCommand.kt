package devflow.commands

import picocli.CommandLine.*
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.system.exitProcess

@Command(
    name = "install",
    mixinStandardHelpOptions = true,
    description = ["Install devflow to the system (macOS: /usr/local/bin, Windows: %APPDATA%\\devflow)"]
)
class InstallCommand : Runnable {

    private val isWindows = System.getProperty("os.name").lowercase().contains("win")

    override fun run() {
        val jarSource = resolveRunningJar()

        val (libDir, binFile) = if (isWindows) {
            val base = File(System.getenv("APPDATA") ?: "C:\\devflow", "devflow")
            base to File(base, "devflow.cmd")
        } else {
            File("/usr/local/lib/devflow") to File("/usr/local/bin/devflow")
        }

        val jarDest = File(libDir, "devflow.jar")

        println("Installing devflow...")

        runCatching { libDir.mkdirs() }.getOrElse {
            System.err.println("Error: failed to create ${libDir}: ${it.message}")
            exitProcess(1)
        }

        runCatching {
            Files.copy(jarSource.toPath(), jarDest.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }.getOrElse {
            System.err.println("Error: failed to copy jar to ${jarDest}: ${it.message}")
            if (!isWindows) System.err.println("Tip: try running with sudo")
            exitProcess(1)
        }

        runCatching {
            binFile.writeText(if (isWindows) windowsWrapperScript(jarDest) else macWrapperScript())
            if (!isWindows) binFile.setExecutable(true)
        }.getOrElse {
            System.err.println("Error: failed to create wrapper at ${binFile}: ${it.message}")
            if (!isWindows) System.err.println("Tip: try running with sudo")
            exitProcess(1)
        }

        println("Done! Installed to: ${binFile.absolutePath}")

        if (isWindows) {
            println()
            println("To use 'devflow' from any terminal, add the following to your PATH:")
            println("  ${libDir.absolutePath}")
            println()
            println("  1. Open: System Properties > Environment Variables")
            println("  2. Under 'User variables', select 'Path' and click Edit")
            println("  3. Add: ${libDir.absolutePath}")
        } else {
            println("Run: devflow --help")
        }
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

    private fun macWrapperScript(): String = """
        #!/bin/bash
        JAVA=${'$'}(/usr/libexec/java_home -v 17)/bin/java
        "${'$'}JAVA" -jar /usr/local/lib/devflow/devflow.jar "${'$'}@"
    """.trimIndent() + "\n"

    private fun windowsWrapperScript(jarDest: File): String = """
        @echo off
        if defined JAVA_HOME (
            set JAVA="%JAVA_HOME%\bin\java.exe"
        ) else (
            set JAVA=java
        )
        %JAVA% -jar "${jarDest.absolutePath}" %*
    """.trimIndent() + "\r\n"
}
