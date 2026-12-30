# rikkahub — the AIStack app tree

This is the vendored source of [RikkaHub](https://github.com/rikkahub/rikkahub) 3.5.1
(AGPL-3.0, by re-ovo and contributors), merged as a subtree on 2026-12-14 (synced to 3.4.1 on 2026-12-21, to 3.5.0 on 2026-12-29, to 3.5.1 on 2026-12-30), with
AIStack's changes committed directly on top. What is on `main` is what ships — the
old patch-script era is over.

## What the changes do

- **Sub Assistants** (the main addition): a global library of sub-assistant
  definitions — worker model, thinking level, step budget, return shape, prompt,
  sub-agent-only MCP servers, web search, workspaces, auto-approve — dispatched by
  the main model through `dispatch_subagent`. One job runs in a fresh child context;
  its tool results never enter the parent conversation, only the shaped report
  returns. The return shape doubles as the dispatch's read/write declaration:
  reading shapes (`answer`/`verbatim`/`full`) strip the workspace write tools; only
  an explicit `write` keeps them.
  - Library + hub: `app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/`
  - Dispatch tool + child pools: `app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt`
- **App lock and Settings lock**: the device's own credential gates the app after a
  cooldown and gates Settings on entry; a failed gate never re-arms the clock.
  `app/src/main/java/me/rerere/rikkahub/ui/AppLock.kt`
- **Multi-workspace grants** at both levels of the agent hierarchy: the main assistant
  binds its workspaces through upstream's model (`workspaceId` + `extraWorkspaceIds`,
  tools take a `workspace` label parameter since 3.5.0), sub-agents through
  `SubAgentProfile.workspaceIds` (their tools carry the same `workspace` parameter per
  dispatch).
- **Sub-agent-only MCP servers**: servers the main model never sees, grantable only
  through a dispatch.
- **Child output truncation**: tool results over 32KB park under `/tool_outputs`
  with a 4KB preview, armed when the child has a shell tool to read the spill files.
- **In-app updater (GitHub Releases)**: upstream's `UpdateChecker` / `UpdateCard` flow,
  fed from this repo's `releases/latest` instead of the author's server — tag
  `aistack/<versionCode>` vs `BuildConfig.VERSION_CODE`, card in the drawer and the
  profile page; the APK downloads to `cacheDir/updates/` with in-card progress and an
  Install row that opens the system installer, and is dropped once the version is in.
  Play flavor stays off.
- Package `dev.aistack`, launcher label `AIStack`: installs alongside the official
  RikkaHub app.

## Planned changes

- Remove the dead inline editor left in
  `app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt`
  (superseded by the detail hub).
- Rename the per-assistant toggle page to Sub Assistants.
- Performance pass — measure first, then optimize what the numbers name.
- Deprecation cleanup — the build warnings name the offenders (Slider/ListItem
  overloads, `BasicTextField` → `TextFieldState`, `VisualTransformation`,
  `LocalClipboardManager`, `rememberModalBottomSheetState`, unused `runCatching`
  returns).
- RAG collections (deferred by the operator — design in `V2-BACKLOG.md` item 3).

The design record for the sub-agent line is [SUBAGENTS.md](SUBAGENTS.md); the
agreed-but-not-built list is [V2-BACKLOG.md](V2-BACKLOG.md).
