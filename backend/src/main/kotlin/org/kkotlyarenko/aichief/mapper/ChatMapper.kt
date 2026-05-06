package org.kkotlyarenko.aichief.mapper

import org.kkotlyarenko.aichief.dto.chat.ChatListItem
import org.kkotlyarenko.aichief.dto.chat.ChatResponse
import org.kkotlyarenko.aichief.dto.message.MessageResponse
import org.kkotlyarenko.aichief.entity.Chat
import java.time.ZoneOffset

fun Chat.toResponse(
    total: Long,
    page: Int,
    size: Int,
    messages: List<MessageResponse>
): ChatResponse {
    return ChatResponse(
        id = this.id,
        name = this.name,
        total = total,
        page = page,
        size = size,
        messages = messages
    )
}

fun Chat.toEmptyResponse(): ChatResponse {
    return this.toResponse(
        total = 0,
        page = 0,
        size = 20,
        messages = emptyList()
    )
}

fun Chat.toItemResponse(): ChatListItem {
    return ChatListItem(
        id = this.id,
        name = this.name,
        lastMessageTime = this.lastMessageDate.toEpochSecond(ZoneOffset.UTC)
    )
}