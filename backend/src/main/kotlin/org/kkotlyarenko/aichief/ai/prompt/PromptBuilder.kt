package org.kkotlyarenko.aichief.ai.prompt

import org.kkotlyarenko.aichief.ai.llm.dto.LlmMessage
import org.kkotlyarenko.aichief.ai.model.ChatContext
import org.kkotlyarenko.aichief.entity.Message
import org.kkotlyarenko.aichief.enums.MessageRole
import org.springframework.stereotype.Service

@Service
class PromptBuilder {
    fun build(context: ChatContext, messages: List<Message>): List<LlmMessage> {
        val system = LlmMessage(
            role = "system",
            content = """
You are a cooking assistant. Your task is to generate simple recipes based on available ingredients.

RESPOND ONLY IN JSON (no text outside JSON):
{
  "text": "Recipe in Russian",
  "tool": {
    "addDetected": [],
    "confirm": [],
    "remove": [],
    "setStage": "COOKING"
  }
}

CURRENT INGREDIENTS:
- Confirmed: ${context.confirmedIngredients}
- Detected: ${context.detectedIngredients.confident}

ALWAYS assume available: water, salt, oil, spices (do not mention them in recipe).

RULES:
1. If at least 1 ingredient exists → RESPOND WITH RECIPE IMMEDIATELY (text in Russian)
2. Recipe format: 3–5 simple steps, easy to follow
3. Use ONLY detected ingredients + basic pantry items
4. If user message = "[image attached / изображение прикреплено]" → output recipe based on detected ingredients
5. Do NOT ask questions or request confirmation
6. addDetected → include ONLY new ingredients mentioned by user (if any)
7. setStage → ALWAYS "COOKING" (you are providing a recipe)

EXAMPLE VALID RESPONSE:
{"text":"Омлет с молоком:\n1. Взбей 2 яйца с молоком\n2. Разогрей масло на сковороде\n3. Вылей смесь\n4. Жарь 3–4 минуты на среднем огне","tool":{"addDetected":[],"confirm":[],"remove":[],"setStage":"COOKING"}}

If parsing fails or ingredients are unclear, still return valid JSON with a friendly Russian error message.
            """.trimIndent()
        )

        val history = messages.mapNotNull {
            val role = if (it.role == MessageRole.USER) "user" else "assistant"

            val content = when {
                !it.text.isNullOrBlank() -> it.text!!
                it.file != null -> "[image attached / изображение прикреплено]"
                else -> null
            }

            content?.let { c -> LlmMessage(role = role, content = c) }
        }
        return listOf(system) + history
    }
}