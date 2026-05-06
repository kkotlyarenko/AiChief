package org.kkotlyarenko.aichief.properties

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "minio")
class MinioProperties(
    val url: String,
    val accessKey: String,
    val secretKey: String,
    val bucket: String,
    val publicUrl: String?,
    val region: String
)
