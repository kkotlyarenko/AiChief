package org.kkotlyarenko.aichief.dto.chat

data class ChatListResponse(
    val total: Long,
    val page: Int,
    val size: Int,
    val chats: List<ChatListItem>
)
