package org.kkotlyarenko.aichief.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.springframework.data.annotation.CreatedDate
import java.time.LocalDateTime

@Entity
@Table(name = "chats")
data class Chat(
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @ManyToOne
    @JoinColumn(name = "user_id")
    private val user: User? = null,

    @Column(name = "name")
    var name: String? = null,

    @Column(name = "last_message_date")
    var lastMessageDate: LocalDateTime = LocalDateTime.now(),

    @Column(name = "creation_date")
    @CreatedDate
    var creationDate: LocalDateTime = LocalDateTime.now(),

    @Column(name = "context", columnDefinition = "TEXT")
    var context: String? = null,

    @OneToMany(mappedBy = "chat", cascade = [(CascadeType.ALL)], orphanRemoval = true)
    private val messages: MutableList<Message>? = null
)
