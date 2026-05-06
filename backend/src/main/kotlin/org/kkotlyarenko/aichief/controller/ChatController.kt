package org.kkotlyarenko.aichief.controller

import io.swagger.v3.oas.annotations.Operation
import org.kkotlyarenko.aichief.dto.chat.ChatListResponse
import org.kkotlyarenko.aichief.dto.chat.ChatResponse
import org.kkotlyarenko.aichief.dto.chat.SendMessageResponse
import org.kkotlyarenko.aichief.mapper.toEmptyResponse
import org.kkotlyarenko.aichief.security.currentUserId
import org.kkotlyarenko.aichief.service.ChatService
import org.kkotlyarenko.aichief.service.MessageService
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/chat")
class ChatController (
    private val chatService: ChatService,
    private val messageService: MessageService
) {
    @Operation(summary = "Get chat")
    @GetMapping("/{id}")
    fun getChat(
        @PathVariable id: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ChatResponse {
        return chatService.getChatResponseById(id, page, size)
    }

    @Operation(summary = "Get list of chats")
    @GetMapping("/list")
    fun getListOfChats(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ChatListResponse {
        return chatService.getUserChats(currentUserId, page, size)
    }

    @PostMapping("/create")
    fun createChat(): ChatResponse {
        return chatService.create(currentUserId).toEmptyResponse()
    }

    @PostMapping("/message", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun sendMessage(
        @RequestParam chatId: String,
        @RequestParam(required = false) text: String?,
        @RequestParam("image", required = false) image: MultipartFile?,
    ): SendMessageResponse {
        return messageService.sendMessage(currentUserId, chatId, text, image)
    }

    @DeleteMapping("/{id}")
    fun deleteChatById(@PathVariable id: String): String {
        chatService.deleteChatById(id)
        return "OK"
    }
}
