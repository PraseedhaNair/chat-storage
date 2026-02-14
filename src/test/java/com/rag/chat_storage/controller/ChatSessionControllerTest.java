package com.rag.chat_storage.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.chat_storage.dto.CreateSessionRequest;
import com.rag.chat_storage.dto.RenameRequest;
import com.rag.chat_storage.dto.ChatSessionResponse;
import com.rag.chat_storage.service.ChatSessionService;
import com.rag.chat_storage.service.RateLimitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class ChatSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private ChatSessionService chatSessionService;

    @Mock
    private RateLimitService rateLimitService;

    @InjectMocks
    private ChatSessionController chatSessionController;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateSessionRequest createSessionRequest;
    private RenameRequest renameRequest;
    private final String MOCK_USER_ID = "test-user-id";

    @BeforeEach
    void setUp() {
        createSessionRequest = new CreateSessionRequest();
        createSessionRequest.setUserId("user123");
        createSessionRequest.setName("Test Session");

        renameRequest = new RenameRequest();
        renameRequest.setName("Updated Session");
    }

    // Helper method to set up authentication context
    private void setUpAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(MOCK_USER_ID, null, Collections.emptyList());
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    // Test creating a session successfully
    @Test
    void createSession_Success() throws Exception {
        setUpAuthentication();

        // Lenient stubbing for rate limit check
        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(true);

        // Mock ChatSessionService to return a response instead of hitting the repository
        lenient().when(chatSessionService.createSession(any(), any()))
                .thenReturn(new ChatSessionResponse(UUID.randomUUID(), "Test Session", "SN1", true, LocalDateTime.now()));

        mockMvc.perform(post("/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSessionRequest)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Test Session"));
    }

    // Test renaming a session successfully
    @Test
    void renameSession_Success() throws Exception {
        setUpAuthentication();

        UUID sessionId = UUID.randomUUID();
        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(true);

        // Mock ChatSessionService to return a response instead of hitting the repository
        lenient().when(chatSessionService.renameSession(any(), any()))
                .thenReturn(new ChatSessionResponse(sessionId, "Updated Session", "SN1", true, LocalDateTime.now()));

        mockMvc.perform(patch("/v1/sessions/{id}/rename", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(renameRequest)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Updated Session"));
    }

    // Test renaming a session when session is not found (EntityNotFoundException)
    @Test
    void renameSession_SessionNotFound() throws Exception {
        setUpAuthentication();

        UUID sessionId = UUID.randomUUID();
        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(true);

        // Simulate session not found scenario (throw EntityNotFoundException)
        when(chatSessionService.renameSession(sessionId, "Updated Session"))
                .thenThrow(new jakarta.persistence.EntityNotFoundException("Session not found"));

        mockMvc.perform(patch("/v1/sessions/{id}/rename", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(renameRequest)))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Session not found"));
    }

    // Test marking a session as favorite successfully
    @Test
    void markSessionAsFavorite_Success() throws Exception {
        setUpAuthentication();

        UUID sessionId = UUID.randomUUID();
        boolean isFavorite = true;

        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(true);
        lenient().when(chatSessionService.markFavorite(any(), any()))
                .thenReturn(new ChatSessionResponse(sessionId, "Test Session", "SN1", true, LocalDateTime.now()));

        mockMvc.perform(patch("/v1/sessions/{id}/favorite", sessionId)
                        .param("fav", String.valueOf(isFavorite)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Updated Session"));
    }

    // Test deleting a session successfully
    @Test
    void deleteSession_Success() throws Exception {
        setUpAuthentication();

        UUID sessionId = UUID.randomUUID();
        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(true);

        mockMvc.perform(delete("/v1/sessions/{id}", sessionId))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    // Test unauthorized access when creating a session
    @Test
    void createSession_Unauthorized() throws Exception {
        // No authentication context
        mockMvc.perform(post("/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSessionRequest)))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    // Test unauthorized access when renaming a session
    @Test
    void renameSession_Unauthorized() throws Exception {
        UUID sessionId = UUID.randomUUID();

        // No authentication context
        mockMvc.perform(patch("/v1/sessions/{id}/rename", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(renameRequest)))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    // Test unauthorized access when marking a session as favorite
    @Test
    void markSessionAsFavorite_Unauthorized() throws Exception {
        UUID sessionId = UUID.randomUUID();

        // No authentication context
        mockMvc.perform(patch("/v1/sessions/{id}/favorite", sessionId)
                        .param("fav", "true"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    // Test unauthorized access when deleting a session
    @Test
    void deleteSession_Unauthorized() throws Exception {
        UUID sessionId = UUID.randomUUID();

        // No authentication context
        mockMvc.perform(delete("/v1/sessions/{id}", sessionId))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }
}
