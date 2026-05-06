package org.kkotlyarenko.aichief.ai.context

import org.kkotlyarenko.aichief.ai.model.ChatStage

data class UpdateContextTool(
    val addDetected: List<String> = emptyList(),
    val confirm: List<String> = emptyList(),
    val remove: List<String> = emptyList(),
    val setStage: ChatStage? = null
)