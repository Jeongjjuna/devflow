package devflow.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BranchParserTest {

    @Test
    fun `일반적인 feature 브랜치에서 이슈 키 추출`() {
        val result = BranchParser.extractIssueKey("feature/PAY-123-payment-refactor")
        assertEquals("PAY-123", result.getOrThrow())
    }

    @Test
    fun `숫자가 포함된 프로젝트 키 추출`() {
        val result = BranchParser.extractIssueKey("feature/BE4-123-some-feature")
        assertEquals("BE4-123", result.getOrThrow())
    }

    @Test
    fun `bugfix 브랜치에서 이슈 키 추출`() {
        val result = BranchParser.extractIssueKey("bugfix/PROJ-456")
        assertEquals("PROJ-456", result.getOrThrow())
    }

    @Test
    fun `hotfix 브랜치에서 이슈 키 추출`() {
        val result = BranchParser.extractIssueKey("hotfix/ABC7-7-fix-login")
        assertEquals("ABC7-7", result.getOrThrow())
    }

    @Test
    fun `이슈 키만 있는 브랜치명`() {
        val result = BranchParser.extractIssueKey("PAY-999")
        assertEquals("PAY-999", result.getOrThrow())
    }

    @Test
    fun `main 브랜치는 실패`() {
        val result = BranchParser.extractIssueKey("main")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `develop 브랜치는 실패`() {
        val result = BranchParser.extractIssueKey("develop")
        assertTrue(result.isFailure)
    }

    @Test
    fun `소문자 이슈 키는 감지하지 않음`() {
        val result = BranchParser.extractIssueKey("feature/pay-123")
        assertTrue(result.isFailure)
    }

    @Test
    fun `에러 메시지에 브랜치명 포함`() {
        val branchName = "main"
        val result = BranchParser.extractIssueKey(branchName)
        assertTrue(result.exceptionOrNull()!!.message!!.contains(branchName))
    }
}
