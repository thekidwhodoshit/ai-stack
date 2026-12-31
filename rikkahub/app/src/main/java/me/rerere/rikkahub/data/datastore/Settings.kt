package me.rerere.rikkahub.data.datastore

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import me.rerere.ai.core.ReasoningLevel
import me.rerere.ai.provider.ChatGPTRegistration
import me.rerere.ai.provider.ProviderSetting
import me.rerere.asr.ASRProviderSetting
import me.rerere.mediagen.provider.MediaGenerationProviderSetting
import me.rerere.rikkahub.data.ai.mcp.McpServerConfig
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_OCR_PROMPT
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_SUGGESTION_PROMPT
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_TITLE_PROMPT
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_TRANSLATION_PROMPT
import me.rerere.rikkahub.data.model.Assistant
import me.rerere.rikkahub.data.model.Avatar
import me.rerere.rikkahub.data.model.Lorebook
import me.rerere.rikkahub.data.model.PromptInjection
import me.rerere.rikkahub.data.model.QuickMessage
import me.rerere.rikkahub.data.model.SubAgentProfile
import me.rerere.rikkahub.data.model.Tag
import me.rerere.rikkahub.data.sync.s3.S3Config
import me.rerere.rikkahub.ui.theme.CustomTheme
import me.rerere.rikkahub.ui.theme.PresetThemes
import me.rerere.search.SearchCommonOptions
import me.rerere.search.SearchServiceOptions
import me.rerere.tts.provider.TTSProviderSetting
import kotlin.uuid.Uuid

@Serializable
data class Settings(
    @Transient
    val init: Boolean = false,
    val dynamicColor: Boolean = true,
    val themeId: String = PresetThemes[0].id,
    val customThemes: List<CustomTheme> = emptyList(),
    val developerMode: Boolean = false,
    val displaySetting: DisplaySetting = DisplaySetting(),
    val networkSetting: NetworkSetting = NetworkSetting(),
    val favoriteModels: List<Uuid> = emptyList(),
    val chatModelId: Uuid = Uuid.random(),
    val fastModelId: Uuid = Uuid.random(),
    val fastModelReasoningLevel: ReasoningLevel = ReasoningLevel.AUTO,
    // 记忆整理用的模型，没设置时用快速模型
    val memoryModelId: Uuid? = null,
    val memoryModelReasoningLevel: ReasoningLevel = ReasoningLevel.AUTO,
    val imageGenerationModelId: Uuid = Uuid.random(),
    val enableAutoTitle: Boolean = true,
    val enableToolAutoApproval: Boolean = true, // 需要审批的工具调用先由快速模型审核, 放行的直接执行
    val titlePrompt: String = DEFAULT_TITLE_PROMPT,
    val translateModeId: Uuid = Uuid.random(),
    val translatePrompt: String = DEFAULT_TRANSLATION_PROMPT,
    val translateThinkingBudget: Int = 0,
    // 翻译页的目标语言，存 BCP 47 语言标签
    val translateTargetLanguage: String = "zh-CN",
    val enableSuggestion: Boolean = true,
    val suggestionPrompt: String = DEFAULT_SUGGESTION_PROMPT,
    // 回复结束后上下文占用达到聊天模型上下文窗口的 autoCompressThreshold 时自动压缩历史
    val enableAutoCompress: Boolean = true,
    val autoCompressThreshold: Float = 0.8f,
    val ocrModelId: Uuid = Uuid.random(),
    val ocrPrompt: String = DEFAULT_OCR_PROMPT,
    val assistantId: Uuid = DEFAULT_ASSISTANT_ID,
    val providers: List<ProviderSetting> = DEFAULT_PROVIDERS,
    // 这台设备用过的 ChatGPT 客户端注册，最近用的在最后。不跟着提供商删除，否则重新添加后又要注册一个
    val chatGPTRegistrations: List<ChatGPTRegistration> = emptyList(),
    val assistants: List<Assistant> = DEFAULT_ASSISTANTS,
    val assistantTags: List<Tag> = emptyList(),
    val searchServices: List<SearchServiceOptions> = listOf(SearchServiceOptions.DEFAULT),
    val searchCommonOptions: SearchCommonOptions = SearchCommonOptions(),
    val searchServiceSelected: Int = 0,
    val mcpServers: List<McpServerConfig> = emptyList(),
    // compat: sub-agent library (apply-compat.sh edit 6c) - defined once here,
    // toggled per assistant (Assistant.subAgentIds)
    val subAgents: List<SubAgentProfile> = emptyList(),
    val webDavConfig: WebDavConfig = WebDavConfig(),
    val s3Config: S3Config = S3Config(),
    // RemoteFileStore 上传临时素材用的桶，和备份的 s3Config 互不影响；items 字段在这里不使用
    val uploadS3Config: S3Config = S3Config(),
    val mediaGenerationProviders: List<MediaGenerationProviderSetting> = emptyList(),
    val ttsProviders: List<TTSProviderSetting> = DEFAULT_TTS_PROVIDERS,
    val selectedTTSProviderId: Uuid = DEFAULT_SYSTEM_TTS_ID,
    val defaultTTSPlaybackSpeed: Float = 1.0f,
    val asrProviders: List<ASRProviderSetting> = emptyList(),
    val selectedASRProviderId: Uuid? = null,
    val modeInjections: List<PromptInjection.ModeInjection> = DEFAULT_MODE_INJECTIONS,
    val lorebooks: List<Lorebook> = emptyList(),
    val quickMessages: List<QuickMessage> = emptyList(),
    val webServerEnabled: Boolean = false,
    val webServerPort: Int = 8080,
    val webServerJwtEnabled: Boolean = false,
    val webServerAccessPassword: String = "",
    val webServerLocalhostOnly: Boolean = false,
    val backupReminderConfig: BackupReminderConfig = BackupReminderConfig(),
    val sponsorAlertDismissedAt: Int = 0,
    // compat: app lock (apply-compat.sh edit 8)
    val appLockEnabled: Boolean = false, // show the device lock screen when the app opens after being unused
    val appLockCooldownSeconds: Int = 10, // backgrounded longer than this -> lock on return
    // compat: settings lock (apply-compat.sh edit 10) - same gate, navigation-triggered
    val settingsLockEnabled: Boolean = false, // ask for the device lock every time Settings is opened
    val settingsLockCooldownSeconds: Int = 10, // grace after LEAVING Settings; re-entering within it is free
    // compat: key failover quarantine - how long a key that hit a 429 / 5xx is skipped by the
    // rotation. Minutes: 15 / 60 / 360 / 1440 (Preferences row), default 1 hour.
    val keyQuarantineMinutes: Int = 60,
) {
    companion object {
        // 构造一个用于初始化的settings, 但它不能用于保存，防止使用初始值存储
        fun dummy() = Settings(init = true)
    }
}

