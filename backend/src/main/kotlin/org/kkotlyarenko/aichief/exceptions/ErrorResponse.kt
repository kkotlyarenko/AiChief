package org.kkotlyarenko.aichief.exceptions

data class ErrorResponse(
    val code: String,
    val message: String?,
    val timestamp: Long = System.currentTimeMillis()
)