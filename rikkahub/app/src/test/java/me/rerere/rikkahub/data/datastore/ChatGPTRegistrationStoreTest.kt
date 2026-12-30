package me.rerere.rikkahub.data.datastore

import me.rerere.ai.provider.ChatGPTRegistration
import me.rerere.ai.provider.ProviderSetting
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 钉住 SIWC 登录重授权读的地方 (2026-12-30, builds 729→734):
 * `completeChatGPTLogin` 在换 code 之前把签发的 client 写进 Settings.chatGPTRegistrations,
 * `loginChatGPT` 的 retry 重读 `lastOrNull()` —— 当时它读的是 provider.registration
 * (要登录成功后才写), 所以一直是空, 第一次换 code 的 invalid_grant 直接失败不重试。
 */
class ChatGPTRegistrationStoreTest {
    @Test
    fun `issued registration is appended last and replaces the same client`() {
        val first = ChatGPTRegistration(clientId = "oaiapp_1")
        val second = ChatGPTRegistration(clientId = "oaiapp_2")
        val twice = Settings().withChatGPTRegistration(first).withChatGPTRegistration(second)

        assertEquals(listOf("oaiapp_1", "oaiapp_2"), twice.chatGPTRegistrations.map { it.clientId })
        // The login retry reloads lastOrNull(): the just-issued registration must be last.
        assertEquals("oaiapp_2", twice.chatGPTRegistrations.lastOrNull()?.clientId)

        val replaced = twice.withChatGPTRegistration(ChatGPTRegistration(clientId = "oaiapp_1", email = "a@b"))
        assertEquals(listOf("oaiapp_2", "oaiapp_1"), replaced.chatGPTRegistrations.map { it.clientId })
        assertEquals("a@b", replaced.chatGPTRegistrations.last().email)
    }

    @Test
    fun `chatGPTAccountsFor puts the provider registration first then the newest`() {
        val provider = ProviderSetting.ChatGPT(registration = ChatGPTRegistration(clientId = "oaiapp_p"))
        val settings = Settings()
            .withChatGPTRegistration(ChatGPTRegistration(clientId = "oaiapp_old"))
            .withChatGPTRegistration(ChatGPTRegistration(clientId = "oaiapp_new"))

        val accounts = settings.chatGPTAccountsFor(provider).map { it.clientId }
        assertEquals(listOf("oaiapp_p", "oaiapp_new", "oaiapp_old"), accounts)
    }
}
