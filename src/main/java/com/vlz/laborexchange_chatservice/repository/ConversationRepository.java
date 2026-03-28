package com.vlz.laborexchange_chatservice.repository;

import com.vlz.laborexchange_chatservice.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("SELECT c FROM Conversation c WHERE c.user1Id = :userId OR c.user2Id = :userId ORDER BY c.createdAt DESC")
    List<Conversation> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT c FROM Conversation c WHERE (c.user1Id = :a AND c.user2Id = :b) OR (c.user1Id = :b AND c.user2Id = :a)")
    Optional<Conversation> findByParticipants(@Param("a") Long userA, @Param("b") Long userB);
}
