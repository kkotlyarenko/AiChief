package org.kkotlyarenko.aichief.ai.llm

import org.kkotlyarenko.aichief.ai.llm.dto.LlmMessage
import org.kkotlyarenko.aichief.ai.llm.dto.LlmResult

interface LlmService {
    fun generate(messages: List<LlmMessage>): LlmResult
}