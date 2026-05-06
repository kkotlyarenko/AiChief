package org.kkotlyarenko.aichief.security.jwt

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.kkotlyarenko.aichief.properties.JwtProperties

class JwtServiceTest {

    private val primaryService = JwtService(
        JwtProperties(
            secret = "01234567890123456789012345678901",
            expiration = 60_000
        )
    )

    @Test
    fun `generate token should encode the user id`() {
        val token = primaryService.generateToken(42L)

        assertTrue(primaryService.isValid(token))
        assertEquals(42L, primaryService.extractUserId(token))
    }

    @Test
    fun `token signed with another secret should be invalid`() {
        val token = primaryService.generateToken(42L)
        val otherService = JwtService(
            JwtProperties(
                secret = "abcdefghijklmnopqrstuvwxyzABCDEF",
                expiration = 60_000
            )
        )

        assertFalse(otherService.isValid(token))
    }
}