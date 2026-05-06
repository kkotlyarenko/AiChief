package org.kkotlyarenko.aichief.storage

import org.springframework.web.multipart.MultipartFile

interface FileStorageService {
    fun upload(file: MultipartFile, userId: Long): String
    fun uploadBytes(bytes: ByteArray, contentType: String?, userId: Long, fileName: String?): String
    fun delete(objectKey: String)
    fun getPresignedUrl(objectKey: String): String
}