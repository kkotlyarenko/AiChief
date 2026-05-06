package org.kkotlyarenko.aichief.ai.vision

interface VisionService {
    fun extractIngredients(bytes: ByteArray): List<String>
}