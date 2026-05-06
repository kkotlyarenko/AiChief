package org.kkotlyarenko.aichief.service

import org.kkotlyarenko.aichief.ai.context.ChatContextService
import org.kkotlyarenko.aichief.ai.context.ChatContextUpdater
import org.kkotlyarenko.aichief.ai.context.UpdateContextTool
import org.kkotlyarenko.aichief.ai.llm.LlmService
import org.kkotlyarenko.aichief.ai.prompt.PromptBuilder
import org.kkotlyarenko.aichief.ai.vision.VisionService
import org.kkotlyarenko.aichief.dto.chat.SendMessageResponse
import org.kkotlyarenko.aichief.dto.message.MessageResponse
import org.kkotlyarenko.aichief.enums.MessageRole
import org.kkotlyarenko.aichief.entity.File
import org.kkotlyarenko.aichief.entity.Message
import org.kkotlyarenko.aichief.exceptions.BadRequestException
import org.kkotlyarenko.aichief.exceptions.NotFoundException
import org.kkotlyarenko.aichief.mapper.toResponse
import org.kkotlyarenko.aichief.repository.ChatRepository
import org.kkotlyarenko.aichief.repository.FileRepository
import org.kkotlyarenko.aichief.repository.MessageRepository
import org.kkotlyarenko.aichief.storage.FileStorageService
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

@Service
class MessageService(
    private val messageRepository: MessageRepository,
    private val chatRepository: ChatRepository,
    private val fileStorageService: FileStorageService,
    private val fileRepository: FileRepository,
    private val userService: UserService,
    private val llmService: LlmService,
    private val promptBuilder: PromptBuilder,
    private val chatContextService: ChatContextService,
    private val visionService: VisionService,
    private val chatContextUpdater: ChatContextUpdater
) {
    data class MessagePage(
        val total: Long,
        val messages: List<MessageResponse>
    )

    @Transactional
    fun sendMessage(
        userId: Long, chatId: String, text: String?, file: MultipartFile?
    ): SendMessageResponse {

        if (text == null && file == null) {
            throw BadRequestException("Message must contain text or file")
        }

        val chat = chatRepository.findById(chatId).orElseThrow { NotFoundException("Chat not found") }

        var fileEntity: File? = null
        lateinit var agentMessage: Message

        val bytes = file?.bytes

        val objectKey = bytes?.let {
            fileStorageService.uploadBytes(
                it,
                file.contentType,
                userId,
                file.originalFilename
            )
        }

        try {
            fileEntity = objectKey?.let {
                fileRepository.save(
                    File(
                        user = userService.findById(userId),
                        fileName = file.originalFilename ?: "file",
                        objectKey = it,
                        fileSize = file.size
                    )
                )
            }

            messageRepository.save(
                Message(
                    chat = chat, text = text, file = fileEntity, role = MessageRole.USER
                )
            )

            val context = chatContextService.get(chat)

            if (fileEntity != null) {
                val ingredients = bytes?.let {
                    visionService.extractIngredients(it)
                }

                if (!ingredients.isNullOrEmpty()) {
                    chatContextUpdater.apply(
                        context,
                        UpdateContextTool(addDetected = ingredients)
                    )

                    chatContextService.save(chat, context)
                }
            }

            val messages = messageRepository.findTop10ByChatIdOrderByCreationDateDescIdDesc(chat.id!!).reversed()

            val llmMessages = promptBuilder.build(context, messages)

            val llmResponse = llmService.generate(llmMessages)

            llmResponse.tool?.let { tool ->
                chatContextUpdater.apply(context, tool)
                chatContextService.save(chat, context)
            }

            if (chat.name.isNullOrBlank()) {
                chat.name = buildChatName(llmResponse.text)
            }

            agentMessage = messageRepository.save(
                Message(
                    chat = chat, text = llmResponse.text, role = MessageRole.AGENT
                )
            )

            chat.lastMessageDate = LocalDateTime.now()
            chatRepository.save(chat)
        } catch (e: Exception) {
            objectKey?.let { fileStorageService.delete(it) }
            throw e
        }
        val totalMessages = messageRepository.countByChatId(chat.id!!)
        return SendMessageResponse(
            chatId = chat.id!!,
            total = totalMessages,
            agentMessage = agentMessage.toResponse(fileStorageService)
        )
    }

    private fun buildChatName(responseText: String): String? {
        val firstLine = responseText
            .lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.trim()

        if (firstLine.isNullOrBlank()) {
            return null
        }

        return firstLine
            .removeSuffix(":")
            .take(80)
    }

    fun getChatMessages(chatId: String, page: Int, size: Int): MessagePage {
        val totalMessages = messageRepository.countByChatId(chatId)
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(
                Sort.Order.desc("creationDate"),
                Sort.Order.desc("id")
            )
        )

        val messages = messageRepository.findByChatIdOrderByCreationDateDescIdDesc(
            chatId = chatId,
            pageable = pageable
        )

        return MessagePage(
            total = totalMessages,
            messages = messages.map { it.toResponse(fileStorageService) }
        )
    }
}
