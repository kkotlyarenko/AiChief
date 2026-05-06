package org.kkotlyarenko.aichief.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.springframework.data.annotation.CreatedDate
import java.time.LocalDateTime

@Entity
@Table(name = "users")
data class User(
    @Id
    @Column(name = "id")
    val id: Long? = null,

    @Column(name = "name")
    val name: String? = null,

    @Column(name = "registration_date")
    @CreatedDate
    var registrationDate: LocalDateTime = LocalDateTime.now(),

    @OneToMany(mappedBy = "user")
    private val chats: MutableList<Chat>? = null,

    @OneToMany(mappedBy = "user")
    private val files: MutableList<File>? = null,
)