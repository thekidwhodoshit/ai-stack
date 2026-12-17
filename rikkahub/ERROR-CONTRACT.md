# Error contract — HTTP status on the ai module's failures

Work order for the first step of the provider failover (V2-BACKLOG item 7). The failover
classifier needs to tell 429 from 401 from 403; today the ai module's error type is a
message string with no status code, so the classifier has nothing to read.

**State (2026-12-17):** IN FLIGHT on the branch `feature/error-contract` (branched from
`main` at `dfd3d67`). NOT merged — the provider call sites are still being converted, and
until a site is converted its failures carry no status.

## What the branch already does

- `ai/util/ErrorParser.kt` — `HttpException` carries `statusCode: Int?` (null when no
  response was received). The parent class stays `IllegalStateException` (it was
  `RuntimeException`, and every one of these failure points used to be `error(...)`, which
  is an `IllegalStateException`), so the existing catch sites keep working unchanged.
- `ai/util/ErrorParser.kt` — `parseErrorDetail(statusCode: Int? = null)` passes the code
  down through the recursion, so the human-readable detail and the status travel together.
- `ai/util/Request.kt` — `fetchBody` throws
  `HttpException("Request to <path> failed: <code> <body>", code)` instead of a bare
  `error(...)`.
- `ai/provider/providers/openai/OpenAIProvider.kt` — its six non-2xx paths (listModels,
  generateEmbedding, generateImage, editImage, editImageWithInputReferences,
  downloadImageAsBase64) throw `HttpException` with the code.

## The rule for the rest

Mechanical, per call site:

- `error("... ${response.code} ...")` →
  `throw HttpException("... ${response.code} ...", response.code)`
- `body.parseErrorDetail()` → `body.parseErrorDetail(response.code)`
- `error("...")` with no status in it (a parse failure, a missing field) stays as it is —
  there is no status to carry.

Grep the ai module for `error(` and `parseErrorDetail(`; the sites that matter are in:

- `providers/openai/ChatCompletionsAPI.kt` — the OpenAI-compatible chat path
- `providers/openai/ResponseAPI.kt` — the Responses API path (also used by ChatGPT's
  Codex backend)
- `providers/claude/ClaudeProvider.kt`
- `providers/google/GoogleProvider.kt` and `providers/google/InteractionsAPI.kt`
- `providers/grok/GrokProvider.kt`
- `util/QuotaQueryRunner.kt` — the quota query path

## The rule for the consumer

Until a site is converted, its failures carry no status. The classifier must therefore
treat a missing status as "no failover" — never as a guess. A converted site is the only
place a 429/401/403 can be told apart from a 400 or a 500.

## Tooling note

Writing a whole file back through the GitHub write API silently drifts: three files were
rewritten with unintended edits (a dropped `Content-Type` header, a lost recursion in
`removeElements`, a `message = null` argument that does not exist), and the commit's patch
was the only thing that caught them. Read every commit's diff before moving on, and prefer
a patch to a whole-file write for files this long.
