package io.github.youndie.pyatiletka.core

import io.github.youndie.pyatiletka.core.screen.Texts
import kotlinx.datetime.TimeZone

/** The text board's file name next to `snapshot.json` on the page (docs/api/endpoint-snapshot.md). */
const val SUMMARY_FILE: String = "summary.md"

/**
 * The board as Markdown: `summary.md` next to `snapshot.json` on the page (B-32), for whoever reads the
 * portfolio without WebGL2 — a plain browser, a script, an assistant fetching the address. It is drawn
 * by the board's own rules — [summarize], [boardOrder], [cardPullRequests], [cardItems] — and in the
 * board's words ([Texts]), so the text and the page never disagree. Times are UTC: a file has no
 * viewer to take a zone from.
 */
fun summaryMarkdown(snapshot: Snapshot): String =
    buildString {
        val summary = summarize(snapshot.repos)
        val rows = boardOrder(snapshot.repos)

        appendLine("# ${Texts.TITLE}")
        appendLine()
        appendLine(
            "${Texts.takenAt(snapshot.takenAt, TimeZone.UTC)} UTC · " +
                "${Texts.owners(snapshot.owners, snapshot.repos.size)}. " +
                "Тот же снимок в JSON — [snapshot.json](snapshot.json), доска — [страница](./).",
        )
        appendLine()

        appendLine("## Сводка")
        appendLine()
        val share = summary.percent?.let { Texts.planDoneLine(it) } ?: "Посчитанных планов нет"
        appendLine("- $share: ${summary.done} из ${summary.plan} ${Texts.itemsOf(summary.plan)}")
        appendLine("- ${summary.red} ${Texts.redMain(summary.red)}")
        appendLine("- ${summary.openPullRequests} ${Texts.pullRequestsOpen(summary.openPullRequests)}")
        appendLine("- ${summary.waiting} ${Texts.waitingMe(summary.waiting)}")
        appendLine()

        appendLine("## Доска")
        appendLine()
        val columns =
            listOf(Texts.COLUMN_REPO, Texts.COLUMN_MAIN, Texts.COLUMN_PR, Texts.COLUMN_PLAN, Texts.COLUMN_WAITING)
        appendLine(columns.joinToString(" | ", "| ", " |"))
        appendLine("|---|---|---|---|---|")
        rows.forEach { repo ->
            appendLine(
                "| [${repo.fullName}](${repo.url}) | ${Texts.main(repo.main)} | ${prCell(repo)} | " +
                    "${planCell(repo.plan)} | ${repo.waiting} |",
            )
        }

        val attention = rows.filter { it.needsAttention }
        if (attention.isNotEmpty()) {
            appendLine()
            appendLine("## Куда смотреть")
            attention.forEach { repo -> appendRepo(repo, snapshot) }
        }
    }

/** A row worth a section of its own: something red, a pull request, or an unclosed item. */
private val Repo.needsAttention: Boolean
    get() = main == MainStatus.Red || pullRequests.isNotEmpty() || plan.items.isNotEmpty()

private fun StringBuilder.appendRepo(
    repo: Repo,
    snapshot: Snapshot,
) {
    appendLine()
    appendLine("### [${repo.fullName}](${repo.url})")
    appendLine()
    appendLine(
        "${Texts.branch(repo.defaultBranch, repo.main)} · последний push " +
            "${Texts.moment(repo.pushedAt, TimeZone.UTC)} UTC · план: ${planCell(repo.plan)}",
    )
    if (repo.main == MainStatus.Red && repo.failedChecks.isNotEmpty()) {
        appendLine()
        appendLine("${Texts.FAILED_CHECKS}:")
        repo.failedChecks.forEach { appendLine("- [${oneLine(it.name)}](${it.url})") }
    }
    val prs = cardPullRequests(repo)
    if (prs.isNotEmpty()) {
        appendLine()
        appendLine("${Texts.OPEN_PULL_REQUESTS}:")
        prs.forEach { pr ->
            val draft = if (pr.isDraft) " · черновик" else ""
            appendLine(
                "- [#${pr.number} ${oneLine(pr.title)}](${pr.url}) — ${Texts.checks(pr.checks)} · " +
                    "${Texts.author(pr.author)}$draft · ${Texts.age(snapshot.takenAt - pr.createdAt)}",
            )
        }
    }
    val items = cardItems(repo)
    if (items.isNotEmpty()) {
        appendLine()
        appendLine("${Texts.UNCLOSED_ITEMS}:")
        items.forEach { item ->
            val priority = item.priority?.let { " · ${oneLine(it)}" } ?: ""
            appendLine("- [${item.id} ${oneLine(item.title)}](${item.url}) — ${Texts.itemStatus(item.status)}$priority")
        }
    }
}

/** `2`, or `2, 1 падает` when some of them fail. */
private fun prCell(repo: Repo): String {
    val failing = repo.pullRequests.count { it.checks == PrChecks.Failing }
    val count = repo.pullRequests.size.toString()
    return if (failing == 0) count else "$count, ${Texts.failingPullRequests(failing)}"
}

/** The plan as the board's column reads it: `48 из 60 — 80 %`, `план одним файлом`, `бэклога нет`. */
private fun planCell(plan: Plan): String =
    when (plan.form) {
        PlanForm.Flat -> Texts.PLAN_FLAT
        PlanForm.None -> Texts.PLAN_NONE
        PlanForm.Items -> {
            val counts = plan.counts
            val percent = counts?.percent
            when {
                counts == null -> Texts.PLAN_NONE
                percent == null -> Texts.doneOf(counts)
                else -> Texts.planCell(counts, percent)
            }
        }
    }

/** Text from GitHub inside a link or a table: one line, and no character Markdown would take for its own. */
internal fun oneLine(text: String): String =
    buildString {
        text.replace(Regex("\\s+"), " ").trim().forEach { c ->
            if (c in MARKDOWN_SPECIAL) append('\\')
            append(c)
        }
    }

private const val MARKDOWN_SPECIAL: String = "\\[]`*<|"