@Serializable
data class NetworkSetting(
    val userAgent: String = "",
    val proxyUrl: String = "",
    val proxyUsername: String = "",
    val proxyPassword: String = "",
    val enableAutoRetry: Boolean = true,
)

@Serializable
enum class ChatFontFamily {
    @SerialName("default")
    DEFAULT,

    @SerialName("serif")
    SERIF,

    @SerialName("monospace")
    MONOSPACE,

    @SerialName("custom")
    CUSTOM,
}

// 发送消息后聊天列表怎么滚
@Serializable
enum class ChatScrollMode {
    // 用户消息停在顶部，回复在下方展开
    @SerialName("pin_message")
    PIN_MESSAGE,

    // 滚到底部并跟随回复输出
    @SerialName("follow_reply")
    FOLLOW_REPLY,
}

@Serializable
enum class BackgroundEffectType {
    @SerialName("blur")
    BLUR,

    @SerialName("glass")
    GLASS,
}

@Serializable
enum class ConversationSortOrder {
    @SerialName("update_time")
    UPDATE_TIME,

    @SerialName("create_time")
    CREATE_TIME,
}

@Serializable
enum class ChainOfThoughtStyle {
    // 卡片包裹，步骤之间用时间线串起来
    @SerialName("card")
    CARD,

    // 无容器，步骤以图标 + 文字平铺在消息流里
    @SerialName("text")
    TEXT,
}

