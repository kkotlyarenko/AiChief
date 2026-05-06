package org.kkotlyarenko.aichief.ai.model

data class ChatContext(
    val detectedIngredients: DetectedIngredients = DetectedIngredients(),
    var confirmedIngredients: MutableList<String> = mutableListOf(),
    val clarificationsAsked: MutableList<String> = mutableListOf(),
    var stage: ChatStage = ChatStage.IDLE
)

data class DetectedIngredients(
    var confident: MutableList<String> = mutableListOf(),
    val uncertain: MutableList<String> = mutableListOf()
)

enum class ChatStage {
    IDLE,
    INGREDIENT_COLLECTION,
    CLARIFICATION,
    COOKING
}
