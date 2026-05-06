package org.kkotlyarenko

import org.kkotlyarenko.bot.createBot
import org.kkotlyarenko.bot.start

suspend fun main() {
    val bot = createBot()
    bot.start()
}