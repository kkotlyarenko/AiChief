package org.kkotlyarenko.aichief.security

import org.kkotlyarenko.aichief.exceptions.UnauthorizedException
import org.springframework.security.core.context.SecurityContextHolder

val currentUserId: Long
    get() {
        val auth = SecurityContextHolder.getContext().authentication
            ?: throw UnauthorizedException("No authentication")

        val principal = auth.principal
        return (principal as? Long)
            ?: throw UnauthorizedException("Invalid principal")
    }
