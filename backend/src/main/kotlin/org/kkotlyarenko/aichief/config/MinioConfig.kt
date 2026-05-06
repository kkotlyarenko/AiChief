package org.kkotlyarenko.aichief.config

import io.minio.MinioClient
import org.kkotlyarenko.aichief.properties.MinioProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary

@Configuration
class MinioConfig(
    private val props: MinioProperties
) {

    @Bean
    @Primary
    fun minioClient(): MinioClient {
        return MinioClient.builder()
            .endpoint(props.url)
            .credentials(props.accessKey, props.secretKey)
            .region(props.region)
            .build()
    }

    @Bean("presignedMinioClient")
    fun presignedMinioClient(): MinioClient {
        val endpoint = if (!props.publicUrl.isNullOrBlank()) props.publicUrl else props.url
        return MinioClient.builder()
            .endpoint(endpoint)
            .credentials(props.accessKey, props.secretKey)
            .region(props.region)
            .build()
    }
}