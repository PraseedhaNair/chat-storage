package com.rag.chat_storage.dto;

import com.rag.chat_storage.entity.ChatSenderType;
import lombok.Data;
import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class AddMessageRequest {

    @NotNull(message = "Session ID cannot be null")
    private UUID sessionId;

    @NotNull(message = "Sender cannot be null")
    private ChatSenderType sender;

    @NotBlank(message = "Message content cannot be blank")
    @Size(max = 100, message = "Message content must be less than 100 characters")
    private String messageContent;

    @Size(max = 100, message = "Retrieved context must be less than 100 characters")
    private String retrievedContext;
}


