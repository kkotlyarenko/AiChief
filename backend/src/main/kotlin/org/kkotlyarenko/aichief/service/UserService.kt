package org.kkotlyarenko.aichief.service

import org.kkotlyarenko.aichief.entity.User
import org.kkotlyarenko.aichief.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository
) {
    fun getOrCreateUser(userId: Long, userName: String): User {
        return userRepository.findById(userId).orElseGet {
            val newUser = User(id = userId, name = userName)
            userRepository.save(newUser)
        }
    }

    fun findById(userId: Long): User = userRepository.findById(userId).get()
}
