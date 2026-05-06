package org.kkotlyarenko.aichief.repository

import org.kkotlyarenko.aichief.entity.Chat
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ChatRepository : JpaRepository<Chat, String> {
    fun findByUserIdOrderByLastMessageDateDesc(userId: Long): List<Chat>
    fun findByUserIdOrderByLastMessageDateDesc(userId: Long, pageable: Pageable): List<Chat>
    fun countByUserId(userId: Long): Long
}
