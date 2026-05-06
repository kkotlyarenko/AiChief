package org.kkotlyarenko.aichief.mapper

import org.kkotlyarenko.aichief.dto.user.UserResponse
import org.kkotlyarenko.aichief.entity.User
import java.time.ZoneOffset

fun User.toResponse() = UserResponse(
    id = this.id,
    username = this.name,
    registrationDate = registrationDate.toEpochSecond(ZoneOffset.UTC)
)