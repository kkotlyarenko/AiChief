package org.kkotlyarenko.aichief.service

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.kkotlyarenko.aichief.ai.context.ChatContextService
import org.kkotlyarenko.aichief.ai.context.ChatContextUpdater
import org.kkotlyarenko.aichief.ai.llm.LlmService
import org.kkotlyarenko.aichief.ai.llm.dto.LlmResult
import org.kkotlyarenko.aichief.ai.prompt.PromptBuilder
import org.kkotlyarenko.aichief.ai.vision.VisionService
import org.kkotlyarenko.aichief.entity.Chat
import org.kkotlyarenko.aichief.entity.Message
import org.kkotlyarenko.aichief.entity.User
import org.kkotlyarenko.aichief.enums.MessageRole
import org.kkotlyarenko.aichief.exceptions.BadRequestException
import org.kkotlyarenko.aichief.repository.ChatRepository
import org.kkotlyarenko.aichief.repository.FileRepository
import org.kkotlyarenko.aichief.repository.MessageRepository
import org.kkotlyarenko.aichief.repository.UserRepository
import org.kkotlyarenko.aichief.storage.FileStorageService
import tools.jackson.databind.ObjectMapper
import java.util.Optional

class MessageServiceTest {

    private lateinit var closeable: AutoCloseable

    @org.mockito.Mock
    private lateinit var messageRepository: MessageRepository

    @org.mockito.Mock
    private lateinit var chatRepository: ChatRepository

    @org.mockito.Mock
    private lateinit var fileStorageService: FileStorageService

    @org.mockito.Mock
    private lateinit var fileRepository: FileRepository

    @org.mockito.Mock
    private lateinit var userRepository: UserRepository

    @org.mockito.Mock
    private lateinit var llmService: LlmService

    @org.mockito.Mock
    private lateinit var visionService: VisionService

    private lateinit var userService: UserService
    private lateinit var service: MessageService

    @BeforeEach
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        userService = UserService(userRepository)
        service = MessageService(
            messageRepository = messageRepository,
            chatRepository = chatRepository,
            fileStorageService = fileStorageService,
            fileRepository = fileRepository,
            userService = userService,
            llmService = llmService,
            promptBuilder = PromptBuilder(),
            chatContextService = ChatContextService(ObjectMapper()),
            visionService = visionService,
            chatContextUpdater = ChatContextUpdater()
        )
    }

    @AfterEach
    fun tearDown() {
        closeable.close()
    }

    @Test
    fun `sendMessage should persist messages and return agent response`() {
        val user = User(id = 1L, name = "alice")
        val chat = Chat(id = "chat-1", user = user)
        Mockito.`when`(chatRepository.findById("chat-1")).thenReturn(Optional.of(chat))
        Mockito.`when`(userRepository.findById(1L)).thenReturn(Optional.of(user))
        Mockito.`when`(messageRepository.save(Mockito.any(Message::class.java))).thenAnswer { invocation ->
            val message = invocation.getArgument<Message>(0)
            message.id = if (message.role == MessageRole.AGENT) "agent-1" else "user-1"
            message
        }
        Mockito.`when`(messageRepository.findTop10ByChatIdOrderByCreationDateDescIdDesc("chat-1"))
            .thenReturn(listOf(Message(id = "user-1", chat = chat, role = MessageRole.USER, text = "Hello")))
        Mockito.`when`(llmService.generate(Mockito.anyList())).thenReturn(
            LlmResult(text = "Паста:\n1. Отвари воду", tool = null)
        )
        Mockito.`when`(messageRepository.countByChatId("chat-1")).thenReturn(2L)
        Mockito.`when`(chatRepository.save(Mockito.any(Chat::class.java))).thenAnswer { invocation ->
            invocation.getArgument<Chat>(0)
        }

        val result = service.sendMessage(1L, "chat-1", "Hello", null)

        assertEquals("chat-1", result.chatId)
        assertEquals(2L, result.total)
        assertEquals("agent-1", result.agentMessage.id)
        assertEquals(MessageRole.AGENT, result.agentMessage.role)
        assertEquals("Паста", chat.name)
    }

    @Test
    fun `sendMessage should reject empty payload`() {
        assertThrows(BadRequestException::class.java) {
            service.sendMessage(1L, "chat-1", null, null)
        }
    }
}