package org.kkotlyarenko.aichief.ai.llm

import org.kkotlyarenko.aichief.ai.llm.dto.LlmMessage
import org.kkotlyarenko.aichief.ai.llm.dto.LlmResult
import org.kkotlyarenko.aichief.ai.llm.dto.OpenRouterRequest
import org.kkotlyarenko.aichief.ai.llm.dto.OpenRouterResponse
import org.kkotlyarenko.aichief.properties.OpenRouterProperties
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import tools.jackson.databind.ObjectMapper

@Service
@Primary
class OpenRouterService(
    private val props: OpenRouterProperties,
    private val objectMapper: ObjectMapper,
) : LlmService {

    private val restTemplate = RestTemplate()
    private val log = LoggerFactory.getLogger(OpenRouterService::class.java)

    override fun generate(messages: List<LlmMessage>): LlmResult {
        val request = OpenRouterRequest(
            model = props.textModel,
            messages = messages
        )

        //log.info("➡️ OpenRouter REQUEST:\n{}", objectMapper.writeValueAsString(request))

        val headers = HttpHeaders().apply {
            setBearerAuth(props.apiKey)
            contentType = MediaType.APPLICATION_JSON
        }

        return try {
            val response = restTemplate.postForEntity(
                props.baseUrl + "/api/v1/chat/completions",
                HttpEntity(request, headers),
                String::class.java //OpenRouterResponse::class.java
            )

            //log.info("⬅️ OpenRouter RESPONSE:\n{}", response.body)

            if (response.body.isNullOrBlank()) {
                log.warn("OpenRouter returned empty body")
                return LlmResult(text = "Sorry, I couldn't generate a response right now.", tool = null)
            }

            val parsed = try {
                objectMapper.readValue(response.body, OpenRouterResponse::class.java)
            } catch (e: Exception) {
                log.warn("Failed to parse outer OpenRouter response, body='{}'", response.body)
                return LlmResult(text = response.body ?: "", tool = null)
            }

            val content = parsed.choices.firstOrNull()?.message?.content
            if (content.isNullOrBlank()) {
                log.warn("OpenRouter content was empty")
                return LlmResult(text = "Sorry, I couldn't generate a response right now.", tool = null)
            }

            parseResponse(content)
        } catch (e: Exception) {
            log.error("OpenRouter request failed: {}", e.message)
            LlmResult(text = "Sorry, the assistant is temporarily unavailable.", tool = null)
        }
    }

    private fun parseResponse(raw: String): LlmResult {
        return try {
            objectMapper.readValue(raw, LlmResult::class.java)
        } catch (e: Exception) {
            log.warn("Failed to parse JSON, fallback to plain text")

            LlmResult(
                text = raw,
                tool = null
            )
        }
    }
}