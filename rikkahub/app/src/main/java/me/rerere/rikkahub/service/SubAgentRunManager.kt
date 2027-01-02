package me.rerere.rikkahub.service

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.uuid.Uuid

private const val TAG = "SubAgentRunManager"

/**
 * What a child run carried home. The transcript is already parked when this exists; a run
 * that failed before parking produces no transcript and a FAILED record instead.
 */
data class SubAgentOutcome(
    val reason: String,
    val steps: Int,
    val workerName: String,
    val reportText: String,
    val transcriptPath: String,
)

enum class SubAgentRunStatus { RUNNING, FINISHED, FAILED, STOPPED }

/** A posted finish/failure report, shaped for [ChatService.postNotice]. */
data class SubAgentFinishEvent(
    val conversationId: Uuid,
    val key: String,
    val title: String,
    val text: String,
)

/**
 * The process-lifetime foreground hold for sub runs. Production wires
 * [ChatGenerationForegroundService] (a sub run IS a generation running detached from its
 * conversation's session job); tests use [SubAgentForeground.NONE].
 */
interface SubAgentForeground {
    fun acquire(taskId: String, conversationId: Uuid)
    fun release(taskId: String)

    companion object {
        val NONE = object : SubAgentForeground {
            override fun acquire(taskId: String, conversationId: Uuid) = Unit
            override fun release(taskId: String) = Unit
        }
    }
}

/**
 * One detached sub-agent run: the record the registry keeps while the process lives. Not
 * persisted - after a process death the registry is empty and a message to a dead run fails;
 * the transcript file is the record (AGENT-TALK 3.4).
 */
class SubAgentRun(
    val id: String,
    val conversationId: Uuid,
    val name: String,
    val workerName: String,
    val transcriptPath: String,
    val startedAtMillis: Long,
) {
    /** A short display form of [id], used in tool output where the full uuid is noise. */
    val shortId: String = id.take(8)

    private val _status = MutableStateFlow(SubAgentRunStatus.RUNNING)
    val status: StateFlow<SubAgentRunStatus> = _status.asStateFlow()

    internal fun updateStatus(status: SubAgentRunStatus) {
        _status.value = status
    }
}

/**
 * Per-conversation registry of detached sub-agent runs (AGENT-TALK 3.1/3.2, slice 1).
 *
 * `dispatch_subagent` hands [start] a `run` lambda that executes the child's whole agent loop
 * (the same request, retry and failover wrapper the synchronous dispatch used) in app scope;
 * the manager owns the run record, the foreground hold and the finish report, which it emits
 * on [finishEvents] for [ChatService] to post into the parent conversation as a Notice -
 * running turn: taken at the next step; idle: the inbox opens a new turn (decision 3).
 *
 * Degrade rule: a failing child run becomes a "failed" notice, never a crash; a cancelled run
 * ([stopAll] - conversation deletion) becomes STOPPED and posts nothing. The registry is in
 * memory; the transcript file is the durable record.
 */
