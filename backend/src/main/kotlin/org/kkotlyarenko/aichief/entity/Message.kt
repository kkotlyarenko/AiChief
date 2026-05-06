package org.kkotlyarenko.aichief.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import org.kkotlyarenko.aichief.enums.MessageRole
import org.springframework.data.annotation.CreatedDate
import java.time.LocalDateTime


@Entity
@Table(name = "messages")
data class Message(
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @ManyToOne
    @JoinColumn(name = "chat_id")
    private val chat: Chat? = null,

    @Column(name = "role")
    val role: MessageRole? = null,

    @OneToOne(cascade = [CascadeType.ALL], orphanRemoval = true)
    @JoinColumn(name = "file_id")
    val file: File? = null,

    @Column(name = "text", columnDefinition = "TEXT")
    val text: String? = null,

    @Column(name = "creation_date")
    @CreatedDate
    var creationDate: LocalDateTime = LocalDateTime.now()
)
