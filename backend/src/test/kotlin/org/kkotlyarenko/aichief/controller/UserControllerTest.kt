package org.kkotlyarenko.aichief.controller

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.kkotlyarenko.aichief.dto.auth.TelegramAuthRequest
import org.kkotlyarenko.aichief.dto.auth.TelegramUser
import org.kkotlyarenko.aichief.entity.User
import org.kkotlyarenko.aichief.security.jwt.JwtService
import org.kkotlyarenko.aichief.security.telegram.TelegramAuthService
import org.kkotlyarenko.aichief.service.UserService
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder

class UserControllerTest {

    private lateinit var closeable: AutoCloseable

    @org.mockito.Mock
    private lateinit var userService: UserService

    @org.mockito.Mock
    private lateinit var jwtService: JwtService

    @org.mockito.Mock
    private lateinit var telegramAuthService: TelegramAuthService

    private lateinit var controller: UserController

    @BeforeEach
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        controller = UserController(userService, jwtService, telegramAuthService)
    }

    @AfterEach
    fun tearDown() {
        SecurityContextHolder.clearContext()
        closeable.close()
    }

    @Test
    fun `authenticate should validate telegram data and return jwt`() {
        val telegramUser = TelegramUser(id = 7L, username = "alice")
        Mockito.`when`(telegramAuthService.validate("init-data")).thenReturn(telegramUser)
        Mockito.`when`(userService.getOrCreateUser(7L, "alice")).thenReturn(User(id = 7L, name = "alice"))
        Mockito.`when`(jwtService.generateToken(7L)).thenReturn("jwt-token")

        val response = controller.authenticate(TelegramAuthRequest(initData = "init-data"))

        assertEquals("jwt-token", response.jwt)
        Mockito.verify(userService).getOrCreateUser(7L, "alice")
    }

    @Test
    fun `getCurrentUser should resolve user from security context`() {
        SecurityContextHolder.getContext().authentication = UsernamePasswordAuthenticationToken(7L, null, emptyList())
        Mockito.`when`(userService.findById(7L)).thenReturn(User(id = 7L, name = "alice"))

        val response = controller.getCurrentUser()

        assertEquals(7L, response.id)
        assertEquals("alice", response.username)
    }
}