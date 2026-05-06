package org.kkotlyarenko.aichief.repository

import org.kkotlyarenko.aichief.entity.File
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface FileRepository : JpaRepository<File, Long> {
}
