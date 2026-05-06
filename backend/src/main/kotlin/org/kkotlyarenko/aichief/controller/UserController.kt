package org.kkotlyarenko.aichief.controller

import io.swagger.v3.oas.annotations.Operation
import org.kkotlyarenko.aichief.dto.auth.JwtResponse
import org.kkotlyarenko.aichief.dto.auth.TelegramAuthRequest
import org.kkotlyarenko.aichief.dto.auth.TelegramUser
import org.kkotlyarenko.aichief.dto.user.UserResponse
import org.kkotlyarenko.aichief.mapper.toResponse
import org.kkotlyarenko.aichief.security.currentUserId
import org.kkotlyarenko.aichief.security.jwt.JwtService
import org.kkotlyarenko.aichief.security.telegram.TelegramAuthService
import org.kkotlyarenko.aichief.service.UserService

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/user")
class UserController(
    private val userService: UserService,
    private val jwtService: JwtService,
    private val telegramAuthService: TelegramAuthService
) {

    @Operation(summary = "Authenticate a user via telegram initData")
    @PostMapping("/auth")
    fun authenticate(@RequestBody request: TelegramAuthRequest): JwtResponse {
        val telegramUser = telegramAuthService.validate(request.initData)
//        val telegramUser = TelegramUser(
//            request.initData.split(':')[0].toLong(),
//            request.initData.split(':')[1]
//        )
        userService.getOrCreateUser(telegramUser.id, telegramUser.username)
        return JwtResponse(jwtService.generateToken(telegramUser.id))
    }

    @Operation(summary = "Get current user information")
    @GetMapping("/me")
    fun getCurrentUser(): UserResponse {
        return userService.findById(currentUserId).toResponse()
    }
}
