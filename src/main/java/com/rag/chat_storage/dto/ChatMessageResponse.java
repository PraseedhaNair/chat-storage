package com.rag.chat_storage.dto;

import com.rag.chat_storage.entity.ChatSenderType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageResponse {
    private UUID id;
    private UUID sessionId;
    private ChatSenderType sender;
    private String messageContent;
    private String retrievedContext;
    private LocalDateTime timestamp;

}

