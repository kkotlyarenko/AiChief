package org.kkotlyarenko.aichief.dto.message

import org.kkotlyarenko.aichief.enums.MessageRole

data class MessageResponse(
    val id: String?,
    val role: MessageRole?,
    val imageUrl: String? = null,
    val text: String?,
    val creationDate: Long
)
