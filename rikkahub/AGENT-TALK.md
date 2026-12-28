# Cross-assistant talk — design

Design (operator request, 2026-12-27; decisions taken and plan approved 2026-12-27 — §4,
§5; not built yet — building starts when the operator says go, slice 1 first). Everything
under "verified" was read from the source at `main` (`92b4a3b`); the rest is proposal.
Tracker entry: `V2-BACKLOG.md` item 11.

## 1. The two features

1. **Talk inside a conversation — the main assistant and its sub-assistants.**
   Today a dispatched sub runs sealed: brief in, one report out, nothing in between
   (`SUBAGENTS.md` §5, "Execution facts"). If it gets stuck you wait for its step budget to
   run out and the chat shows nothing but a running tool call. With talk a sub becomes a
   named agent that can message the assistant mid-run — a question, a blocker, a status —
   and the assistant answers (or asks the user, then answers); the sub continues with the
   answer. The assistant can also message a running or waiting sub, sub ↔ sub goes through
   the same mailbox, and a finished sub can be woken by a message.
2. **Talk across sessions — separate conversations.**
   Conversations can discover each other and pass short text messages: `list_agents` shows
   the reachable peers, `send_message` to one arrives in that conversation like a user-side
   message, and that assistant can answer back.

Claude Code's three mechanisms map on as: named-subagent SendMessage = the sub ↔ assistant
side of 1; agent teams = 1 extended to sub ↔ sub (a shared task list is not in this draft);
cross-session messaging = 2.

## 2. What the code already has (verified at `92b4a3b`)

"A message arrives in a conversation like the user's" is an existing pipe:

- `ChatService.postNotice(conversationId, key, notice)` (`ChatService.kt:503`) — "放入一条
  运行时通知，例如后台命令结束。正在生成时这一轮在下一步请求模型前取走；空闲时主动开一轮，
  不用等用户再发消息".
  - Mid-turn: `ChatRequestFactory.createAgent` wires `AgentHooks.pendingParts()` to
    `session.inbox::takeNotices`; `AgentLoop.appendPendingParts()` appends the parts before
    the next model step when the last part is an executed tool or a Notice; `expandNotices()`
    (`ai/.../agent/Notices.kt`) splits each Notice into a synthetic user message —
    `[Tool, Notice, Text]` becomes assistant(tool_use) → user(tool_result) → user(notice) →
    assistant(text).
  - Idle: `dispatchInbox` → `sendQueuedNotices` stores the notices as a user node
    (`isNoticeOnly`) and runs `runTurn` — a turn opens with no user message; skipped while
    the conversation is awaiting tool approval.
  - `ConversationInbox.takeNotices()` is not blocked by an inbox pause.
- `UIMessagePart.Notice(title, text)`: `title` is the UI label, `text` is what the model
  reads. A notice-only user node renders as the notice card (`ChatMessageNotices`), not a
  user bubble; a notice taken mid-turn renders as a notice step inside the thinking block
  (`ChatMessageNoticeStep`).
- `BackgroundShellManager` is the detached-task template: task id, `postNotice` under key
  `background_shell:<id>` on exit, output/kill tools, its own foreground service, killed
  when its conversation is deleted. `ChatGenerationForegroundService.acquire/release` keeps
  the process in the foreground while generations are active.
- `ConversationSessionManager`: one `generationJob` per conversation; `canStartNextTurn` =
  no job and not awaiting approval; every conversation can hold its own session and turn.
- Sub-agents: `SubAgentProfile` (global library, toggled per assistant by
  `Assistant.subAgentIds`); the child pool, worker model, fallbacks and auto-approve are
  built per dispatch in `SubAgentTools.kt` (`createSubAgentDispatchTool`); depth 1; the
  auto-approved child runs `runAgent(...)`; the transcript is parked to
  `/tool_outputs/subagent-<uuid>.md` at the end.

**What blocks the talk today:** `dispatch_subagent` is a synchronous tool call.
`SubAgentTools.kt`'s `execute` runs the child's `runAgent(...)` loop to completion inside
the parent's tool call, and `AgentLoop.executeTools()` runs tools one at a time, suspended
in the tool for the whole child run. While a sub runs, the parent's loop cannot take a
notice (its next `pendingParts()` is after the tool returns) and the conversation cannot
start a new turn (`canStartNextTurn` needs the job free). A sub's message has nowhere to
arrive.

