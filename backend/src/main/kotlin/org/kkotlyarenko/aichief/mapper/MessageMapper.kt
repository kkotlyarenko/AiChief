package org.kkotlyarenko.aichief.mapper

import org.kkotlyarenko.aichief.dto.message.MessageResponse
import org.kkotlyarenko.aichief.entity.Message
import org.kkotlyarenko.aichief.storage.FileStorageService
import java.time.ZoneOffset

fun Message.toResponse(storage: FileStorageService): MessageResponse {
    return MessageResponse(
        id = this.id,
        role = this.role,
        imageUrl = file?.let { storage.getPresignedUrl(it.objectKey) },
        text = this.text,
        creationDate = this.creationDate.toEpochSecond(ZoneOffset.UTC)
    )
}