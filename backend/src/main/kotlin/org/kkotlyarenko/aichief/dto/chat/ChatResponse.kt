package org.kkotlyarenko.aichief.dto.chat

import org.kkotlyarenko.aichief.dto.message.MessageResponse

data class ChatResponse(
    val id: String?,
    val name: String? = null,
    val total: Long,
    val page: Int,
    val size: Int,
    val messages: List<MessageResponse>
)

data class SendMessageResponse(
    val chatId: String,
    val total: Long,
    val agentMessage: MessageResponse
)
