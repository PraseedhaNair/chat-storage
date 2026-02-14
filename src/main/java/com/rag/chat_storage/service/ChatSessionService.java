package com.rag.chat_storage.service;

import com.rag.chat_storage.dto.ChatSessionResponse;
import java.util.UUID;

public interface ChatSessionService {

    ChatSessionResponse createSession(String userId, String name);

    ChatSessionResponse renameSession(UUID sessionId, String newName);

    ChatSessionResponse markFavorite(UUID sessionId, boolean favorite);

    void deleteSession(UUID sessionId);
}

