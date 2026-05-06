package org.kkotlyarenko.config

import io.github.cdimascio.dotenv.dotenv

object Config {

    private val dotenv by lazy {
        runCatching {
            dotenv {
                ignoreIfMissing = true
            }
        }.getOrNull()
    }

    private fun env(name: String): String =
        dotenv?.get(name)
            ?: System.getenv(name)
            ?: error("Missing env: $name")

    val botToken: String = env("TELEGRAM_BOT_TOKEN")
    val miniAppUrl: String = env("MINIAPP_URL")
}