# Cross-assistant talk — design

Draft for operator decisions (operator request, 2026-12-27). Everything under "verified" was
read from the source at `main` (`92b4a3b`); the rest is proposal. Tracker entry:
`V2-BACKLOG.md` item 11.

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

## 4. Decisions (operator)

1. The two features as stated in §1 — right?
2. Dispatch async by default (report arrives as a notice; `wait_subagent` for the blocking
   shape), or blocking by default with an async flag? Recommendation: async default +
   `wait_subagent`.
3. An idle parent conversation: a sub message opens a new turn automatically (that is what
   `postNotice` does today for background shells) — yes?
4. Can the user talk to a sub directly in v1, or is the assistant the only counterparty?
5. Cross-session: who is reachable (all conversations, recent only, opt-in per
   conversation), inbound default on or off, approval for a first message?
6. Does stopping the assistant's generation stop its running subs?
7. Slices: (a) registry + async dispatch + mailboxes + `send_message` / `list_agents` /
   `wait_subagent` / `stop_subagent` + notice delivery + resume-of-finished; (b) `ask_parent`
   wait; (c) sub ↔ sub; (d) cross-session.
