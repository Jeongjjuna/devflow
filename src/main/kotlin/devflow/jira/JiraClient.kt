package devflow.jira

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.Base64

data class JiraConfig(
    val baseUrl: String,
    val email: String,
    val apiToken: String
) {
    val normalizedBaseUrl: String = baseUrl.trimEnd('/')
}

class JiraClient(private val config: JiraConfig) {

    private val httpClient = HttpClient.newHttpClient()

    fun updateDescription(issueKey: String, summaryText: String): Result<Unit> {
        val url = "${config.normalizedBaseUrl}/rest/api/3/issue/$issueKey"
        val credentials = Base64.getEncoder().encodeToString("${config.email}:${config.apiToken}".toByteArray())
        val body = buildAdfBody(summaryText)

        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Authorization", "Basic $credentials")
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(body))
            .build()

        return try {
            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            when (response.statusCode()) {
                204 -> Result.success(Unit)
                401 -> Result.failure(RuntimeException("Authentication failed (401): check JIRA_EMAIL and JIRA_API_TOKEN"))
                403 -> Result.failure(RuntimeException("Permission denied (403): insufficient permissions to update issue $issueKey"))
                404 -> Result.failure(RuntimeException("Issue not found (404): $issueKey does not exist in ${config.normalizedBaseUrl}"))
                else -> Result.failure(RuntimeException("Unexpected response (${response.statusCode()}): ${response.body()}"))
            }
        } catch (e: Exception) {
            Result.failure(RuntimeException("HTTP request failed: ${e.message}", e))
        }
    }

    internal fun buildAdfBody(text: String): String {
        val nodes = parseToAdfNodes(text)
        val contentJson = nodes.joinToString(",")
        return """{"fields":{"description":{"version":1,"type":"doc","content":[$contentJson]}}}"""
    }

    internal fun parseToAdfNodes(text: String): List<String> {
        val lines = text.lines()
        val nodes = mutableListOf<String>()
        var i = 0

        while (i < lines.size) {
            val line = lines[i]
            when {
                line.isBlank() -> i++
                line.matches(Regex("""^\[.+]$""")) -> {
                    val heading = line.removeSurrounding("[", "]")
                    nodes.add("""{"type":"heading","attrs":{"level":3},"content":[{"type":"text","text":"${escapeJson(heading)}"}]}""")
                    i++
                }
                line.startsWith("- ") -> {
                    val items = mutableListOf<String>()
                    while (i < lines.size && lines[i].startsWith("- ")) {
                        val itemText = lines[i].removePrefix("- ")
                        items.add("""{"type":"listItem","content":[{"type":"paragraph","content":[{"type":"text","text":"${escapeJson(itemText)}"}]}]}""")
                        i++
                    }
                    nodes.add("""{"type":"bulletList","content":[${items.joinToString(",")}]}""")
                }
                else -> {
                    nodes.add("""{"type":"paragraph","content":[{"type":"text","text":"${escapeJson(line)}"}]}""")
                    i++
                }
            }
        }

        return nodes
    }

    internal fun escapeJson(text: String): String = buildString {
        for (ch in text) {
            when (ch) {
                '\\' -> append("\\\\")
                '"'  -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (ch.code < 0x20) append("\\u%04x".format(ch.code)) else append(ch)
            }
        }
    }
}
