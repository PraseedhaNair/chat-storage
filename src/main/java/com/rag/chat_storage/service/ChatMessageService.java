package com.rag.chat_storage.service;

import com.rag.chat_storage.dto.AddMessageRequest;
import com.rag.chat_storage.dto.ChatMessageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ChatMessageService {

    ChatMessageResponse addMessage(AddMessageRequest request);

    Page<ChatMessageResponse> getMessages(UUID sessionId, Pageable pageable);
}


