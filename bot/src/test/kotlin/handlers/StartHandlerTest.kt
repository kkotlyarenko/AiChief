package org.kkotlyarenko.handlers

import dev.inmo.micro_utils.language_codes.IetfLang
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StartHandlerTest {
    @Test
    fun `russian start message is selected for russian locale`() {
        val text = startMessageText(IetfLang.Russian)

        assertTrue(text.contains("Привет"))
        assertTrue(text.contains("Загрузи фото продуктов"))
    }

    @Test
    fun `english start message is selected for null locale`() {
        val text = startMessageText(null)

        assertTrue(text.contains("Hi!"))
        assertTrue(text.contains("Upload a photo of your ingredients"))
    }
}
