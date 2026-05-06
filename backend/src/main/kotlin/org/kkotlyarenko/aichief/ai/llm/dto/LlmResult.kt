package org.kkotlyarenko.aichief.ai.llm.dto

import org.kkotlyarenko.aichief.ai.context.UpdateContextTool

data class LlmResult(
    val text: String,
    val tool: UpdateContextTool? = null
)
