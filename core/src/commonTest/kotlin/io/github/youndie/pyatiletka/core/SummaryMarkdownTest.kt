package io.github.youndie.pyatiletka.core

import io.github.youndie.pyatiletka.core.sample.SampleSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// B-32: summary.md says what the board says, in the board's order, on the sample data of screen-board §6.
class SummaryMarkdownTest {
    private val text = summaryMarkdown(SampleSnapshot.snapshot)
    private val lines = text.lines()

    @Test
    fun theHeaderNamesTheMomentInUtcAndTheOwners() {
        assertEquals("# Пятилетка", lines.first())
        assertTrue("Снимок 12 ноября 2026, 06:17 UTC · youndie · 12 репозиториев." in text, text)
        assertTrue("[snapshot.json](snapshot.json)" in text)
    }

    @Test
    fun theSummaryIsTheBoardsSummary() {
        assertTrue("- План выполнен на 95 %: 698 из 728 пунктов" in lines, text)
        assertTrue("- 1 красный main" in lines, text)
        assertTrue("- 12 PR открыто" in lines, text)
        assertTrue("- 7 ждут меня" in lines, text)
    }

    @Test
    fun theTableHasEveryRepositoryInTheBoardsOrder() {
        val names =
            lines
                .filter { it.startsWith("| [youndie/") }
                .map { it.substringAfter("[").substringBefore("]") }
        assertEquals(boardOrder(SampleSnapshot.repos).map { it.fullName }, names)
        val tacku = lines.first { it.startsWith("| [youndie/tacku]") }
        assertEquals(
            "| [youndie/tacku](https://github.com/youndie/tacku) | Ошибка | 1 | 48 из 60 — 80\u00A0% | 1 |",
            tacku,
        )
    }

    @Test
    fun aRedRepositoryListsItsFailedChecksPullRequestsAndItems() {
        val section = text.substringAfter("### [youndie/tacku]").substringBefore("\n### ")
        assertTrue("main ошибка" in section, section)
        assertTrue("- [server / test](" in section, section)
        assertTrue("- [#77 chore(deps): update kompot to v0.40.1](" in section, section)
        assertTrue("— идёт · бот · 1 час" in section, section)
        val items = section.lines().filter { it.startsWith("- [B-") }
        assertEquals("B-61", items.first().substringAfter("[").substringBefore(" "), "a question comes first")
        assertTrue(items.first().endsWith("— вопрос · P3"), items.first())
    }

    @Test
    fun aQuietRepositoryHasNoSection() {
        val quiet = SampleSnapshot.repos.filter { it.isQuiet }
        assertTrue(quiet.isNotEmpty())
        quiet.forEach { assertTrue("### [${it.fullName}]" !in text, it.fullName) }
    }

    @Test
    fun gitHubTextStaysOnOneLineAndCannotOpenMarkdown() {
        assertEquals("fix \\| table \\[x\\] and \\`code\\` \\*now\\*", oneLine("fix | table [x]\nand `code` *now*"))
    }
}
