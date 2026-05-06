package org.kkotlyarenko.handlers

import dev.inmo.micro_utils.language_codes.IetfLang
import dev.inmo.tgbotapi.extensions.api.send.sendMessage
import dev.inmo.tgbotapi.extensions.behaviour_builder.BehaviourContext
import dev.inmo.tgbotapi.extensions.behaviour_builder.triggers_handling.onCommand
import dev.inmo.tgbotapi.extensions.utils.extensions.raw.from
import dev.inmo.tgbotapi.types.chat.CommonUser
import org.kkotlyarenko.keyboards.miniAppKeyboard

internal fun startMessageText(language: IetfLang?): String = when (language) {
    IetfLang.Russian -> "\uD83D\uDC4B Привет!  \n" +
        "\n" +
        "Открой AI Chief \uD83C\uDF73 по кнопке ниже  \n" +
        "\n" +
        "\uD83D\uDCF8 Загрузи фото продуктов  \n" +
        "\uD83C\uDF7D Получи идеи блюд  \n" +
        "\uD83D\uDCAC Уточняй рецепт в чате"

    else -> "\uD83D\uDC4B Hi!  \n" +
        "\n" +
        "Open AI Chief \uD83C\uDF73 using the button below  \n" +
        "\n" +
        "\uD83D\uDCF8 Upload a photo of your ingredients  \n" +
        "\uD83C\uDF7D Get meal ideas  \n" +
        "\uD83D\uDCAC Ask follow-up questions in the chat"
}

fun BehaviourContext.registerStartHandler() {
    onCommand("start") { message ->
        val user = message.from as? CommonUser

        val language = user?.ietfLanguageCode
    val text = startMessageText(language)


        sendMessage(
            chatId = message.chat.id,
            text = text,
            replyMarkup = miniAppKeyboard(language)
        )
    }
}