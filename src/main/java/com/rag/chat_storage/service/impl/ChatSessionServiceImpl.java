package com.rag.chat_storage.service.impl;

import com.rag.chat_storage.dto.ChatSessionResponse;
import com.rag.chat_storage.entity.ChatSession;
import com.rag.chat_storage.repository.ChatSessionRepository;
import com.rag.chat_storage.service.ChatSessionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatSessionServiceImpl implements ChatSessionService {

    private final ChatSessionRepository sessionRepository;
    private final ModelMapper modelMapper;

    @Override
    public ChatSessionResponse createSession(String userId, String name) {
        ChatSession session = ChatSession.builder()
                .userId(userId)
                .sessionName(name)
                .favorite(false)
                .build();

        ChatSession saved = sessionRepository.save(session);

        // map to DTO
        return modelMapper.map(saved, ChatSessionResponse.class);
    }


    @Override
    public ChatSessionResponse renameSession(UUID sessionId, String newName) {
        ChatSession session = getSessionOrThrow(sessionId);
        session.setSessionName(newName);
        ChatSession saved = sessionRepository.save(session);

        // map to DTO
        return modelMapper.map(saved, ChatSessionResponse.class);
    }

    @Override
    public ChatSessionResponse markFavorite(UUID sessionId, boolean favorite) {
        ChatSession session = getSessionOrThrow(sessionId);
        session.setFavorite(favorite);
        ChatSession saved = sessionRepository.save(session);

        return modelMapper.map(saved, ChatSessionResponse.class);
    }


    @Override
    public void deleteSession(UUID sessionId) {

        ChatSession session = getSessionOrThrow(sessionId);
        sessionRepository.delete(session);
    }

    private ChatSession getSessionOrThrow(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session not found"));
    }
}