class SubAgentRunManager(
    private val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val foreground: SubAgentForeground = SubAgentForeground.NONE,
) {
    private class Entry(
        val record: SubAgentRun,
        val job: Job,
    )

    private val entries = ConcurrentHashMap<String, Entry>()
    private val nameMutex = Any()
    private val _finishEvents = MutableSharedFlow<SubAgentFinishEvent>(extraBufferCapacity = 64)
    val finishEvents: SharedFlow<SubAgentFinishEvent> = _finishEvents.asSharedFlow()

    fun runsOf(conversationId: Uuid): List<SubAgentRun> =
        entries.values.map { it.record }
            .filter { it.conversationId == conversationId }
            .sortedBy { it.startedAtMillis }

    fun runningCountOf(conversationId: Uuid): Int =
        entries.values.count {
            it.record.conversationId == conversationId &&
                it.record.status.value == SubAgentRunStatus.RUNNING
        }

    /**
     * Registers and launches a detached child run. [run] is the child's whole agent loop; the
     * transcript it parks has the name the caller picked ([transcriptPath] is announced in the
     * dispatch tool's started line, before any of it exists).
     */
    fun start(
        conversationId: Uuid,
        profileName: String,
        workerLabel: String,
        transcriptPath: String,
        run: suspend () -> SubAgentOutcome,
    ): SubAgentRun {
        val id = Uuid.random().toString()
        val name = uniqueName(conversationId, profileName)
        val record = SubAgentRun(
            id = id,
            conversationId = conversationId,
            name = name,
            workerName = workerLabel,
            transcriptPath = transcriptPath,
            startedAtMillis = System.currentTimeMillis(),
        )
        val job = appScope.launch {
            foreground.acquire(id, conversationId)
            try {
                val outcome = try {
                    run()
                } catch (e: CancellationException) {
                    record.updateStatus(SubAgentRunStatus.STOPPED)
                    Log.i(TAG, "stopped: $id name=$name")
                    throw e
                } catch (e: Throwable) {
                    record.updateStatus(SubAgentRunStatus.FAILED)
                    val text = buildString {
                        appendLine("[sub-agent failed: worker=$workerLabel]")
                        appendLine("[transcript: not written - the run did not finish]")
                        appendLine()
                        append(e.javaClass.simpleName)
                        append(": ")
                        append(e.message.orEmpty().ifBlank { "(no message)" })
                    }
                    postFinishEvent(
                        conversationId = conversationId,
                        key = noticeKey(id),
                        title = "sub-agent $name failed",
                        text = text,
                    )
                    Log.w(TAG, "failed: $id name=$name (${e.javaClass.simpleName}: ${e.message})")
                    return@launch
                }
                record.updateStatus(SubAgentRunStatus.FINISHED)
                val body = buildString {
                    appendLine("[sub-agent finished: ${outcome.reason}, steps=${outcome.steps}, worker=${outcome.workerName}]")
                    appendLine("[full transcript: ${outcome.transcriptPath}]")
                    appendLine()
                    append(outcome.reportText)
                }
                postFinishEvent(
                    conversationId = conversationId,
                    key = noticeKey(id),
                    title = "sub-agent $name finished (${outcome.reason})",
                    text = body,
                )
                Log.i(
                    TAG,
                    "finished: $id name=$name reason=${outcome.reason} steps=${outcome.steps} " +
                        "report=${outcome.reportText.length} chars",
                )
            } finally {
                foreground.release(id)
            }
        }
        entries[id] = Entry(record, job)
        Log.i(TAG, "start: $id name=$name worker=$workerLabel conversation=$conversationId")
        return record
    }

    /** Conversation deletion: runs are their own runs, but they die with their conversation (3.4). */
    fun stopAll(conversationId: Uuid) {
        entries.values
            .filter { it.record.conversationId == conversationId && it.job.isActive }
            .forEach { entry ->
                Log.i(TAG, "stopAll: cancelling ${entry.record.id}")
                entry.job.cancel()
            }
    }

    private fun postFinishEvent(conversationId: Uuid, key: String, title: String, text: String) {
        if (!_finishEvents.tryEmit(SubAgentFinishEvent(conversationId, key, title, text))) {
            Log.w(TAG, "finish event dropped (buffer full): $key")
        }
    }

    /** `profile` name per slice 1; `-2`, `-3` on collisions within the conversation (3.2). */
    private fun uniqueName(conversationId: Uuid, requested: String): String {
        val base = requested.ifBlank { "sub-agent" }
        synchronized(nameMutex) {
            val taken = entries.values.map { it.record }
                .filter { it.conversationId == conversationId }
                .mapTo(HashSet()) { it.name }
            if (base !in taken) return base
            var n = 2
            while ("$base-$n" in taken) n++
            return "$base-$n"
        }
    }

    companion object {
        const val NOTICE_KEY_PREFIX = "subagent:"

        fun noticeKey(taskId: String): String = "$NOTICE_KEY_PREFIX$taskId"
    }
}
