package com.rag.chat_storage.dto;

import com.rag.chat_storage.annotation.NotNullOrBlank;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RenameRequest {


    private String userId;
    private String name;
}
