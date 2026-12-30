package me.rerere.rikkahub.data.codex

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import me.rerere.common.http.await
import me.rerere.oauth.OAuthHttpClient
import me.rerere.rikkahub.data.ai.account.ChatGPTAuth
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap

/**
 * 一个 provider 条目里的 ChatGPT 账号们。
 *
 * 端口自 rikkahub-agent-pure `data/codex/CodexAccountRepository.kt`（3f34f07）：
 * - `saveLogin` 按 (chatgptAccountId, userId 或 email) 去重，同一账号重复登录不会多一份；
 * - `acquireAccount` 从 `nextAccountIndex` 开始轮询，跳过不可用的账号；
 * - 快到期前 30 秒刷新，401 / invalid_grant 把账号标成 INVALID；
 * - `fetchUsageLocked` 拉 /wham/usage，把用量存到账号上，选择时看它。
 */
class CodexAccountRepository internal constructor(
    private val store: CodexCredentialStore,
    private val client: OkHttpClient,
    private val json: Json,
) {
    private val mutex = Mutex()
    private var state = store.read().let { stored ->
        stored.copy(
            accounts = stored.accounts.map { account ->
                if (
                    account.tokenStatus != CodexTokenStatus.INVALID &&
                    account.expiresAt <= System.currentTimeMillis()
                ) {
                    account.copy(tokenStatus = CodexTokenStatus.EXPIRED)
                } else {
                    account
                }
            }
        )
    }
    private val _accounts = MutableStateFlow(state.accounts)
    val accounts: StateFlow<List<CodexAccount>> = _accounts.asStateFlow()

    suspend fun saveLogin(token: OAuthHttpClient.TokenResponse): CodexAccount = mutex.withLock {
        val identity = parseCodexIdentity(
            idToken = token.idToken ?: error("Missing ID token"),
            json = json,
        )
        val now = System.currentTimeMillis()
        val existing = state.accounts.firstOrNull {
            it.chatgptAccountId == identity.accountId &&
                if (it.userId.isNotBlank() && identity.userId.isNotBlank()) {
                    it.userId == identity.userId
                } else {
                    it.email == identity.email
                }
        }
        val account = CodexAccount(
            id = existing?.id ?: "${identity.userId.ifBlank { identity.email }}:${identity.accountId}",
            userId = identity.userId,
            name = identity.name,
            email = identity.email,
            plan = identity.plan ?: existing?.plan,
            chatgptAccountId = identity.accountId,
            accessToken = token.accessToken,
            refreshToken = token.refreshToken
                ?: existing?.refreshToken
                ?: error("Missing refresh token"),
            expiresAt = now + (token.expiresIn ?: 3600L) * 1000,
            enabled = existing?.enabled ?: true,
            tokenStatus = CodexTokenStatus.AVAILABLE,
            usage = existing?.usage,
        )
        updateState(
            state.copy(
                accounts = state.accounts.filterNot { it.id == account.id } + account
            )
        )
        account
    }

    /**
     * 下一个能用的账号；轮询指针存在 state 里，所以条目之间、重启之后都接着上一个走。
     * 隔离中的账号跳过；全都在隔离时 [selectCodexAccountIndex] 取解禁最早的那个，请求照发。
     */
    suspend fun acquireAccount(): CodexAccount = mutex.withLock {
        if (state.accounts.isEmpty()) error("No Codex account is signed in")
        repeat(state.accounts.size) {
            val index = selectCodexAccountIndex(
                accounts = state.accounts,
                startIndex = state.nextAccountIndex,
            ) ?: error("No available Codex account")
            val candidate = state.accounts[index]
            updateState(state.copy(nextAccountIndex = (index + 1) % state.accounts.size))
            val fresh = runCatching { ensureFreshLocked(candidate) }.getOrNull()
            if (fresh != null) return fresh
        }
        error("No available Codex account")
    }

    /** 把这个账号隔离到 [untilMillis]（429 / 5xx 之后按偏好里的窗口，同 KeyRoulette.quarantine）。 */
    suspend fun quarantine(accountId: String, untilMillis: Long) = mutex.withLock {
        replaceAccount(accountId) { it.copy(quarantinedUntil = untilMillis) }
    }

    suspend fun updateUsage(accountId: String, usage: CodexUsageSnapshot) = mutex.withLock {
        replaceAccount(accountId) { it.copy(usage = usage) }
    }

    suspend fun setEnabled(accountId: String, enabled: Boolean) = mutex.withLock {
        replaceAccount(accountId) { it.copy(enabled = enabled) }
    }

    suspend fun markInvalid(accountId: String) = mutex.withLock {
        replaceAccount(accountId) { it.copy(tokenStatus = CodexTokenStatus.INVALID) }
    }

    /** 清空这个条目的所有账号（退出登录时用）。 */
    suspend fun deleteAll() {
        mutex.withLock {
            // 已经是空仓库就不用写盘：写盘要走 keystore，测试环境里没有
            if (state.accounts.isNotEmpty()) updateState(CodexAccountState())
        }
    }

    suspend fun delete(accountId: String) = mutex.withLock {
        updateState(
            state.copy(
                accounts = state.accounts.filterNot { it.id == accountId },
                nextAccountIndex = 0,
            )
        )
    }

    suspend fun refreshAccount(accountId: String): CodexAccount = mutex.withLock {
        val account = state.accounts.firstOrNull { it.id == accountId }
            ?: error("Codex account not found")
        val fresh = ensureFreshLocked(account)
        fetchUsageLocked(fresh)
    }

    suspend fun refreshAll() {
        accounts.value.forEach { account ->
            // 刷新失败只记日志，不打断其它账号；结果丢弃要写明，编译器才不报未使用的返回值
            runCatching { refreshAccount(account.id) }.let { }
        }
    }

    private suspend fun ensureFreshLocked(
        account: CodexAccount,
        force: Boolean = false,
    ): CodexAccount {
        if (!force && account.expiresAt > System.currentTimeMillis() + REFRESH_MARGIN_MS) {
            return account
        }
        val response = withContext(Dispatchers.IO) {
            val body = FormBody.Builder()
                .add("grant_type", "refresh_token")
                .add("client_id", CODEX_CLIENT_ID)
                .add("refresh_token", account.refreshToken)
                .add("scope", REFRESH_SCOPES)
                .build()
            client.newCall(
                Request.Builder()
                    .url(TOKEN_URL)
                    .post(body)
                    .build()
            ).await()
        }
        val responseBody = response.body.string()
        if (!response.isSuccessful) {
            if (isCodexRefreshAuthenticationFailure(response.code, responseBody, json)) {
                replaceAccount(account.id) { it.copy(tokenStatus = CodexTokenStatus.INVALID) }
            }
            error("Token refresh failed: ${response.code}")
        }
        val token = json.parseToJsonElement(responseBody).jsonObject
        val updated = account.copy(
            accessToken = token["access_token"]?.jsonPrimitive?.contentOrNull
                ?: error("Missing refreshed access token"),
            refreshToken = token["refresh_token"]?.jsonPrimitive?.contentOrNull
                ?: account.refreshToken,
            expiresAt = System.currentTimeMillis() + (
                token["expires_in"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 3600L
                ) * 1000,
            tokenStatus = CodexTokenStatus.AVAILABLE,
        )
        replaceAccount(account.id) { updated }
        return updated
    }

    private suspend fun fetchUsageLocked(account: CodexAccount): CodexAccount {
        val response = withContext(Dispatchers.IO) {
            client.newCall(
                Request.Builder()
                    .url(USAGE_URL)
                    .codexHeaders(account)
                    .get()
                    .build()
            ).await()
        }
        if (!response.isSuccessful) {
            if (response.code == 401) {
                replaceAccount(account.id) { it.copy(tokenStatus = CodexTokenStatus.INVALID) }
            }
            error("Failed to fetch Codex usage: ${response.code}")
        }
        val usage = parseCodexUsage(json.parseToJsonElement(response.body.string()).jsonObject)
        val updated = account.copy(
            tokenStatus = CodexTokenStatus.AVAILABLE,
            usage = usage,
        )
        replaceAccount(account.id) { updated }
        return updated
    }

    private fun Request.Builder.codexHeaders(account: CodexAccount): Request.Builder {
        return addHeader("Authorization", "Bearer ${account.accessToken}")
            .addHeader("ChatGPT-Account-Id", account.chatgptAccountId)
            .addHeader("originator", "codex_cli_rs")
            .addHeader("Accept", "application/json")
    }

    private suspend fun replaceAccount(
        accountId: String,
        transform: (CodexAccount) -> CodexAccount,
    ) {
        updateState(
            state.copy(
                accounts = state.accounts.map {
                    if (it.id == accountId) transform(it) else it
                }
            )
        )
    }

    private suspend fun updateState(newState: CodexAccountState) {
        state = newState
        withContext(Dispatchers.IO) { store.write(newState) }
        _accounts.value = newState.accounts
    }

    companion object {
        private const val TOKEN_URL = "https://auth.openai.com/oauth/token"
        // codex CLI 的公开 client id：这个仓库的刷新走 codex 的 /oauth/token，和 RikkaHub 自己的
        // 注册客户端（ChatGPTRegistration）无关；3.5.0 把 ChatGPTAuth.CLIENT_ID 换成了动态注册
        private const val CODEX_CLIENT_ID = "app_EMoamEEZ73f0CkXaXp7hrann"
        private const val USAGE_URL = "https://chatgpt.com/backend-api/wham/usage"
        private const val REFRESH_SCOPES = "openid profile email"
        private const val REFRESH_MARGIN_MS = 30_000L
    }
}

/**
 * 每个 provider 条目一个账号仓库，同一个条目在进程里只建一次。
 *
 * 端口改的一处：fork 的 store 是按 provider 类型存的（所有 ChatGPT 条目共享一份），
 * 这里按条目 id 分开，一个标签页一份。
 */
class CodexAccountRegistry(
    private val context: Context,
    private val client: OkHttpClient,
    private val json: Json,
) {
    private val repositories = ConcurrentHashMap<String, CodexAccountRepository>()

    fun forEntry(entryId: String): CodexAccountRepository =
        repositories.computeIfAbsent(entryId) {
            CodexAccountRepository(
                store = CodexCredentialStore(context = context, entryId = entryId, json = json),
                client = client,
                json = json,
            )
        }
}

internal fun isCodexRefreshAuthenticationFailure(
    statusCode: Int,
    responseBody: String,
    json: Json,
): Boolean {
    if (statusCode == 401) return true
    if (statusCode != 400) return false
    val errorCode = runCatching {
        json.parseToJsonElement(responseBody).jsonObject["error"]?.jsonPrimitive?.contentOrNull
    }.getOrNull()
    return errorCode == "invalid_grant" || errorCode == "invalid_token"
}

internal fun selectCodexAccountIndex(
    accounts: List<CodexAccount>,
    startIndex: Int,
    nowMillis: Long = System.currentTimeMillis(),
): Int? {
    if (accounts.isEmpty()) return null
    repeat(accounts.size) { offset ->
        val index = (startIndex + offset).mod(accounts.size)
        if (accounts[index].isAvailable(nowMillis)) return index
    }
    // 没有可用账号：如果只是隔离中的，取解禁最早的那个，请求照发（同 KeyRoulette.next）；
    // 关掉 / INVALID / 用量用满的账号不拿来兜底。
    var fallback: Int? = null
    var fallbackUntil = Long.MAX_VALUE
    repeat(accounts.size) { offset ->
        val index = (startIndex + offset).mod(accounts.size)
        val account = accounts[index]
        val until = account.quarantinedUntil
        if (account.isEligible(nowMillis) && until != null && until > nowMillis && until < fallbackUntil) {
            fallback = index
            fallbackUntil = until
        }
    }
    return fallback
}
