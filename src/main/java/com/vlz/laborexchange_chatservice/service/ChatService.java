package com.vlz.laborexchange_chatservice.service;

import com.vlz.laborexchange_chatservice.dto.ConversationDto;
import com.vlz.laborexchange_chatservice.dto.MessageDto;
import com.vlz.laborexchange_chatservice.dto.SendMessageRequest;
import com.vlz.laborexchange_chatservice.entity.Conversation;
import com.vlz.laborexchange_chatservice.entity.Message;
import com.vlz.laborexchange_chatservice.repository.ConversationRepository;
import com.vlz.laborexchange_chatservice.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    @Transactional
    public ConversationDto getOrCreateConversation(Long currentUserId, Long recipientId) {
        if (currentUserId.equals(recipientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot start a chat with yourself");
        }
        Conversation conversation = conversationRepository.findByParticipants(currentUserId, recipientId)
                .orElseGet(() -> conversationRepository.save(
                        Conversation.builder().user1Id(currentUserId).user2Id(recipientId).build()
                ));
        return toConversationDto(conversation, currentUserId);
    }

    @Transactional(readOnly = true)
    public List<ConversationDto> getConversations(Long userId) {
        return conversationRepository.findAllByUserId(userId).stream()
                .map(conversation -> toConversationDto(conversation, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public ConversationDto getConversation(Long conversationId, Long userId) {
        Conversation conversation = requireParticipant(conversationId, userId);
        return toConversationDto(conversation, userId);
    }

    @Transactional(readOnly = true)
    public Page<MessageDto> getMessages(Long conversationId, Long userId, int page, int size) {
        requireParticipant(conversationId, userId);
        return messageRepository
                .findByConversationIdOrderByCreatedAtDesc(conversationId, PageRequest.of(page, size))
                .map(this::toMessageDto);
    }

    @Transactional
    public MessageDto sendMessage(Long conversationId, Long senderId, SendMessageRequest request) {
        requireParticipant(conversationId, senderId);
        Message message = messageRepository.save(
                Message.builder()
                        .conversationId(conversationId)
                        .senderId(senderId)
                        .content(request.getContent())
                        .build()
        );
        log.info("Message {} sent in conversation {} by user {}", message.getId(), conversationId, senderId);
        return toMessageDto(message);
    }

    @Transactional
    public void markRead(Long conversationId, Long readerId) {
        requireParticipant(conversationId, readerId);
        messageRepository.markAllReadInConversation(conversationId, readerId);
        log.debug("Messages marked as read in conversation {} by user {}", conversationId, readerId);
    }

    private Conversation requireParticipant(Long conversationId, Long userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));
        if (!conversation.getUser1Id().equals(userId) && !conversation.getUser2Id().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to this conversation");
        }
        return conversation;
    }

    private ConversationDto toConversationDto(Conversation conversation, Long currentUserId) {
        MessageDto lastMessage = messageRepository
                .findTopByConversationIdOrderByCreatedAtDesc(conversation.getId())
                .map(this::toMessageDto)
                .orElse(null);
        int unreadCount = messageRepository
                .countByConversationIdAndReadFalseAndSenderIdNot(conversation.getId(), currentUserId);
        Long otherUserId = conversation.getUser1Id().equals(currentUserId)
                ? conversation.getUser2Id()
                : conversation.getUser1Id();
        return ConversationDto.builder()
                .id(conversation.getId())
                .user1Id(conversation.getUser1Id())
                .user2Id(conversation.getUser2Id())
                .otherUserId(otherUserId)
                .createdAt(conversation.getCreatedAt())
                .lastMessage(lastMessage)
                .unreadCount(unreadCount)
                .build();
    }

    private MessageDto toMessageDto(Message message) {
        return MessageDto.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .read(message.isRead())
                .build();
    }
}
