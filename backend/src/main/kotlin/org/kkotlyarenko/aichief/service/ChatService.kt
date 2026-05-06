package org.kkotlyarenko.aichief.service

import org.kkotlyarenko.aichief.dto.chat.ChatListResponse
import org.kkotlyarenko.aichief.dto.chat.ChatResponse
import org.kkotlyarenko.aichief.entity.Chat
import org.kkotlyarenko.aichief.exceptions.NotFoundException
import org.kkotlyarenko.aichief.mapper.toItemResponse
import org.kkotlyarenko.aichief.mapper.toResponse
import org.kkotlyarenko.aichief.repository.ChatRepository
import org.kkotlyarenko.aichief.repository.MessageRepository
import org.kkotlyarenko.aichief.storage.MinioStorageService
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ChatService(
    private val chatRepository: ChatRepository,
    private val messageService: MessageService,
    private val userService: UserService,
    private val messageRepository: MessageRepository,
    private val minioStorageService: MinioStorageService
) {
    fun create(userId: Long): Chat {
        val newChat = Chat(user = userService.findById(userId))
        chatRepository.save(newChat)
        return newChat
    }

    fun getChatResponseById(chatId: String, page: Int, size: Int): ChatResponse {
        val chat = chatRepository.findById(chatId)
            .orElseThrow { NotFoundException("Chat not found") }
        val messagePage = messageService.getChatMessages(chatId, page, size)
        return chat.toResponse(
            total = messagePage.total,
            page = page,
            size = size,
            messages = messagePage.messages
        )
    }

    @Transactional
    fun deleteChatById(chatId: String) {
        val messages = messageRepository.findByChatId(chatId)

        val files = messages.mapNotNull { it.file }

        files.forEach { file ->
            minioStorageService.delete(file.objectKey)
        }

        chatRepository.deleteById(chatId)
    }

    fun getUserChats(userId: Long, page: Int, size: Int): ChatListResponse {
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Order.desc("lastMessageDate"))
        )
        val chatList = chatRepository.findByUserIdOrderByLastMessageDateDesc(userId, pageable)
        return ChatListResponse(
            total = chatRepository.countByUserId(userId),
            page = page,
            size = size,
            chats = chatList.map { it.toItemResponse() }
        )
    }


}