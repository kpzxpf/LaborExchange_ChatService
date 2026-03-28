package com.vlz.laborexchange_chatservice.controller;

import com.vlz.laborexchange_chatservice.dto.ConversationDto;
import com.vlz.laborexchange_chatservice.dto.MessageDto;
import com.vlz.laborexchange_chatservice.dto.SendMessageRequest;
import com.vlz.laborexchange_chatservice.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Chat", description = "Conversation and messaging operations")
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @Operation(summary = "Get all conversations for current user")
    @GetMapping("/conversations")
    public List<ConversationDto> getConversations(
            @RequestHeader("X-User-Id") Long userId) {
        return chatService.getConversations(userId);
    }

    @Operation(summary = "Get or create conversation with recipient")
    @PostMapping("/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationDto getOrCreate(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long recipientId) {
        return chatService.getOrCreateConversation(userId, recipientId);
    }

    @Operation(summary = "Get conversation by ID")
    @GetMapping("/conversations/{id}")
    public ConversationDto getConversation(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return chatService.getConversation(id, userId);
    }

    @Operation(summary = "Get paginated messages for a conversation")
    @GetMapping("/conversations/{id}/messages")
    public Page<MessageDto> getMessages(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        return chatService.getMessages(id, userId, page, size);
    }

    @Operation(summary = "Send a message and push via WebSocket")
    @PostMapping("/conversations/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDto sendMessage(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @RequestBody @Valid SendMessageRequest request) {
        MessageDto msg = chatService.sendMessage(id, userId, request);
        // Push to all subscribers of this conversation
        messagingTemplate.convertAndSend("/topic/conversation/" + id, msg);
        return msg;
    }

    @Operation(summary = "Mark all messages as read in a conversation")
    @PatchMapping("/conversations/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        chatService.markRead(id, userId);
    }
}
