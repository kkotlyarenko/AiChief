package org.kkotlyarenko.aichief.service

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.kkotlyarenko.aichief.entity.User
import org.kkotlyarenko.aichief.repository.UserRepository
import java.util.Optional

class UserServiceTest {

    private lateinit var closeable: AutoCloseable

    @org.mockito.Mock
    private lateinit var userRepository: UserRepository

    private lateinit var userService: UserService

    @BeforeEach
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        userService = UserService(userRepository)
    }

    @AfterEach
    fun tearDown() {
        closeable.close()
    }

    @Test
    fun `getOrCreateUser should return existing user without saving`() {
        val existing = User(id = 1L, name = "alice")
        Mockito.`when`(userRepository.findById(1L)).thenReturn(Optional.of(existing))

        val result = userService.getOrCreateUser(1L, "alice")

        assertSame(existing, result)
        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any(User::class.java))
    }

    @Test
    fun `getOrCreateUser should save a missing user`() {
        Mockito.`when`(userRepository.findById(1L)).thenReturn(Optional.empty())
        Mockito.`when`(userRepository.save(Mockito.any(User::class.java))).thenAnswer { invocation ->
            invocation.getArgument<User>(0)
        }

        val result = userService.getOrCreateUser(1L, "alice")

        assertEquals(1L, result.id)
        assertEquals("alice", result.name)
        Mockito.verify(userRepository).save(Mockito.any(User::class.java))
    }

    @Test
    fun `findById should delegate to repository`() {
        val user = User(id = 1L, name = "alice")
        Mockito.`when`(userRepository.findById(1L)).thenReturn(Optional.of(user))

        val result = userService.findById(1L)

        assertSame(user, result)
    }
}