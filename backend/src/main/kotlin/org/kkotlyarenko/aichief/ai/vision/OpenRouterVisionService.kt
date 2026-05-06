package org.kkotlyarenko.aichief.ai.vision

import org.kkotlyarenko.aichief.ai.llm.dto.OpenRouterResponse
import org.kkotlyarenko.aichief.ai.vision.dto.ContentPart
import org.kkotlyarenko.aichief.ai.vision.dto.ImageUrl
import org.kkotlyarenko.aichief.ai.vision.dto.VisionMessage
import org.kkotlyarenko.aichief.ai.vision.dto.VisionRequest
import org.kkotlyarenko.aichief.properties.OpenRouterProperties
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.util.Base64
import kotlin.jvm.java
import org.kkotlyarenko.aichief.ai.vision.ImageCompressor

@Service
@Primary
class OpenRouterVisionService(
    private val props: OpenRouterProperties,
    private val objectMapper: ObjectMapper
) : VisionService {

    private val restTemplate = RestTemplate()
    private val log = LoggerFactory.getLogger(OpenRouterVisionService::class.java)

    override fun extractIngredients(bytes: ByteArray): List<String> {

        val finalBytes = ImageCompressor.tryCompress(bytes)

        val base64 = Base64.getEncoder()
            .encodeToString(finalBytes)

        val message = VisionMessage(
            role = "user",
            content = listOf(
                ContentPart(
                    type = "text",
                    text = "You are a computer vision system.\n" +
                            "Detect all visible food ingredients in the image and return ONLY a single, valid JSON array of strings as the entire response.\n" +
                            "Do NOT include any explanations, labels, or markdown. Do NOT use code fences.\n" +
                            "Use simple, canonical ingredient names (singular, e.g. \"tomato\" not \"tomatoes\", prefer \"tomato sauce\" over \"sauce\" when clear).\n" +
                            "If unsure, guess the most likely ingredient. Do NOT return an empty array; instead return your best guess.\n" +
                            "Example response (exact format):\n" +
                            "[\"tomato\", \"cheese\", \"bread\"]"
                ),
                ContentPart(
                    type = "image_url",
                    image_url = ImageUrl("data:image/jpeg;base64,$base64")
                )
            )
        )

        val request = VisionRequest(
            model = props.visionModel,
            messages = listOf(message)
        )

        //log.info("➡️ Vision REQUEST:\n{}", objectMapper.writeValueAsString(request))

        val headers = HttpHeaders().apply {
            setBearerAuth(props.apiKey)
            contentType = MediaType.APPLICATION_JSON
        }

        val response = restTemplate.postForEntity(
            props.baseUrl + "/api/v1/chat/completions",
            HttpEntity(request, headers),
            OpenRouterResponse::class.java
        )

//        log.info("⬅️ Vision RESPONSE:\n{}", objectMapper.writeValueAsString(response))

        val content = response.body
            ?.choices
            ?.firstOrNull()
            ?.message
            ?.content
            ?: return emptyList()

        val ingredients = parseIngredients(content)
//        log.info("⬅️ Parsed ingredients: {}", objectMapper.writeValueAsString(ingredients))
        return ingredients
    }

    private fun parseIngredients(raw: String): List<String> {
        return try {
            val cleaned = extractJsonArrayString(raw)

            if (cleaned == null) {
                throw IllegalArgumentException("No JSON array found in vision response")
            }

            objectMapper.readValue(
                cleaned,
                object : TypeReference<List<String>>() {}
            )
        } catch (e: Exception) {
            log.warn("Failed to parse ingredients: {}", raw)
            emptyList()
        }
    }

    private fun extractJsonArrayString(raw: String): String? {
        var s = raw.trim()

        if (s.startsWith("\"") && s.endsWith("\"")) {
            try {
                s = objectMapper.readValue(s, String::class.java)
            } catch (_: Exception) {
            }
        }

        s = s.replace(Regex("```.*?```", RegexOption.DOT_MATCHES_ALL), "").trim()

        val first = s.indexOf('[')
        val last = s.lastIndexOf(']')
        if (first >= 0 && last > first) {
            return s.substring(first, last + 1).trim()
        }

        if (s.startsWith("[") && s.endsWith("]")) return s

        return null
    }
}