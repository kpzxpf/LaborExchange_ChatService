package com.vlz.laborexchange_chatservice.repository;

import com.vlz.laborexchange_chatservice.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    Page<Message> findByConversationIdOrderByCreatedAtDesc(Long conversationId, Pageable pageable);

    Optional<Message> findTopByConversationIdOrderByCreatedAtDesc(Long conversationId);

    int countByConversationIdAndReadFalseAndSenderIdNot(Long conversationId, Long senderId);

    @Modifying
    @Query("UPDATE Message m SET m.read = true WHERE m.conversationId = :conversationId AND m.senderId <> :readerId AND m.read = false")
    void markAllReadInConversation(@Param("conversationId") Long conversationId, @Param("readerId") Long readerId);
}
