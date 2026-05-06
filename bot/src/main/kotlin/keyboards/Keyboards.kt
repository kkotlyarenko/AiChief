package org.kkotlyarenko.keyboards

import dev.inmo.micro_utils.language_codes.IetfLang
import dev.inmo.tgbotapi.extensions.utils.types.buttons.inlineKeyboard
import dev.inmo.tgbotapi.extensions.utils.types.buttons.webAppButton
import dev.inmo.tgbotapi.utils.row
import org.kkotlyarenko.config.Config

internal fun miniAppButtonText(lang: IetfLang?): String = when (lang) {
    IetfLang.Russian -> "Открыть приложение"
    else -> "Open mini app"
}

fun miniAppKeyboard(lang: IetfLang?) = inlineKeyboard {
    row {
        webAppButton(
            text = miniAppButtonText(lang),
            url = Config.miniAppUrl
        )
    }
}