@Serializable
data class DisplaySetting(
    val userAvatar: Avatar = Avatar.Dummy,
    val userNickname: String = "",
    val showUserAvatar: Boolean = true,
    val showAssistantBubble: Boolean = false,
    val splitAssistantBubbleByParagraph: Boolean = false,
    val bubbleOpacity: Float = 1.0f,
    val showModelIcon: Boolean = false,
    val showModelName: Boolean = false,
    val showDateTimeInMessage: Boolean = false,
    val showTokenUsage: Boolean = true,
    val showThinkingContent: Boolean = true,
    val autoCloseThinking: Boolean = true,
    val chainOfThoughtStyle: ChainOfThoughtStyle = ChainOfThoughtStyle.CARD,
    val updateCheckDisabledUntilEpochMillis: Long = 0L,
    val showMessageJumper: Boolean = true,
    val messageJumperOnLeft: Boolean = false,
    val fontSizeRatio: Float = 1.0f,
    val enableMessageGenerationHapticEffect: Boolean = false,
    val skipCropImage: Boolean = true,
    val enableNotificationOnMessageGeneration: Boolean = false,
    val enableLiveUpdateNotification: Boolean = false,
    val enableFloatingChatWindow: Boolean = false,
    val codeBlockAutoWrap: Boolean = false,
    val codeBlockAutoCollapse: Boolean = false,
    val showLineNumbers: Boolean = false,
    val ttsOnlyReadQuoted: Boolean = false,
    val ttsOnlyReadOutsideBrackets: Boolean = false,
    val autoPlayTTSAfterGeneration: Boolean = false,
    val voiceModeListenWhileReplying: Boolean = true,
    val pasteLongTextAsFile: Boolean = false,
    val pasteLongTextThreshold: Int = 1000,
    val sendOnEnter: Boolean = false,
    val chatScrollMode: ChatScrollMode = ChatScrollMode.FOLLOW_REPLY,
    val swipeToConversationMap: Boolean = true,
    val enableLatexRendering: Boolean = true,
    val enableQuoteHighlight: Boolean = false,
    val enableBlurEffect: Boolean = false,
    val backgroundEffectType: BackgroundEffectType = BackgroundEffectType.BLUR,
    val chatFontFamily: ChatFontFamily = ChatFontFamily.DEFAULT,
    val chatCustomFontPath: String = "",
    val chatCustomFontName: String = "",
    val enableVolumeKeyScroll: Boolean = false,
    val volumeKeyScrollRatio: Float = 1.0f,
    val conversationSortOrder: ConversationSortOrder = ConversationSortOrder.UPDATE_TIME,
)

@Serializable
data class WebDavConfig(
    val url: String = "",
    val username: String = "",
    val password: String = "",
    val path: String = "rikkahub_backups",
    val items: List<BackupItem> = listOf(
        BackupItem.DATABASE,
        BackupItem.FILES,
        BackupItem.WORKSPACES
    ),
) {
    @Serializable
    enum class BackupItem {
        DATABASE,
        FILES,

        /** 每个工作区的文件区 files/workspaces/<root>/files/** (AIStack; 不含 rootfs 与 tmp) */
        WORKSPACES,
    }
}

@Serializable
data class BackupReminderConfig(
    val enabled: Boolean = false,
    val intervalDays: Int = 7,
    val lastBackupTime: Long = 0L,
    val autoBackup: AutoBackupConfig = AutoBackupConfig(),
)

/**
 * 自动备份: 定时把备份传到已配置的 WebDAV 或 S3, 或者写到用户选的本地文件夹。
 *
 * 默认关闭。备份内容沿用目标自己的配置 (WebDavConfig.items / S3Config.items), 和手动备份
 * 传的是同一份内容, 这里不再选一次, 免得两处设置打架。
 */
@Serializable
data class AutoBackupConfig(
    val enabled: Boolean = false,
    val intervalHours: Int = 24,
    val destination: AutoBackupDestination = AutoBackupDestination.WEBDAV,
    val lastBackupTime: Long = 0L,
    /** 本地自动备份的文件夹（SAF tree URI 的字符串）；null = 还没选。 */
    val localFolderUri: String? = null,
    /** 自动备份在每个目标保留几份，超出的旧的删掉（本地文件夹和 WebDAV / S3 都用它）。 */
    val keepCount: Int = 5,
    /** 连续失败次数；成功一次清零，到阈值发通知。 */
    val consecutiveFailures: Int = 0,
)

@Serializable
enum class AutoBackupDestination {
    WEBDAV,
    S3,

    /** 存到用户选的文件夹（SAF tree URI），每次一份带时间戳的文件，旧的按保留份数删。 */
    LOCAL,
}

/**
 * 清理不再被任何助手或子助手引用的标签，以及他们身上已失效的 tag id。
 * 助手和子助手共用 assistantTags 这一张标签表，两边都算「在用」。
 */
fun Settings.cleanupUnusedTags(): Settings {
    val validTagIds = assistantTags.map { it.id }.toSet()
    val cleanedAssistants = assistants.map { assistant ->
        val validTags = assistant.tags.filter { it in validTagIds }
        if (validTags.size != assistant.tags.size) assistant.copy(tags = validTags) else assistant
    }
    val cleanedSubAgents = subAgents.map { subAgent ->
        val validTags = subAgent.tags.filter { it in validTagIds }.toSet()
        if (validTags.size != subAgent.tags.size) subAgent.copy(tags = validTags) else subAgent
    }
    val usedTagIds = (
        cleanedAssistants.flatMap { it.tags } + cleanedSubAgents.flatMap { it.tags }
    ).toSet()
    val cleanedTags = assistantTags.filter { it.id in usedTagIds }
    return if (
        cleanedAssistants != assistants ||
        cleanedSubAgents != subAgents ||
        cleanedTags != assistantTags
    ) {
        copy(
            assistants = cleanedAssistants,
            subAgents = cleanedSubAgents,
            assistantTags = cleanedTags,
        )
    } else {
        this
    }
}
