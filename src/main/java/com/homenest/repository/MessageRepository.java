package com.homenest.repository;

import com.homenest.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository
        extends JpaRepository<Message, Long> {

    List<Message> findByConversation_ConversationIdOrderByCreatedAtAsc(
            Long conversationId);
}