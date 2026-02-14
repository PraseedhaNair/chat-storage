package com.rag.chat_storage.service.impl;

import com.rag.chat_storage.dto.AddMessageRequest;
import com.rag.chat_storage.dto.ChatMessageResponse;
import com.rag.chat_storage.entity.ChatMessage;
import com.rag.chat_storage.entity.ChatSenderType;
import com.rag.chat_storage.entity.ChatSession;
import com.rag.chat_storage.repository.ChatMessageRepository;
import com.rag.chat_storage.repository.ChatSessionRepository;
import com.rag.chat_storage.service.ChatMessageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatSessionRepository sessionRepository;
    private final ModelMapper modelMapper;

    @Override
    public ChatMessageResponse addMessage(AddMessageRequest request) {

        // 1. Fetch the session
        ChatSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("Session not found"));

        // 2. Map sender
        ChatSenderType senderType = ChatSenderType.valueOf(request.getSender().name());

        // 3. Build ChatMessage entity
        ChatMessage message = ChatMessage.builder()
                .session(session)
                .sender(senderType)
                .messageContent(request.getMessageContent())
                .retrievedContext(request.getRetrievedContext())
                .timestamp(LocalDateTime.now()) // set timestamp
                .build();

        // 4. Save entity
        ChatMessage savedMessage = messageRepository.save(message);

        // 5. Map to DTO using ModelMapper
        ChatMessageResponse response = modelMapper.map(savedMessage, ChatMessageResponse.class);
        response.setSessionId(session.getId()); // manually set sessionId

        return response;
    }


    @Override
    public Page<ChatMessageResponse> getMessages(UUID sessionId, Pageable pageable) {
        // Fetch entities
        Page<ChatMessage> messages = messageRepository.findBySessionId(sessionId, pageable);

        // Map each entity to DTO
        return messages.map(msg -> {
            ChatMessageResponse response = modelMapper.map(msg, ChatMessageResponse.class);
            response.setSessionId(msg.getSession().getId()); // add sessionId manually
            return response;
        });
    }
}
