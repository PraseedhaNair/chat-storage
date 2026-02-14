package com.rag.chat_storage.dto;

import com.rag.chat_storage.annotation.NotNullOrBlank;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSessionRequest {

    @NotNullOrBlank(message = "User ID cannot be null or blank")  // Custom message
    private String userId;

    @NotBlank(message = "Session name cannot be blank")
    private String name;
}

