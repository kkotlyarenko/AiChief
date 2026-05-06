package org.kkotlyarenko.bot

import dev.inmo.tgbotapi.bot.TelegramBot
import dev.inmo.tgbotapi.extensions.api.telegramBot
import dev.inmo.tgbotapi.extensions.behaviour_builder.buildBehaviourWithLongPolling
import org.kkotlyarenko.config.Config
import org.kkotlyarenko.handlers.registerStartHandler


fun createBot() = telegramBot(Config.botToken)

suspend fun TelegramBot.start() {
    buildBehaviourWithLongPolling {
        registerStartHandler()
    }.join()
}
