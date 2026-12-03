---
id: B-31
title: "plakat-core и toon-core 0.1.0 с Maven Central"
status: done
priority: P2
size: XS
stage: stage-4-daily-use
epic: feature-skins
blocked_by: [B-30]
---

# B-31 — plakat-core и toon-core 0.1.0 с Maven Central

Ради этого доска и строилась ([исследование D4](../research/research-architecture.md)): первый потребитель
китов до Central. 03.12.2026 оба кита вышли на Central — `0.1.0` с тегов `v0.1.0` (plakat-ui `2372f62`,
toon-ui `2a813ff`), по «да» владельца после вердикта [B-20](B-20-two-week-trial-verdict.md).

- **Решение.** `plakat = "0.1.0"`, `toon = "0.1.0"`: доска — первый потребитель, который берёт релиз с
  Central, а не снапшот. Код релизов — те же коммиты, что снапшоты `plakat-core 0.1.0.28` и
  `toon-core 0.1.0.54` (Renovate #62 и #60).
- **Почему руками.** Снапшот `0.1.0.<build>` сортируется выше релиза `0.1.0`, и Renovate его не предложит.
  После релиза головы китов — `0.1.1`, и снапшоты `0.1.1.<build>` снова приходят от Renovate в тот же день
  (правило в `renovate.json`): доска остаётся первым потребителем следующей версии.
- **Не входит.** Ответ на вопрос B-20 про ежедневное использование — он остаётся за владельцем.

- AC: `gradle/libs.versions.toml` держит `0.1.0` обоих китов, и сборка резолвит их с Central; оба гейта
  зелёные; голдены не изменились или перезаписаны и просмотрены; Renovate #60 и #62 закрыты со ссылкой на этот PR.
- Anchors: `gradle/libs.versions.toml`, `renovate.json`
