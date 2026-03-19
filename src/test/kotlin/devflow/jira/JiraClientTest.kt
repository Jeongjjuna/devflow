package devflow.jira

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JiraClientTest {

    private val config = JiraConfig(
        baseUrl = "https://example.atlassian.net",
        email = "test@example.com",
        apiToken = "token123"
    )
    private val client = JiraClient(config)

    // --- JiraConfig ---

    @Test
    fun `baseUrl trailing slash 제거`() {
        val c = JiraConfig("https://example.atlassian.net/", "e", "t")
        assertEquals("https://example.atlassian.net", c.normalizedBaseUrl)
    }

    @Test
    fun `baseUrl trailing slash 없으면 그대로`() {
        val c = JiraConfig("https://example.atlassian.net", "e", "t")
        assertEquals("https://example.atlassian.net", c.normalizedBaseUrl)
    }

    // --- escapeJson ---

    @Test
    fun `일반 문자열은 그대로`() {
        assertEquals("hello world", client.escapeJson("hello world"))
    }

    @Test
    fun `쌍따옴표 이스케이프`() {
        assertEquals("say \\\"hi\\\"", client.escapeJson("say \"hi\""))
    }

    @Test
    fun `백슬래시 이스케이프`() {
        assertEquals("C:\\\\Users", client.escapeJson("C:\\Users"))
    }

    @Test
    fun `줄바꿈 이스케이프`() {
        assertEquals("line1\\nline2", client.escapeJson("line1\nline2"))
    }

    @Test
    fun `캐리지 리턴 이스케이프`() {
        assertEquals("\\r", client.escapeJson("\r"))
    }

    @Test
    fun `탭 이스케이프`() {
        assertEquals("col1\\tcol2", client.escapeJson("col1\tcol2"))
    }

    @Test
    fun `제어문자 유니코드 이스케이프`() {
        assertEquals("\\u0001", client.escapeJson("\u0001"))
    }

    @Test
    fun `한글 문자열은 그대로`() {
        val text = "PR 리뷰 완료, 결제 모듈 리팩토링"
        assertEquals(text, client.escapeJson(text))
    }

    // --- buildAdfBody ---

    @Test
    fun `ADF body 형식 검증`() {
        val body = client.buildAdfBody("hello")
        assertEquals(
            """{"fields":{"description":{"version":1,"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"hello"}]}]}}}""",
            body
        )
    }

    @Test
    fun `ADF body 내 특수문자 이스케이프 적용`() {
        val body = client.buildAdfBody("say \"hi\"")
        assertTrue(body.contains("say \\\"hi\\\""))
    }

    // --- parseToAdfNodes ---

    @Test
    fun `섹션 헤더가 heading 노드로 변환됨`() {
        val nodes = client.parseToAdfNodes("[문제]")
        assertEquals(1, nodes.size)
        assertEquals(
            """{"type":"heading","attrs":{"level":3},"content":[{"type":"text","text":"문제"}]}""",
            nodes[0]
        )
    }

    @Test
    fun `bullet 항목이 bulletList 노드로 변환됨`() {
        val nodes = client.parseToAdfNodes("- 항목1\n- 항목2")
        assertEquals(1, nodes.size)
        assertEquals(
            """{"type":"bulletList","content":[{"type":"listItem","content":[{"type":"paragraph","content":[{"type":"text","text":"항목1"}]}]},{"type":"listItem","content":[{"type":"paragraph","content":[{"type":"text","text":"항목2"}]}]}]}""",
            nodes[0]
        )
    }

    @Test
    fun `일반 텍스트가 paragraph 노드로 변환됨`() {
        val nodes = client.parseToAdfNodes("일반 설명입니다")
        assertEquals(1, nodes.size)
        assertEquals(
            """{"type":"paragraph","content":[{"type":"text","text":"일반 설명입니다"}]}""",
            nodes[0]
        )
    }

    @Test
    fun `빈 줄은 노드로 변환되지 않음`() {
        val nodes = client.parseToAdfNodes("\n\n")
        assertEquals(0, nodes.size)
    }

    @Test
    fun `템플릿 전체가 올바른 ADF 노드 순서로 변환됨`() {
        val template = """
            [문제]
            기존 기능에 버그가 있었음

            [작업 내역]
            - 버그 수정
            - 테스트 추가

            [완료 기준]
            - 테스트 통과
        """.trimIndent()
        val nodes = client.parseToAdfNodes(template)
        assertEquals(6, nodes.size)
        assertTrue(nodes[0].contains("\"heading\""))
        assertTrue(nodes[0].contains("문제"))
        assertTrue(nodes[1].contains("\"paragraph\""))
        assertTrue(nodes[2].contains("\"heading\""))
        assertTrue(nodes[2].contains("작업 내역"))
        assertTrue(nodes[3].contains("\"bulletList\""))
        assertTrue(nodes[4].contains("\"heading\""))
        assertTrue(nodes[4].contains("완료 기준"))
        assertTrue(nodes[5].contains("\"bulletList\""))
    }
}
