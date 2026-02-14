package com.rag.chat_storage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatSessionResponse {
    private UUID id;
    private String userId;
    private String sessionName;
    private boolean favorite;
    private LocalDateTime createdAt;
}
