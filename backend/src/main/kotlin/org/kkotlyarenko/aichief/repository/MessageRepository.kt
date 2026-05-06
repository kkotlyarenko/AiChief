package org.kkotlyarenko.aichief.repository

import org.kkotlyarenko.aichief.entity.Chat
import org.kkotlyarenko.aichief.entity.Message
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MessageRepository : JpaRepository<Message, String> {
    fun findByChat(chat: Chat): List<Message>
    fun findByChatId(chatId: String): List<Message>
    fun countByChatId(chatId: String): Long
    fun findByChatIdOrderByCreationDateDescIdDesc(
        chatId: String,
        pageable: Pageable
    ): List<Message>
    fun findTop10ByChatIdOrderByCreationDateDescIdDesc(chatId: String): List<Message>
}
