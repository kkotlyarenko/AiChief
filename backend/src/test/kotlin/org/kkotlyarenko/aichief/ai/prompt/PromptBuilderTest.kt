package org.kkotlyarenko.aichief.ai.prompt

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.kkotlyarenko.aichief.ai.model.ChatContext
import org.kkotlyarenko.aichief.dto.message.MessageResponse
import org.kkotlyarenko.aichief.entity.Chat
import org.kkotlyarenko.aichief.entity.File
import org.kkotlyarenko.aichief.entity.Message
import org.kkotlyarenko.aichief.entity.User
import org.kkotlyarenko.aichief.enums.MessageRole

class PromptBuilderTest {

    private val builder = PromptBuilder()

    @Test
    fun `build should prepend system prompt and map history messages`() {
        val context = ChatContext().apply {
            confirmedIngredients += "tomato"
            detectedIngredients.confident += "egg"
        }

        val user = User(id = 1L, name = "alice")
        val chat = Chat(id = "chat-1", user = user)
        val imageMessage = Message(
            id = "m-2",
            chat = chat,
            role = MessageRole.AGENT,
            file = File(
                user = user,
                fileName = "photo.jpg",
                objectKey = "object-key",
                fileSize = 10
            )
        )

        val messages = listOf(
            Message(id = "m-1", chat = chat, role = MessageRole.USER, text = "Что приготовить?"),
            imageMessage
        )

        val result = builder.build(context, messages)

        assertEquals(3, result.size)
        assertEquals("system", result.first().role)
        assertTrue(result.first().content.contains("Confirmed: [tomato]"))
        assertEquals("user", result[1].role)
        assertEquals("Что приготовить?", result[1].content)
        assertEquals("assistant", result[2].role)
        assertEquals("[image attached / изображение прикреплено]", result[2].content)
    }
}