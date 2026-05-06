package org.kkotlyarenko.aichief.ai.llm.dto

data class OpenRouterRequest(
    val model: String,
    val messages: List<LlmMessage>,
    val temperature: Double = 0.7
)
