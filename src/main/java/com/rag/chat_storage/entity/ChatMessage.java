package com.rag.chat_storage.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "chat_messages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession session;

    @Enumerated(EnumType.STRING)
    private ChatSenderType sender;

    @Column(columnDefinition = "TEXT")
    private String messageContent;

    @Column(columnDefinition = "TEXT")
    private String retrievedContext;

    @Column(updatable = false)
    @CreationTimestamp
    private LocalDateTime timestamp;

    @PrePersist
    public void onPrePersist() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now(); // Ensures createdAt is not null
        }
    }
}


