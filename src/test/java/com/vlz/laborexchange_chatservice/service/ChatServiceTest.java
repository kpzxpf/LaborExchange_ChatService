package com.vlz.laborexchange_chatservice.service;

import com.vlz.laborexchange_chatservice.dto.ConversationDto;
import com.vlz.laborexchange_chatservice.dto.MessageDto;
import com.vlz.laborexchange_chatservice.dto.SendMessageRequest;
import com.vlz.laborexchange_chatservice.entity.Conversation;
import com.vlz.laborexchange_chatservice.entity.Message;
import com.vlz.laborexchange_chatservice.repository.ConversationRepository;
import com.vlz.laborexchange_chatservice.repository.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ConversationRepository conversationRepository;
    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private ChatService chatService;

    private Conversation conv;
    private Message message;

    @BeforeEach
    void setUp() {
        conv = Conversation.builder()
                .id(1L)
                .user1Id(10L)
                .user2Id(20L)
                .createdAt(LocalDateTime.now())
                .build();

        message = Message.builder()
                .id(100L)
                .conversationId(1L)
                .senderId(10L)
                .content("Hello")
                .createdAt(LocalDateTime.now())
                .read(false)
                .build();
    }

    @Test
    void getOrCreateConversation_existingConversation_returnsExisting() {
        when(conversationRepository.findByParticipants(10L, 20L)).thenReturn(Optional.of(conv));
        when(messageRepository.findTopByConversationIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.empty());
        when(messageRepository.countByConversationIdAndReadFalseAndSenderIdNot(1L, 10L)).thenReturn(0);

        ConversationDto result = chatService.getOrCreateConversation(10L, 20L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getOtherUserId()).isEqualTo(20L);
        verify(conversationRepository, never()).save(any());
    }

    @Test
    void getOrCreateConversation_newConversation_createsAndReturns() {
        when(conversationRepository.findByParticipants(10L, 20L)).thenReturn(Optional.empty());
        when(conversationRepository.save(any())).thenReturn(conv);
        when(messageRepository.findTopByConversationIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.empty());
        when(messageRepository.countByConversationIdAndReadFalseAndSenderIdNot(1L, 10L)).thenReturn(0);

        ConversationDto result = chatService.getOrCreateConversation(10L, 20L);

        assertThat(result.getId()).isEqualTo(1L);
        verify(conversationRepository).save(any(Conversation.class));
    }

    @Test
    void getOrCreateConversation_selfChat_throwsBadRequest() {
        assertThatThrownBy(() -> chatService.getOrCreateConversation(10L, 10L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Cannot start a chat with yourself");
    }

    @Test
    void getConversations_returnsAllForUser() {
        when(conversationRepository.findAllByUserId(10L)).thenReturn(List.of(conv));
        when(messageRepository.findTopByConversationIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.of(message));
        when(messageRepository.countByConversationIdAndReadFalseAndSenderIdNot(1L, 10L)).thenReturn(1);

        List<ConversationDto> result = chatService.getConversations(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUnreadCount()).isEqualTo(1);
        assertThat(result.get(0).getLastMessage()).isNotNull();
    }

    @Test
    void sendMessage_validConversation_savesAndReturnsDto() {
        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conv));
        when(messageRepository.save(any())).thenReturn(message);

        SendMessageRequest req = new SendMessageRequest();
        req.setContent("Hello");

        MessageDto result = chatService.sendMessage(1L, 10L, req);

        assertThat(result.getContent()).isEqualTo("Hello");
        assertThat(result.getSenderId()).isEqualTo(10L);
        verify(messageRepository).save(any(Message.class));
    }

    @Test
    void sendMessage_userNotInConversation_throwsForbidden() {
        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conv));

        SendMessageRequest req = new SendMessageRequest();
        req.setContent("Hello");

        assertThatThrownBy(() -> chatService.sendMessage(1L, 99L, req))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Access denied to this conversation");
    }

    @Test
    void getMessages_validAccess_returnsPaginatedMessages() {
        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conv));
        Page<Message> page = new PageImpl<>(List.of(message));
        when(messageRepository.findByConversationIdOrderByCreatedAtDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(page);

        Page<MessageDto> result = chatService.getMessages(1L, 10L, 0, 30);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(100L);
    }

    @Test
    void markRead_callsRepository() {
        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conv));

        chatService.markRead(1L, 10L);

        verify(messageRepository).markAllReadInConversation(1L, 10L);
    }

    @Test
    void getConversation_notFound_throwsNotFound() {
        when(conversationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.getConversation(999L, 10L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Conversation not found");
    }
}
