package com.vlz.laborexchange_chatservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ConversationDto {
    private Long id;
    private Long user1Id;
    private Long user2Id;
    private Long otherUserId;
    private LocalDateTime createdAt;
    private MessageDto lastMessage;
    private int unreadCount;
}
