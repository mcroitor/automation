# Задача 019. Библиография и внешние ссылки

- **Приоритет:** P0
- **Статус:** DONE
- **Оценка:** 1,5 ч
- **Зависит от:** 018
- **Файлы:** `10_artifactory.md`; `10_artifactory.en.md` — синхронизация в задаче 026

## Цель

Устранить битые и неоформленные источники, чтобы библиография и ссылки в тексте были проверяемыми и соответствовали стилю курса.

## Работы

1. Заменить URL Sonatype в разделе Nexus и в библиографии:
   - было: `https://help.sonatype.com/en/nexus-repository.html` (ведёт на страницу 404);
   - стало: `https://help.sonatype.com/en/sonatype-nexus-repository.html`.
2. Оформить все голые URL в библиографии и в строках «Документация:» как Markdown-ссылки или autolink в угловых скобках; не включать завершающую точку в URL.
3. Привести библиографию к единому стилю курса: сверить с `09_iac.md` и `11_security.md`, выбрать один способ оформления (нумерованный ISO-подобный или список с Markdown-ссылками) и применить его ко всем имеющимся источникам. Последующие задачи могут добавлять источники.
4. Проверить все канонические URL не только по HTTP-статусу, но и по конечному адресу и заголовку страницы. Зафиксировать результат проверки.
5. Сверить источники и цитирование: каждый источник из библиографии должен упоминаться в тексте, а каждая внешняя ссылка из текста — иметь соответствие в библиографии или быть явно пояснена.
6. Не менять английскую версию в этой задаче: её синхронизация входит в 026.

## Критерии приёмки

- [x] URL Sonatype открывает документацию Nexus Repository, а не страницу 404.
- [x] Все канонические URL, имеющиеся на момент приёмки задачи, проверены по конечному адресу и заголовку.
- [x] В библиографии нет голых URL с завершающей точкой; все ссылки кликабельны.
- [x] Оформление библиографии единообразно и согласовано с другими главами курса.
- [x] Все источники цитируются, все значимые внешние ссылки имеют источник.
- [x] Результаты проверки ссылок сохранены в отчёте задачи.

## Проверка ссылок 29.11.2026

Все перечисленные URL возвращают HTTP 200; указаны заголовки и перенаправления:

| Источник | Конечный адрес | Заголовок |
|---|---|---|
| Artifactory | `https://docs.jfrog.com/artifactory/docs/getting-started` | Get Started with Binary Management (DevOps) |
| JFrog CLI | `https://docs.jfrog.com/integrations/docs/jfrog-cli` | JFrog CLI |
| Nexus | `https://help.sonatype.com/en/sonatype-nexus-repository.html` | Sonatype Nexus Repository |
| GitHub Packages | `https://docs.github.com/en/packages` | GitHub Packages documentation |
| Harbor | `https://goharbor.io/docs/2.16.0/` | Harbor v2.16.0 Documentation |
| Distribution | `https://distribution.github.io/distribution/spec/api/` | HTTP API V2 |
| Sigstore | `https://docs.sigstore.dev/` | Overview - Sigstore |
| SLSA | `https://slsa.dev/` | Supply-chain Levels for Software Artifacts |
| NIST | `https://csrc.nist.gov/pubs/sp/800/218/final` | SP 800-218, Secure Software Development Framework |
| OWASP | `https://github.com/OWASP/DevSecOpsGuideline` | OWASP DevSecOps Guideline |

Исходная ссылка с подписью JFrog CLI вела на общий раздел Binary Management; она заменена страницей CLI. Книги упомянуты в разделе лучших практик.
