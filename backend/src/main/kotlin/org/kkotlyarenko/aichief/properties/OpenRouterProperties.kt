package org.kkotlyarenko.aichief.properties

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "openrouter")
class OpenRouterProperties(
    val apiKey: String,
    val baseUrl: String,
    val visionModel: String,
    val textModel: String
)