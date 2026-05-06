package org.kkotlyarenko.aichief.ai.context

import org.kkotlyarenko.aichief.ai.model.ChatContext
import org.kkotlyarenko.aichief.ai.context.UpdateContextTool
import org.springframework.stereotype.Service

@Service
class ChatContextUpdater {
    fun apply(context: ChatContext, tool: UpdateContextTool): ChatContext {
        val normalized = tool.addDetected.map { it.trim().lowercase() }
        context.detectedIngredients.confident += normalized
        context.detectedIngredients.confident = context.detectedIngredients.confident.distinct().toMutableList()
        context.confirmedIngredients += tool.confirm
        context.confirmedIngredients = context.confirmedIngredients.distinct().toMutableList()
        tool.setStage?.let {
            context.stage = it
        }
        return context
    }
}