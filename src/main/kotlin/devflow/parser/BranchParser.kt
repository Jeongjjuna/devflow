package devflow.parser

object BranchParser {

    private val issueKeyRegex = Regex("[A-Z][A-Z0-9]*-\\d+")

    fun extractIssueKey(branchName: String): Result<String> {
        val match = issueKeyRegex.find(branchName)
            ?: return Result.failure(IllegalArgumentException("No Jira issue key found in branch name: '$branchName'"))
        return Result.success(match.value)
    }
}
