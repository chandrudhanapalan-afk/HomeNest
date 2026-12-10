package com.homenest.repository;

import com.homenest.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    List<Conversation> findByTenant_EmailOrOwner_Email(
            String tenantEmail, String ownerEmail);

    Optional<Conversation> findByConversationIdAndTenant_EmailOrConversationIdAndOwner_Email(
            Long conversationId1,
            String tenantEmail,
            Long conversationId2,
            String ownerEmail);
}