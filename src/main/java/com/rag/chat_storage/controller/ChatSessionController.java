package com.rag.chat_storage.controller;

import com.rag.chat_storage.dto.ChatMessageResponse;
import com.rag.chat_storage.dto.ChatSessionResponse;
import com.rag.chat_storage.dto.CreateSessionRequest;
import com.rag.chat_storage.dto.RenameRequest;
import com.rag.chat_storage.entity.ChatSession;
import com.rag.chat_storage.exception.ErrorResponse;
import com.rag.chat_storage.service.ChatSessionService;
import com.rag.chat_storage.service.RateLimitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.UUID;

@RestController
@RequestMapping("/v1/sessions")
@RequiredArgsConstructor
public class ChatSessionController {

    private final ChatSessionService service;
    private final RateLimitService rateLimitService;

    @Operation(
            summary = "Create a new chat session",
            description = "Creates a new chat session with the provided user ID and session name.",
            responses = {
                    @ApiResponse(
                            description = "Chat session created successfully",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ChatSession.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Bad request, invalid input data",
                            responseCode = "400",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    )
            }
    )
    @PostMapping
    public ResponseEntity<Object> createSession(@Valid @RequestBody CreateSessionRequest request) {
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
        ChatSessionResponse response = service.createSession(request.getUserId(), request.getName());
        return ResponseEntity.ok(response); // Return the successful response

    }

    @Operation(
            summary = "Rename a chat session",
            description = "Renames a chat session by its ID.",
            responses = {
                    @ApiResponse(
                            description = "Chat session renamed successfully",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ChatSessionResponse.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Chat session not found",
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
    @PatchMapping("/{id}/rename")
    public ResponseEntity<Object> rename(@PathVariable UUID id, @Valid @RequestBody RenameRequest request) {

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
        return ResponseEntity.ok(service.renameSession(id, request.getName()));
    }

    @Operation(
            summary = "Mark a chat session as favorite",
            description = "Marks a chat session as favorite or removes it from favorites.",
            responses = {
                    @ApiResponse(
                            description = "Chat session updated successfully",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ChatSessionResponse.class)
                            )
                    ),
                    @ApiResponse(
                            description = "Chat session not found",
                            responseCode = "404",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    )
            }
    )
    @PatchMapping("/{id}/favorite")
    public ResponseEntity<Object> favorite(@PathVariable UUID id, @RequestParam boolean fav) {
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
        return ResponseEntity.ok(service.markFavorite(id, fav));
    }

    @Operation(
            summary = "Delete a chat session",
            description = "Deletes a chat session by its ID.",
            responses = {
                    @ApiResponse(
                            description = "Chat session deleted successfully",
                            responseCode = "204"
                    ),
                    @ApiResponse(
                            description = "Chat session not found",
                            responseCode = "404",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Object.class)
                            )
                    )
            }
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.deleteSession(id);
    }
}