## 3. Design: named agents with mailboxes, carried by the notice pipe

A sub becomes a named, independently running agent with an inbox and an outbox. A message to
a conversation is a Notice in its inbox (the path §2 describes — what a user message and a
background-shell notice already take); a message to a sub is a Notice in that sub's inbox,
taken at its next step (or right away while it waits for an answer).

### 3.1 Dispatch stops blocking

`dispatch_subagent` keeps its inputs and builds the child exactly as today, but registers a
run and returns instead of running the child in the call:

    [sub-agent <name> started, task=<id>, worker=<model>] [transcript: /tool_outputs/subagent-<id>.md]

The child runs in app scope under a foreground hold (`ChatGenerationForegroundService`
acquire with its own generation id, or a sibling service), with the same retry/failover
wrapper as today. On finish it posts its report to the parent conversation as a Notice
(key `subagent:<runId>`, title `sub-agent <name> · <reason>`, text = report + transcript
path) — the same shape a background shell uses on exit.

`wait_subagent(task|name, timeoutMillis)` is the blocking rendezvous for callers that want
the old shape: it suspends until the named sub posts a message or finishes and returns that
text as the tool result (a message consumed by a waiting `wait_subagent` is not posted
again). Without it the parent stays free; the same text arrives as a Notice at its next
step or opens a new turn.

### 3.2 Registry, names, tools

A per-conversation agent registry (in memory, like `BackgroundShellManager`'s task map — a
new `SubAgentRunManager` in `service/`) holds each run: `taskId`, `name` (from the profile;
`-2`, `-3` on collision), `status` (running / waiting / finished / failed / stopped), the
child's `messages` (so it can be resumed), its inbox and its transcript path.

| Tool | Who | What |
| --- | --- | --- |
| `send_message(to, message)` | main assistant, every sub | Text to another agent: `parent` (a sub), a sub's name or task id in this conversation, or — main assistant only — another conversation (`@title` or id). |
| `list_agents()` | main assistant | Reachable targets: this conversation, its sub runs (name, status), other conversations (title, short id, generating or idle). |
| `wait_subagent(task\|name, timeoutMillis)` | main assistant | Suspend until the sub's next message or its report; return that text. |
| `stop_subagent(task\|name)` | main assistant | Cancel the run. |
| `ask_parent(question)` | sub | Send to the parent and suspend until a reply arrives (bounded wait; a timeout returns "no answer yet — continue without it or stop"). |

### 3.3 Delivery rules

- **Sub → main assistant:** `ChatService.postNotice(parentId, key, Notice(title = "<name>
  says", text = "<name> (sub-agent) says: … — answer with send_message(to=\"<name>\",
  …)"))`. Running turn → taken at the next step; idle → `sendQueuedNotices` opens a turn;
  awaiting approval → queued until approval resolves. The user sees a notice card.
- **Main → sub:** into the sub's inbox; the child's `AgentHooks.pendingParts()` supplies it
  as a Notice at its next model step; a sub suspended in `ask_parent` gets it as that
  tool's return value; a finished sub is re-entered on its saved messages with the message
  appended (resume).
