package com.rag.chat_storage.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.chat_storage.dto.AddMessageRequest;
import com.rag.chat_storage.dto.ChatMessageResponse;
import com.rag.chat_storage.service.ChatMessageService;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.data.domain.PageImpl;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest  // Full Spring Boot context is loaded, including security
@AutoConfigureMockMvc  // Auto configure MockMvc
@ExtendWith(MockitoExtension.class)  // Enable Mockito for mocking services
class ChatMessagingControllerTest {

    @Autowired
    private MockMvc mockMvc;  // MockMvc for simulating HTTP requests

    @Mock
    private ChatMessageService chatMessageService;  // Mocked service

    @Mock
    private RateLimitService rateLimitService;  // Mocked service

    @InjectMocks
    private ChatMessagingController chatMessagingController;  // Inject mocks into the controller

    @Autowired
    private ObjectMapper objectMapper;  // For converting objects to JSON

    private AddMessageRequest validRequest;
    private final String MOCK_USER_ID = "test-user-id";

    @BeforeEach
    void setUp() {
        validRequest = new AddMessageRequest();
        validRequest.setMessageContent("Valid message");
        validRequest.setSessionId(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"));
    }

    // Manually set authentication for each test method
    private void setUpAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(MOCK_USER_ID, null, Collections.emptyList());
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    // Test the hello world endpoint
    @Test
    void hello_ShouldReturnHelloWorld() throws Exception {
        mockMvc.perform(get("/v1/messages/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello World!"));
    }

    // Test successful message add when rate limit is ok
    @Test
    void addMessage_Success_WhenRateLimitOk() throws Exception {
        setUpAuthentication();  // Manually set the authentication context

        // Lenient stubbing, to avoid unnecessary stubbing exception
        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(true);
        lenient().when(chatMessageService.addMessage(any())).thenReturn(new ChatMessageResponse());

        mockMvc.perform(post("/v1/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").exists()); // Ensure message exists in response
    }

    // Test when rate limit is exceeded
    @Test
    void addMessage_Fails_WhenRateLimitExceeded() throws Exception {
        setUpAuthentication();  // Manually set the authentication context

        // Lenient stubbing
        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(false);

        mockMvc.perform(post("/v1/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isTooManyRequests())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Rate limit exceeded. Try again later."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors").isArray()); // Ensure error details are included
    }

    // Test to fetch messages for a session
    @Test
    void getMessages_Success() throws Exception {
        setUpAuthentication();  // Manually set the authentication context

        UUID sessionId = UUID.randomUUID();
        lenient().when(rateLimitService.checkRateLimit(any())).thenReturn(true);  // Lenient stubbing
        lenient().when(chatMessageService.getMessages(any(), any()))  // Lenient stubbing
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        mockMvc.perform(get("/v1/messages/{sessionId}", sessionId))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content").isArray()); // Ensure empty content returns successfully
    }

    // Test when invalid input is sent (message is empty or null)
    @Test
    void addMessage_Returns400_WhenInputInvalid() throws Exception {
        // Create an invalid request (null or empty fields)
        AddMessageRequest invalidRequest = new AddMessageRequest();
        // This request has no fields set, so it should trigger validation errors

        mockMvc.perform(post("/v1/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors").isArray()); // Expect validation errors to be in the response
    }

    // Test unauthorized access for message adding
    @Test
    void addMessage_Returns401_WhenUnauthorized() throws Exception {
        // No authentication context
        mockMvc.perform(post("/v1/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isUnauthorized());
    }

    // Test unauthorized access for fetching messages
    @Test
    void getMessages_Returns401_WhenUnauthorized() throws Exception {
        UUID sessionId = UUID.randomUUID();

        // Perform the GET request without setting an API key in the header (unauthorized access)
        mockMvc.perform(get("/v1/messages/{sessionId}", sessionId))
                .andExpect(status().isUnauthorized())  // Expect 401 Unauthorized response
                .andExpect(content().string("Unauthorized: API Key doesn't map to a user")); // Ensure error message matches
    }
}

