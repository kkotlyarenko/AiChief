package org.kkotlyarenko.aichief.ai.context

import org.kkotlyarenko.aichief.ai.model.ChatContext
import org.kkotlyarenko.aichief.entity.Chat
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper

@Service
class ChatContextService(
    private val objectMapper: ObjectMapper
) {

    fun get(chat: Chat): ChatContext {
        return chat.context?.let {
            objectMapper.readValue(it, ChatContext::class.java)
        } ?: ChatContext()
    }

    fun save(chat: Chat, context: ChatContext) {
        chat.context = objectMapper.writeValueAsString(context)
    }
}