- **Sub ↔ sub:** the same inbox delivery between two runs of the same conversation.
- **Session → session:** `send_message` to a conversation posts a Notice there ("message
  from conversation <title> (<id>) — answer with send_message(to=\"<sender>\", …)"); the
  receiving assistant answers by calling `send_message` back. Inbound can be refused per
  conversation (a setting), and the message metadata can carry a hop counter for loop
  protection.

### 3.4 Lifecycle, stop, cost

- A sub is its own run, not part of the parent's turn: cancelling the assistant's turn does
  not cancel it; `stop_subagent`, deleting the conversation and inbound refusal are the
  stops (open decision 6).
- A finished sub is resumed by a message while the process lives; after a process death the
  registry is empty and a message to a dead run fails with "no longer running" (the
  transcript file stays as the record). Persisting run state across restarts is a follow-up.
- Cost: every message re-sends the receiver's context; a Notice to the parent stays in the
  parent's history. The "bulk never enters the parent" rule is relaxed by design — the
  parent sees what the sub sends it, not the sub's tool traffic. Return shapes still shape
  the final report.

### 3.5 UI

v1 reuses what exists: the notice card for a notice that opened a turn, the notice step
inside the thinking block for one taken mid-turn, the tool cards for the new tools. No new
screen. Later: a sub-run view (live transcript, stop button, message box), like the
background shell task panel.

### 3.6 The smaller alternative kept in mind

Keep dispatch blocking; let a sub's `send_message(to="parent")` end the tool call early
with the message as its result and a `resume_subagent(task, reply)` to continue the child.
Cheaper (no background lifetime, no registry lifetime question) but the parent is blocked
while the sub works and the sub cannot receive a message mid-step; the async design
subsumes it through `wait_subagent`.

## 4. Decisions (operator, 2026-12-27)

1. The two features as stated in §1 — **yes**.
2. **Async dispatch is the default**: the assistant keeps going after dispatching and can
   come back to the sub later. (`wait_subagent` as the blocking rendezvous stays in the
   plan for when the assistant wants the old shape.)
3. **Yes** — a sub message to an idle conversation opens a new turn by itself. Plain
   version: if the assistant has already finished its turn when the sub's message arrives,
   the app starts a new assistant turn on that message without the user sending anything —
   the same thing that happens today when a background shell command finishes. If the
   assistant is mid-turn, the message is read at its next model step.
4. **The user cannot talk to a sub yet.** The assistant is the only counterparty; a sub
   run is not a chat the user types into.
5. **Cross-session is open by default** — all conversations on this device, across chats
   and across assistants (a conversation bound to any Assistant profile is reachable).
6. **Stopping the assistant's generation does not stop its subs** — they finish on their
   own. The sub does not "reply" as a synchronous tool result the way it does now; its
   output reaches the assistant as a message it reads (the finish report is a notice like
   any other message).
7. **Simple to complex, sub-assistants first** — the slice order in §5.

## 5. Slices (simple → complex; sub-assistants first)

One change per build, each slice shippable on its own.

1. **Async dispatch + report as a notice.** Move the child's `runAgent` loop out of the
   tool call into a per-conversation run registry (a `SubAgentRunManager` in `service/`,
   modelled on `BackgroundShellManager`: task id, status, app-scope job, foreground hold
   via `ChatGenerationForegroundService`). `dispatch_subagent` keeps its validation and
   pool building, registers the run and returns `[sub-agent <name> started, task=<id>,
   worker=<model>] [transcript: …]`. On finish the transcript is parked and the report is
   posted with `ChatService.postNotice(parentId, "subagent:<taskId>", Notice(title =
   "sub-agent <name> finished (<reason>)", text = the done header + report))` — the text
   is the current tool output's body. Nothing new for the child; no new tools yet.
2. **`send_message` in both directions within a conversation.** Names come from the
   profile (`-2` on collision). A sub gets `send_message(to="parent", message)`: it posts
   a Notice into the parent conversation (title `<name> says`, text carries the reply
   address). The main assistant gets `send_message(to, message)` where `to` is a sub's
   name or task id in this conversation: the message lands in that run's inbox and the
   child's `AgentHooks.pendingParts()` supplies it as a Notice at its next model step.
3. **`ask_parent(question)`** — the sub variant that suspends until a reply arrives
   (bounded wait; on timeout it returns "no answer yet" and the sub decides).
4. **Resume a finished sub by a message.** The registry keeps the child's messages; a
   `send_message` to a finished name re-enters `runAgent` on those messages with the
   message appended (the run is running again, same name).
5. **`wait_subagent`, `stop_subagent`, `list_agents`.** Blocking rendezvous until the
   sub's next message or report (a message consumed there is not posted again); cancel a
   run; list this conversation's runs with status.
6. **Sub ↔ sub.** The same inbox delivery between two runs of one conversation.
7. **Cross-session.** `list_agents` adds the other conversations (title, short id,
   generating/idle); `send_message` to a conversation (`@title` or id) posts a Notice
   there with the sender's address; the receiving assistant answers with `send_message`
   back. Open by default across chats and assistants; hop counter in the message metadata
   for loop protection.

Not in this plan: user ↔ sub talk (decision 4), a shared task list / agent teams, run
state persisted across process death (the transcript file is the record), and the sub-run
view UI (live transcript, stop button, message box).
