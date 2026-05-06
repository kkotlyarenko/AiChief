package org.kkotlyarenko.aichief.security.telegram

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.kkotlyarenko.aichief.dto.auth.TelegramUser
import org.kkotlyarenko.aichief.exceptions.UnauthorizedException
import org.kkotlyarenko.aichief.properties.TelegramProperties
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class TelegramAuthServiceTest {

    private val objectMapper = jacksonObjectMapper()
    private val botToken = "test-bot-token"
    private val service = TelegramAuthService(TelegramProperties(botToken = botToken))

    @Test
    fun `validate should accept a correct init data payload`() {
        val user = TelegramUser(id = 123L, username = "alice")
        val authDate = System.currentTimeMillis() / 1000
        val initData = buildInitData(user, authDate)

        val result = service.validate(initData)

        assertEquals(user, result)
    }

    @Test
    fun `validate should reject expired init data`() {
        val user = TelegramUser(id = 123L, username = "alice")
        val authDate = (System.currentTimeMillis() / 1000) - 601
        val initData = buildInitData(user, authDate)

        assertThrows(UnauthorizedException::class.java) {
            service.validate(initData)
        }
    }

    @Test
    fun `validate should reject invalid hash`() {
        val user = TelegramUser(id = 123L, username = "alice")
        val authDate = System.currentTimeMillis() / 1000
        val initData = buildInitData(user, authDate).replaceAfterLast("hash=", "0000000000000000000000000000000000000000000000000000000000000000")

        assertThrows(UnauthorizedException::class.java) {
            service.validate(initData)
        }
    }

    private fun buildInitData(user: TelegramUser, authDate: Long): String {
        val userJson = objectMapper.writeValueAsString(user)
        val dataCheckString = listOf(
            "auth_date=$authDate",
            "user=$userJson"
        ).sorted().joinToString("\n")

        val secretKey = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec("WebAppData".toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
        }.doFinal(botToken.toByteArray(StandardCharsets.UTF_8))

        val hash = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(secretKey, "HmacSHA256"))
        }.doFinal(dataCheckString.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        return listOf(
            "auth_date=$authDate",
            "user=${URLEncoder.encode(userJson, StandardCharsets.UTF_8)}",
            "hash=$hash"
        ).joinToString("&")
    }
}