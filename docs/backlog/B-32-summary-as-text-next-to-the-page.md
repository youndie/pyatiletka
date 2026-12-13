---
id: B-32
title: "Сводка текстом рядом со страницей: summary.md"
status: done
priority: P2
size: S
stage: stage-4-daily-use
epic: feature-refresh
blocked_by: []
---

# B-32 — Сводка текстом рядом со страницей: summary.md

Страница — wasm с WebGL2: обычный `GET https://youndie.github.io/pyatiletka/` отдаёт пустой
`index.html` с заголовком «Пятилетка», а браузер без WebGL2 показывает только «This application
requires WebGL2». Картину портфеля без WebGL видно только в `snapshot.json`, а там сырые данные: ни
сводки, ни порядка доски, ни выполнения в процентах — правила `core` в файле не применены. Ассистент
владельца, скрипт или браузер без WebGL читать доску не могут.

- **Решение и причина.** Тот же ежечасный прогон `snapshot` пишет рядом со снимком `summary.md` —
  доску текстом: сводка, таблица всех репозиториев в порядке доски, разделы по тем, где красный main,
  есть PR или незакрытые пункты. Текст строит `core` (`summaryMarkdown`) из того же `Snapshot` теми же
  правилами (`summarize`, `boardOrder`, `cardPullRequests`, `cardItems`) и словами `Texts`, поэтому
  страница и текст не расходятся. Markdown, а не HTML: читается и человеком, и машиной, GitHub Pages
  отдаёт его как есть.
- **Отброшено: `summary.json`.** Машиночитаемый снимок уже опубликован — `snapshot.json` рядом со
  страницей; второй JSON с той же информацией был бы вторым контрактом без нового содержания.
- **Отброшено: собирать текст в workflow страницы.** Страница собирается на push, а снимок — раз в
  час; текст, собранный со страницей, отставал бы от снимка на часы.
- Времена — UTC: у файла нет зрителя, чей пояс брать. Текст GitHub (заголовки PR и пунктов, имена
  проверок) сведён в одну строку, символы разметки экранированы.
- Не входит: перевод, другие форматы, изменения страницы.

- AC: после прогона `snapshot` по адресу `https://youndie.github.io/pyatiletka/summary.md` лежит
  текст того же снимка, что `snapshot.json`; workflow страницы его не стирает.
- AC: тесты `SummaryMarkdownTest` на примерных данных (сводка, порядок таблицы, раздел красного
  репозитория, тихие без раздела, экранирование) и `CollectorTest.theCliWritesTheSummaryNextToTheSnapshot`.
- Якоря: `core/src/commonMain/kotlin/io/github/youndie/pyatiletka/core/SummaryMarkdown.kt`,
  `collector/src/main/kotlin/io/github/youndie/pyatiletka/collector/Main.kt`,
  `.github/workflows/snapshot.yaml`, `.github/scripts/publish-to-pages.sh`.

## Итог (13.12.2026)

- `summaryMarkdown(snapshot)` в `core`, CLI `collector … --summary <file>` пишет его после того, как
  снимок записан и прочитан обратно.
- `publish-to-pages.sh snapshot <file> [<summary>]` кладёт оба файла; режим `page` сохраняет оба
  (`snapshot.json` и `summary.md`), как раньше сохранял один. Проверено на голом репозитории:
  страница, снимок с текстом, снова страница — в ветке оба файла, страница свежая.
- Тесты `core` (все, с новым `SummaryMarkdownTest`) прогнаны в отдельной JVM-сборке исходников модуля:
  у облачной сессии нет доступа к `reposilite.kotlin.website`, и сборка проекта с sborka там не
  поднимается. Полный `./gradlew check` — в CI пулл-реквеста. Текст на живом снимке из `gh-pages`
  (46 репозиториев) — около 25 КБ.
