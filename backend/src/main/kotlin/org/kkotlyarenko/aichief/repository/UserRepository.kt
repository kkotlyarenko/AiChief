package org.kkotlyarenko.aichief.repository

import org.kkotlyarenko.aichief.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long>{
}