package org.kkotlyarenko.aichief.ai.vision.dto

data class VisionRequest(
    val model: String,
    val messages: List<VisionMessage>,
    val temperature: Double = 0.7
)