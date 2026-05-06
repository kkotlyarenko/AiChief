package org.kkotlyarenko.aichief.ai.context

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.kkotlyarenko.aichief.ai.model.ChatContext
import org.kkotlyarenko.aichief.ai.model.ChatStage

class ChatContextUpdaterTest {

    private val updater = ChatContextUpdater()

    @Test
    fun `apply should normalize and deduplicate ingredients and set stage`() {
        val context = ChatContext()
        val tool = UpdateContextTool(
            addDetected = listOf(" Tomato ", "tomato", "Onion"),
            confirm = listOf("salt", "salt"),
            setStage = ChatStage.COOKING
        )

        val result = updater.apply(context, tool)

        assertEquals(listOf("tomato", "onion"), result.detectedIngredients.confident)
        assertEquals(listOf("salt"), result.confirmedIngredients)
        assertEquals(ChatStage.COOKING, result.stage)
    }
}