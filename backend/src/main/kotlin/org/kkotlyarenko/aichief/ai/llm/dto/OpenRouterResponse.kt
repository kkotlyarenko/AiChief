package org.kkotlyarenko.aichief.ai.llm.dto

data class OpenRouterResponse(
    val choices: List<Choice>
) {
    data class Choice(
        val message: Message
    )

    data class Message(
        val content: String
    )
}
