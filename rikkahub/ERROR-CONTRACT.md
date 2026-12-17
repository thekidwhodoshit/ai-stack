# Error contract — HTTP status on the ai module's failures

Work order for the first step of the provider failover (V2-BACKLOG item 7). The failover
classifier needs to tell 429 from 401 from 403; before this branch the ai module's error
type was a message string with no status code, so the classifier had nothing to read.

**State (2026-12-17):** the conversion is DONE in source and MERGED into `main` — merge
commit `692a425`. The work itself was committed as `6a2a5da` on `feature/error-contract`
(branched from `main` at `dfd3d67`); that branch is retired, the work lives on `main`
now. Nothing here is compile-verified yet: the next dispatched build is the check.

## What the branch does now

- `ai/util/ErrorParser.kt` — `HttpException` carries `statusCode: Int?` (null when no
  response was received). The parent class stays `IllegalStateException` (it was
  `RuntimeException`, and every one of these failure points used to be `error(...)`,
  which is an `IllegalStateException`), so the existing catch sites keep working
  unchanged.
- `ai/util/ErrorParser.kt` — `parseErrorDetail(statusCode: Int? = null)` passes the code
  down through the recursion, so the human-readable detail and the status travel
  together.
- `ai/util/Request.kt` — `fetchBody` throws
  `HttpException("Request to <path> failed: <code> <body>", code)` instead of a bare
  `error(...)`. That is what already covers Grok and the quota-query path: both go
  through `fetchBody`, so they carry the status with no change of their own.
- Every provider site that has an HTTP status now throws `HttpException` with it:
  - `providers/openai/OpenAIProvider.kt` — six non-2xx paths (listModels,
    generateEmbedding, generateImage, editImage, editImageWithInputReferences,
    downloadImageAsBase64).
  - `providers/openai/ChatCompletionsAPI.kt` — the non-streaming failure and the
    stream's `onFailure` body parse.
  - `providers/openai/ResponseAPI.kt` — the non-streaming failure and the stream's
    `onFailure` body parse.
  - `providers/claude/ClaudeProvider.kt` — listModels, the non-streaming failure and the
    stream's `onFailure` body parse.
  - `providers/google/GoogleProvider.kt` — the non-streaming failure and both stream
    failure paths (the parsed `error.message` one and the `Unknown error: <code>` one).
  - `providers/google/InteractionsAPI.kt` — the non-streaming failure and both stream
    failure paths.
  - `providers/google/vertex/ServiceAccountTokenProvider.kt` — the token endpoint's
    non-2xx. This one was an `IllegalStateException` with the code in the message and the
    work order's file list did not name it, but a 401/403 from the token endpoint is
    exactly the credential case the classifier exists for, so it was converted too.

## The rule that was applied

Mechanical, per call site:

- `error("... ${response.code} ...")` →
  `throw HttpException("... ${response.code} ...", response.code)`
- a plain `throw Exception("Failed to get response: ${response.code} ...")` → the same
  `HttpException` form; the status was in the message and was being thrown away.
- `body.parseErrorDetail()` → `body.parseErrorDetail(response.code)` where the response
  is non-null, `response?.code` where the stream's `response` is nullable.
- `error("...")` with no status in it (a parse failure, a missing field) stays as it is —
  there is no status to carry.

## Deliberately not converted

- The four stream decoders (`ResponseApiStreamDecoder`, `ChatCompletionsStreamDecoder`,
  `ClaudeStreamDecoder`, `InteractionsStreamDecoder`) still call `parseErrorDetail()`
  with no status. Their errors arrive as SSE events on a stream that was already
  accepted with 200, so there is no HTTP status to carry — the provider's own error code
  is a string like `server_error`, not a status.
- `GoogleProvider.listModels` returns an empty list on a non-2xx instead of throwing.
  That is the provider's existing behaviour, and changing it would turn a transient
  failure into a broken model list; the contract does not cover it.
- `ChatCompletionsAPI`'s `throw Exception("message is null")` is a parse failure of a
  200 response. No status exists.

## The rule for the consumer

A failure that carries no status means no failover — never a guess. After this branch
that is the four stream decoders and the two parse failures above, and nothing else in
the ai module. A converted site is the only place a 429/401/403 can be told apart from
a 400 or a 500.

## Tooling note

Writing a whole file back through the GitHub write API silently drifts: three files were
rewritten with unintended edits (a dropped `Content-Type` header, a lost recursion in
`removeElements`, a `message = null` argument that does not exist), and the commit's patch
was the only thing that caught them. Read every commit's diff before moving on, and prefer
a patch to a whole-file write for files this long.

The remaining sites were converted in the workspace with exact-string replacements that
refuse to apply unless the old text is found exactly once, so a file that drifted could
not be patched silently. The branch's diff is the evidence.
