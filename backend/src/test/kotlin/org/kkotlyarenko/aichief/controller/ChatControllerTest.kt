package org.kkotlyarenko.aichief.controller

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.kkotlyarenko.aichief.dto.chat.ChatListItem
import org.kkotlyarenko.aichief.dto.chat.ChatListResponse
import org.kkotlyarenko.aichief.dto.chat.ChatResponse
import org.kkotlyarenko.aichief.dto.chat.SendMessageResponse
import org.kkotlyarenko.aichief.dto.message.MessageResponse
import org.kkotlyarenko.aichief.entity.Chat
import org.kkotlyarenko.aichief.entity.User
import org.kkotlyarenko.aichief.enums.MessageRole
import org.kkotlyarenko.aichief.service.ChatService
import org.kkotlyarenko.aichief.service.MessageService
import org.springframework.mock.web.MockMultipartFile
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder

class ChatControllerTest {

    private lateinit var closeable: AutoCloseable

    @org.mockito.Mock
    private lateinit var chatService: ChatService

    @org.mockito.Mock
    private lateinit var messageService: MessageService

    private lateinit var controller: ChatController

    @BeforeEach
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        controller = ChatController(chatService, messageService)
        SecurityContextHolder.getContext().authentication = UsernamePasswordAuthenticationToken(42L, null, emptyList())
    }

    @AfterEach
    fun tearDown() {
        SecurityContextHolder.clearContext()
        closeable.close()
    }

    @Test
    fun `createChat should create a chat for current user`() {
        Mockito.`when`(chatService.create(42L)).thenReturn(Chat(id = "chat-1", user = User(id = 42L, name = "alice")))

        val response = controller.createChat()

        assertEquals("chat-1", response.id)
        Mockito.verify(chatService).create(42L)
    }

    @Test
    fun `getListOfChats should use current user id`() {
        val expected = ChatListResponse(
            total = 1,
            page = 0,
            size = 20,
            chats = listOf(ChatListItem(id = "chat-1", name = "Lunch", lastMessageTime = 1L))
        )
        Mockito.`when`(chatService.getUserChats(userId = 42L, page = 0, size = 20)).thenReturn(expected)

        val response = controller.getListOfChats(page = 0, size = 20)

        assertEquals(expected, response)
    }

    @Test
    fun `getChat should delegate to chat service`() {
        val expected = ChatResponse(id = "chat-1", total = 0, page = 0, size = 20, messages = emptyList())
        Mockito.`when`(chatService.getChatResponseById(chatId = "chat-1", page = 0, size = 20)).thenReturn(expected)

        val response = controller.getChat(id = "chat-1", page = 0, size = 20)

        assertEquals(expected, response)
    }

    @Test
    fun `sendMessage should pass multipart message to service`() {
        val file = MockMultipartFile("image", "photo.jpg", "image/jpeg", byteArrayOf(1, 2, 3))
        val expected = SendMessageResponse(
            chatId = "chat-1",
            total = 2,
            agentMessage = MessageResponse(
                id = "agent-1",
                role = MessageRole.AGENT,
                text = "OK",
                creationDate = 1L
            )
        )
        Mockito.`when`(messageService.sendMessage(42L, "chat-1", "hello", file)).thenReturn(expected)

        val response = controller.sendMessage("chat-1", "hello", file)

        assertEquals(expected, response)
        Mockito.verify(messageService).sendMessage(42L, "chat-1", "hello", file)
    }
}