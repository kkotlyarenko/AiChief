package org.kkotlyarenko.keyboards

import dev.inmo.micro_utils.language_codes.IetfLang
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class KeyboardsTest {
    @Test
    fun `russian button text is selected for russian locale`() {
        val buttonText = miniAppButtonText(IetfLang.Russian)

        assertEquals("Открыть приложение", buttonText)
    }

    @Test
    fun `english button text is selected for null locale`() {
        val buttonText = miniAppButtonText(null)

        assertEquals("Open mini app", buttonText)
    }
}
