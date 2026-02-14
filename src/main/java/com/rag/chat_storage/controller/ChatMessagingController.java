package com.rag.chat_storage.controller;

import com.rag.chat_storage.dto.AddMessageRequest;
import com.rag.chat_storage.dto.ChatMessageResponse;
import com.rag.chat_storage.exception.ErrorResponse;
import com.rag.chat_storage.service.ChatMessageService;
import com.rag.chat_storage.service.RateLimitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/messages")
@RequiredArgsConstructor
public class ChatMessagingController {

    private final ChatMessageService service;
    private final RateLimitService rateLimitService;

    // API endpoint for adding a new message
    @Operation(
            summary = "Add a new message to the system",
            description = "This endpoint allows the user to add a new message to the chat system.",
            responses = {
                    @ApiResponse(
                            description = "Message added successfully",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ChatMessageResponse.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Invalid input data",
                            responseCode = "400",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Unauthorized access",
                            responseCode = "401",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Internal server error",
                            responseCode = "500",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    )
            }
    )
    @PreAuthorize("hasRole('API_USER') or hasRole('ROLE_USER')")
    @PostMapping
    public ResponseEntity<Object> addMessage(@Valid @RequestBody AddMessageRequest message) {
        // Extract userId from SecurityContext (set in ApiKeyFilter)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = (String) authentication.getPrincipal(); // Since principal is userId here


        // Check rate limit for the user
        if (!rateLimitService.checkRateLimit(userId)) {
            // If rate limit is exceeded, return 429 with error response
            ErrorResponse errorResponse = new ErrorResponse(
                    HttpStatus.TOO_MANY_REQUESTS.value(), // 429 status code
                    "Rate limit exceeded. Try again later.",
                    Collections.singletonList("Too many requests. Please try again later.")
            );
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(errorResponse); // Use ErrorResponse for consistency
        }

        // Normal processing if no rate limit is exceeded
        ChatMessageResponse response = service.addMessage(message);
        return ResponseEntity.ok(response); // Return the successful response
    }

    // API endpoint to fetch messages for a specific session
    @Operation(
            summary = "Get all messages for a session",
            description = "Fetches all messages in a chat session. Supports pagination.",
            responses = {
                    @ApiResponse(
                            description = "Messages retrieved successfully",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Page.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Session not found",
                            responseCode = "404",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Unauthorized access",
                            responseCode = "401",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    )
            }
    )
    @GetMapping("/{sessionId}")
    public ResponseEntity<Page<Object>> getMessages(
            @PathVariable UUID sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // Extract userId from SecurityContext (set in ApiKeyFilter)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = (String) authentication.getPrincipal(); // Since principal is userId here

        // Check rate limit for the user
        if (!rateLimitService.checkRateLimit(userId)) {
            // If rate limit is exceeded, return 429 with error response
            ErrorResponse errorResponse = new ErrorResponse(
                    HttpStatus.TOO_MANY_REQUESTS.value(), // 429 status code
                    "Rate limit exceeded. Try again later.",
                    Collections.singletonList("Too many requests. Please try again later.")
            );

            // Wrap ErrorResponse inside a Page and return it
            Page<Object> errorPage = new PageImpl<>(Collections.singletonList(errorResponse), PageRequest.of(page, size), 1);

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(errorPage); // Return Page<Object> with error message
        }

        // If rate limit is not exceeded, fetch the messages
        Pageable pageable = PageRequest.of(page, size);
        Page<ChatMessageResponse> messages = service.getMessages(sessionId, pageable);

        // Convert List<ChatMessageResponse> to List<Object> for Page<Object>
        List<Object> messageObjects = new ArrayList<>(messages.getContent());

        // Wrap the response inside a Page<Object> and return
        Page<Object> responsePage = new PageImpl<>(messageObjects, pageable, messages.getTotalElements());
        return ResponseEntity.ok(responsePage); // Return the successful messages wrapped in a Page
    }

}
