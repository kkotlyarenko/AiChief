package org.kkotlyarenko.aichief.security.telegram

import org.kkotlyarenko.aichief.dto.auth.TelegramUser
import org.kkotlyarenko.aichief.exceptions.NotFoundException
import org.kkotlyarenko.aichief.exceptions.UnauthorizedException
import org.kkotlyarenko.aichief.properties.TelegramProperties
import org.springframework.stereotype.Service
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.security.MessageDigest

@Service
class TelegramAuthService(
    private val telegramProperties: TelegramProperties
) {
    private val objectMapper = jacksonObjectMapper()

    fun validate(initData: String): TelegramUser {
        val params = parse(initData)

        val receivedHash = params["hash"]
            ?: throw NotFoundException("No hash")

        val authDate = params["auth_date"]?.toLongOrNull()
            ?: throw NotFoundException("No auth_date")
        val now = System.currentTimeMillis() / 1000
        if (now - authDate > 60 * 5) {
            throw UnauthorizedException("initData expired")
        }

        val dataCheckString = params
            .filterKeys { it != "hash" }
            .toSortedMap()
            .map { "${it.key}=${it.value}" }
            .joinToString("\n")

        val secretKey = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec("WebAppData".toByteArray(Charsets.UTF_8), "HmacSHA256"))
        }.doFinal(telegramProperties.botToken.toByteArray(Charsets.UTF_8))

        val calculatedHash = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(secretKey, "HmacSHA256"))
        }.doFinal(dataCheckString.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        if (calculatedHash != receivedHash) {
            throw UnauthorizedException("Invalid Telegram signature")
        }

        val userJson = params["user"]
            ?: throw UnauthorizedException("No user")

        return objectMapper.readValue(userJson, TelegramUser::class.java)
    }

    private fun parse(initData: String): Map<String, String> {
        return initData.split("&")
            .map {
                val (key, value) = it.split("=")
                key to URLDecoder.decode(value, StandardCharsets.UTF_8)
            }.toMap()
    }

    private fun sha256(data: String): ByteArray {
        return MessageDigest.getInstance("SHA-256")
            .digest(data.toByteArray())
    }

    private fun hmacSha256(key: ByteArray, data: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        val raw = mac.doFinal(data.toByteArray())
        return raw.joinToString("") { "%02x".format(it) }
    }
}