package org.kkotlyarenko.aichief.storage

import io.minio.*
import jakarta.annotation.PostConstruct
import org.kkotlyarenko.aichief.properties.MinioProperties
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import org.springframework.beans.factory.annotation.Qualifier
import java.util.*

@Service
class MinioStorageService(
    private val minioClient: MinioClient,
    @Qualifier("presignedMinioClient") private val presignedMinioClient: MinioClient,
    private val props: MinioProperties
) : FileStorageService {

    @PostConstruct
    fun ensureBucketExists() {
        val exists = minioClient.bucketExists(
            BucketExistsArgs.builder().bucket(props.bucket).build()
        )

        if (!exists) {
            minioClient.makeBucket(
                MakeBucketArgs.builder().bucket(props.bucket).build()
            )
        }
    }

    override fun upload(file: MultipartFile, userId: Long): String {
        val objectKey = "user/$userId/${UUID.randomUUID()}-${file.originalFilename}"

        minioClient.putObject(
            PutObjectArgs.builder().bucket(props.bucket).`object`(objectKey).stream(file.inputStream, file.size, -1)
                .contentType(file.contentType).build()
        )

        return objectKey
    }

    override fun uploadBytes(
        bytes: ByteArray, contentType: String?, userId: Long, fileName: String?
    ): String {

        val objectKey = "user/$userId/${UUID.randomUUID()}-${fileName ?: "file"}"

        minioClient.putObject(
            PutObjectArgs.builder().bucket(props.bucket).`object`(objectKey)
                .stream(bytes.inputStream(), bytes.size.toLong(), -1).contentType(contentType).build()
        )

        return objectKey
    }

    override fun delete(objectKey: String) {
        minioClient.removeObject(
            RemoveObjectArgs.builder().bucket(props.bucket).`object`(objectKey).build()
        )
    }

    override fun getPresignedUrl(objectKey: String): String {
        return presignedMinioClient.getPresignedObjectUrl(
            GetPresignedObjectUrlArgs.builder().method(Http.Method.GET).bucket(props.bucket).`object`(objectKey)
                .expiry(60 * 10).build()
        )
    }
}